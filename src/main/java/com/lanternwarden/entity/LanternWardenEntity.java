package com.lanternwarden.entity;

import com.lanternwarden.entity.ai.LightShyStalkGoal;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

/**
 * A tall night stalker with a burning lantern for a head.
 * It hesitates around torchlight, then loses patience and lunges.
 */
public class LanternWardenEntity extends HostileEntity {
    private final World lwWorld;

    /** Ticks spent hovering at the edge of the player's light. */
    public int hesitation;
    /** While above zero the warden ignores torchlight and presses the attack. */
    public int boldTicks;

    public LanternWardenEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        this.lwWorld = world;
        this.experiencePoints = 20;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return HostileEntity.createHostileAttributes()
                .add(EntityAttributes.MAX_HEALTH, 60.0D)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.27D)
                .add(EntityAttributes.ATTACK_DAMAGE, 7.0D)
                .add(EntityAttributes.FOLLOW_RANGE, 32.0D)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    public static boolean canSpawn(EntityType<LanternWardenEntity> type, ServerWorldAccess world,
                                   SpawnReason reason, BlockPos pos, Random random) {
        return HostileEntity.canSpawnInDark(type, world, reason, pos, random);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new LightShyStalkGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.add(3, new WanderAroundFarGoal(this, 0.6D));
        this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 24.0F));
        this.goalSelector.add(5, new LookAroundGoal(this));

        this.targetSelector.add(1, new RevengeGoal(this));
        this.targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public void tickMovement() {
        super.tickMovement();

        if (this.boldTicks > 0) {
            this.boldTicks--;
        }

        if (this.lwWorld instanceof ServerWorld serverWorld) {
            if (this.age % 3 == 0) {
                serverWorld.spawnParticles(ParticleTypes.SMALL_FLAME,
                        this.getX(), this.getY() + 3.2D, this.getZ(),
                        1, 0.12D, 0.15D, 0.12D, 0.005D);
            }
            if (this.age % 40 == 0) {
                serverWorld.spawnParticles(ParticleTypes.WHITE_ASH,
                        this.getX(), this.getY() + 1.2D, this.getZ(),
                        6, 0.7D, 1.0D, 0.7D, 0.0D);
            }
            // The fog thins at dawn and the warden slips away with it.
            if (this.age > 200 && this.age % 100 == 0 && this.getTarget() == null
                    && serverWorld.isDay() && serverWorld.isSkyVisible(this.getBlockPos())) {
                this.discard();
            }
        }
    }

    @Override
    public boolean tryAttack(ServerWorld world, Entity target) {
        boolean hit = super.tryAttack(world, target);
        if (hit && target instanceof LivingEntity living) {
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 120, 0), this);
            living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 0), this);
        }
        return hit;
    }

    @Override
    public int getLimitPerChunk() {
        return 1;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLOCK_BELL_RESONATE;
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
        this.playSound(SoundEvents.BLOCK_CHAIN_STEP, 0.6F, 0.7F);
    }
}
