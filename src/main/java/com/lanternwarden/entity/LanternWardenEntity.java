package com.lanternwarden.entity;

import com.lanternwarden.entity.ai.FreezeWhenWatchedGoal;
import com.lanternwarden.entity.ai.LightShyStalkGoal;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

import java.util.List;

/**
 * A 40 foot night stalker with a burning lantern for a head.
 * <ul>
 *   <li>Never smaller than 40 ft. It can loom up to 80 ft on its own, commands go up to 120 ft.</li>
 *   <li>Freezes while a player stares at it from afar, and moves when they look away.</li>
 *   <li>Hesitates around torchlight, then loses patience and lunges.</li>
 * </ul>
 */
public class LanternWardenEntity extends HostileEntity {
    /** Height of the model at scale 1.0, in blocks. */
    public static final double BASE_HEIGHT = 3.8D;
    public static final double FEET = 0.3048D;
    public static final double MIN_HEIGHT_FEET = 40.0D;
    public static final double AI_MAX_HEIGHT_FEET = 80.0D;
    public static final double HARD_MAX_HEIGHT_FEET = 120.0D;

    public static final double MIN_SCALE = MIN_HEIGHT_FEET * FEET / BASE_HEIGHT;
    public static final double AI_MAX_SCALE = AI_MAX_HEIGHT_FEET * FEET / BASE_HEIGHT;
    public static final double HARD_MAX_SCALE = HARD_MAX_HEIGHT_FEET * FEET / BASE_HEIGHT;

    /** When true, a warden that sees a Creative player for 5 seconds forces them into Survival or Adventure at random. */
    public static volatile boolean forceSurvival = true;

    private final World lwWorld;

    /** Ticks spent hovering at the edge of the player's light. */
    public int hesitation;
    /** While above zero the warden ignores torchlight and presses the attack. */
    public int boldTicks;

    private double targetScale = MIN_SCALE;
    private int manualScaleTicks;
    private int loomTimer = 160;
    private int tollTimer = 300;
    private boolean watched;
    private int survivalTimer;
    private double nearestPlayerDistance = Double.MAX_VALUE;

