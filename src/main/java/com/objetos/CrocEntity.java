package com.objetos;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class CrocEntity extends ThrowableItemProjectile {
    private static final EntityDataAccessor<Boolean> VOLVIENDO =
            SynchedEntityData.defineId(CrocEntity.class, EntityDataSerializers.BOOLEAN);

    public CrocEntity(EntityType<? extends CrocEntity> type, Level level) {
        super(type, level);
    }

    public CrocEntity(EntityType<? extends CrocEntity> type, LivingEntity owner, Level level) {
        super(type, owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ObjetosMod.CROC;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(VOLVIENDO, false);
    }

    private void volver() {
        entityData.set(VOLVIENDO, true);
    }

    @Override
    public void tick() {
        if (!entityData.get(VOLVIENDO)) {
            super.tick();
            if (!level().isClientSide() && tickCount > 20) {
                volver();
            }
            return;
        }

        // Camino de regreso: atraviesa paredes hasta llegar al dueño
        baseTick();
        Entity dueno = getOwner();
        if (dueno == null || !dueno.isAlive() || tickCount > 200) {
            if (!level().isClientSide()) discard();
            return;
        }
        Vec3 camino = dueno.getEyePosition().subtract(position());
        if (camino.length() < 1.5) {
            if (!level().isClientSide()) discard();
            return;
        }
        Vec3 paso = camino.normalize().scale(1.2);
        setDeltaMovement(paso);
        setPos(getX() + paso.x, getY() + paso.y, getZ() + paso.z);
    }

    @Override
    protected void onHitEntity(EntityHitResult golpe) {
        super.onHitEntity(golpe);
        if (level().isClientSide()) return;
        Entity objetivo = golpe.getEntity();
        if (objetivo == getOwner()) return;

        if (objetivo.hurt(damageSources().thrown(this, getOwner()), 8f)
                && objetivo instanceof LivingEntity vivo) {
            Vec3 dir = getDeltaMovement().multiply(1, 0, 1).normalize();
            vivo.push(dir.x * 1.8, 0.7, dir.z * 1.8);
            vivo.hurtMarked = true;
        }
        level().playSound(null, getX(), getY(), getZ(),
                SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1f, 0.6f);
        volver();
    }

    @Override
    protected void onHitBlock(BlockHitResult golpe) {
        super.onHitBlock(golpe);
        if (!level().isClientSide()) volver();
    }
}