    public LanternWardenEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.lwWorld = world;
        this.experiencePoints = 50;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 150.0D)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.3D)
                .add(EntityAttributes.ATTACK_DAMAGE, 10.0D)
                .add(EntityAttributes.FOLLOW_RANGE, 64.0D)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(EntityAttributes.STEP_HEIGHT, 2.5D);
    }

    /** Natural spawning needs Normal difficulty or higher, and darkness. */
    public static boolean canSpawn(EntityType<LanternWardenEntity> type, ServerWorldAccess world,
                                   SpawnReason reason, BlockPos pos, Random random) {
        if (world.getDifficulty().getId() < Difficulty.NORMAL.getId()) {
            return false;
        }
        return HostileEntity.canSpawnInDark(type, world, reason, pos, random);
    }

    /**
     * The night comes with it: when a warden is spawned (natural spawn, egg or command)
     * in the Overworld during the day, the sky turns to night.
     */
    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty,
                                 SpawnReason spawnReason, EntityData entityData) {
        EntityData result = super.initialize(world, difficulty, spawnReason, entityData);
        if (this.lwWorld instanceof ServerWorld serverWorld && serverWorld.getRegistryKey() == World.OVERWORLD) {
            long time = serverWorld.getTimeOfDay();
            long timeOfDay = time % 24000L;
            if (timeOfDay < 13000L) {
                serverWorld.setTimeOfDay(time - timeOfDay + 13000L);
            } else if (timeOfDay > 23000L) {
                serverWorld.setTimeOfDay(time - timeOfDay + 24000L + 13000L);
            }
        }
        return result;
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new FreezeWhenWatchedGoal(this));
        this.goalSelector.add(2, new LightShyStalkGoal(this));
        this.goalSelector.add(3, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.add(4, new WanderAroundFarGoal(this, 0.6D));
        this.goalSelector.add(5, new LookAtEntityGoal(this, PlayerEntity.class, 48.0F));
        this.goalSelector.add(6, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    // ---------------------------------------------------------------- size

    /** Sets the height the warden grows or shrinks to, in feet (40 to 120). */
    public void setTargetHeightFeet(double feet) {
        this.targetScale = MathHelper.clamp(feet * FEET / BASE_HEIGHT, MIN_SCALE, HARD_MAX_SCALE);
        this.manualScaleTicks = 1200;
    }

    public double getHeightFeet() {
        return this.getHeight() / FEET;
    }

    public boolean isWatched() {
        return this.watched;
    }

    private void updateScale() {
        EntityAttributeInstance instance = this.getAttributeInstance(EntityAttributes.SCALE);
        if (instance == null) {
            return;
        }
        double current = instance.getBaseValue();
        LivingEntity target = this.getTarget();

        if (this.manualScaleTicks > 0) {
            this.manualScaleTicks--;
        } else {
            if (--this.loomTimer <= 0) {
                this.loomTimer = 240 + this.random.nextInt(400);
                if (target != null && current <= MIN_SCALE * 1.05D
                        && this.squaredDistanceTo(target) > 20.0D * 20.0D) {
                    // Rises out of the fog to 54 - 80 ft.
                    this.targetScale = MIN_SCALE * (1.35D + this.random.nextDouble() * 0.65D);
                } else {
                    this.targetScale = MIN_SCALE;
                }
            }
            // Shrinks back before striking.
            if (target != null && current > MIN_SCALE * 1.05D
                    && this.squaredDistanceTo(target) < MathHelper.square(6.0D * current)) {
                this.targetScale = MIN_SCALE;
            }
        }

        this.targetScale = MathHelper.clamp(this.targetScale, MIN_SCALE, HARD_MAX_SCALE);
        double rate = current < MIN_SCALE ? 0.04D : 0.02D;
        double next = current + MathHelper.clamp(this.targetScale - current, -rate, rate);
        if (Math.abs(next - current) > 1.0E-4D) {
            instance.setBaseValue(next);
        }
    }

    // ------------------------------------------------------------- horror

    private void updateWatched(ServerWorld world) {
        List<PlayerEntity> players = world.getEntitiesByClass(PlayerEntity.class,
                this.getBoundingBox().expand(96.0D), p -> p.isAlive() && !p.isSpectator());
        double freezeDistance = 4.0D * this.getScale();
        boolean seen = false;
        double nearest = Double.MAX_VALUE;

        for (PlayerEntity player : players) {
            double dx = this.getX() - player.getX();
            double dy = (this.getY() + this.getHeight() * 0.5D) - player.getEyeY();
            double dz = this.getZ() - player.getZ();
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            nearest = Math.min(nearest, dist);
            if (dist < freezeDistance || dist < 1.0E-3D) {
                continue;
            }
            Vec3d look = player.getRotationVec(1.0F);
            double dot = (look.x * dx + look.y * dy + look.z * dz) / dist;
            if (dot > 0.93D && player.canSee(this)) {
                seen = true;
            }
        }
        this.watched = seen;
        this.nearestPlayerDistance = nearest;
    }

    private void enforceSurvival(ServerWorld world) {
        if (!forceSurvival) {
            this.survivalTimer = 0;
            return;
        }
        List<PlayerEntity> creative = world.getEntitiesByClass(PlayerEntity.class,
                this.getBoundingBox().expand(12.0D * this.getScale()),
                p -> p.isAlive() && p.isCreative());
        boolean seen = false;
        for (PlayerEntity player : creative) {
            if (player instanceof ServerPlayerEntity && this.canSee(player)) {
                seen = true;
                if (this.survivalTimer >= 100) {
                    GameMode mode = this.random.nextBoolean() ? GameMode.SURVIVAL : GameMode.ADVENTURE;
                    ((ServerPlayerEntity) player).changeGameMode(mode);
                    ((ServerPlayerEntity) player).sendMessage(Text.literal(
                            mode == GameMode.SURVIVAL
                                    ? "The Lantern Warden strips your power away. (Survival)"
                                    : "The Lantern Warden binds your hands. (Adventure)"), true);
                    this.playSound(SoundEvents.BLOCK_BELL_USE, 4.0F, 0.5F);
                }
            }
        }
        if (!seen) {
            this.survivalTimer = 0;
        } else if (this.survivalTimer >= 100) {
            this.survivalTimer = 0;
        } else {
            this.survivalTimer += 4;
        }
    }

    private void clearLeaves(ServerWorld world) {
        Box box = this.getBoundingBox();
        int broken = 0;
        for (BlockPos pos : BlockPos.iterate(
                MathHelper.floor(box.minX), MathHelper.floor(box.minY), MathHelper.floor(box.minZ),
                MathHelper.floor(box.maxX), MathHelper.floor(box.maxY), MathHelper.floor(box.maxZ))) {
            BlockState state = world.getBlockState(pos);
            if (state.isIn(BlockTags.LEAVES)) {
                world.breakBlock(pos.toImmutable(), false);
                if (++broken >= 96) {
                    break;
                }
            }
        }
    }

    private void ambience(ServerWorld world) {
        // A single bell tolls somewhere in the fog.
        if (--this.tollTimer <= 0) {
            this.tollTimer = 500 + this.random.nextInt(1100);
            this.playSound(SoundEvents.BLOCK_BELL_RESONATE, 6.0F, 0.4F + this.random.nextFloat() * 0.1F);
        }

        // A slow heartbeat for anyone nearby. It speeds up as the warden gets close.
        if (this.nearestPlayerDistance < 56.0D) {
            int interval = MathHelper.clamp((int) (this.nearestPlayerDistance * 0.9D), 18, 60);
            if (this.age % interval == 0) {
                PlayerEntity player = world.getClosestPlayer(this, 64.0D);
                if (player != null) {
                    world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_WARDEN_HEARTBEAT,
                            SoundCategory.HOSTILE, 0.9F, 1.0F);
                }
            }
        }
    }

    private void particles(ServerWorld world) {
        double height = this.getHeight();
        double width = this.getWidth();
        if (this.age % 3 == 0) {
            world.spawnParticles(ParticleTypes.SMALL_FLAME,
                    this.getX(), this.getY() + height * 0.84D, this.getZ(),
                    2, 0.12D * this.getScale(), 0.15D * this.getScale(), 0.12D * this.getScale(), 0.005D);
        }
        if (this.age % 20 == 0) {
            world.spawnParticles(ParticleTypes.WHITE_ASH,
                    this.getX(), this.getY() + height * 0.5D, this.getZ(),
                    14, width * 0.5D, height * 0.4D, width * 0.5D, 0.0D);
        }
        if (this.age % 10 == 0) {
            world.spawnParticles(ParticleTypes.CLOUD,
                    this.getX(), this.getY() + 0.2D, this.getZ(),
                    3, width * 0.5D, 0.1D, width * 0.5D, 0.01D);
        }
    }

    @Override
    public void tickMovement() {
        super.tickMovement();

        if (this.boldTicks > 0) {
            this.boldTicks--;
        }

        if (!(this.lwWorld instanceof ServerWorld serverWorld)) {
            return;
        }

        this.updateScale();
        if (this.age % 4 == 0) {
            this.updateWatched(serverWorld);
        }
        if (this.age % 4 == 0) {
            this.enforceSurvival(serverWorld);
        }
        if (this.age % 5 == 0) {
            this.clearLeaves(serverWorld);
        }
        this.ambience(serverWorld);
        this.particles(serverWorld);
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        boolean hit = super.tryAttack(world, target);
        if (hit && target instanceof LivingEntity living) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 160, 0), this);
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 80, 1), this);
        }
        return hit;
    }

    /** Branches and falls mean nothing to something this tall. */
    @Override
    public boolean isInvulnerableTo(ServerWorld world, DamageSource source) {
        return source.isOf(DamageTypes.IN_WALL)
                || source.isOf(DamageTypes.FALL)
                || source.isOf(DamageTypes.CRAMMING)
                || super.isInvulnerableTo(world, source);
    }

    /** The warden never vanishes on its own, whether it was summoned, hatched from an egg or spawned naturally. */
    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    public int getLimitPerChunk() {
        return 1;
    }

    @Override
    public float getSoundPitch() {
        return 0.6F;
    }

    /** Silent on purpose: the tolling bell and the heartbeat are all you get. */
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_WITHER_SKELETON_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.ENTITY_IRON_GOLEM_STEP, 1.6F, 0.5F);
        this.playSound(SoundEvents.BLOCK_CHAIN_STEP, 1.2F, 0.6F);
    }
}
