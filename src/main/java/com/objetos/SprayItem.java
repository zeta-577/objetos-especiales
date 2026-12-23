package com.objetos;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SprayItem extends Item {
    public SprayItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 1.6f);
            if (player.getXRot() > 60) {
                cohete(server, player);
            } else {
                nube(server, player);
            }
        }
        player.getCooldowns().addCooldown(this, 60);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private void cohete(ServerLevel level, Player player) {
        Vec3 v = player.getDeltaMovement();
        player.setDeltaMovement(v.x, 1.3, v.z);
        player.hurtMarked = true;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0));
        level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY(), player.getZ(),
                30, 0.3, 0.1, 0.3, 0.1);
    }

    private void nube(ServerLevel level, Player player) {
        Vec3 ojos = player.getEyePosition();
        Vec3 mira = player.getLookAngle();
        for (int i = 1; i <= 6; i++) {
            Vec3 p = ojos.add(mira.scale(i));
            level.sendParticles(ParticleTypes.CLOUD, p.x, p.y - 0.2, p.z,
                    8, i * 0.12, i * 0.08, i * 0.12, 0.02);
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(7), e -> e != player && e.isAlive())) {
            Vec3 hacia = e.getEyePosition().subtract(ojos);
            if (hacia.length() > 7 || hacia.normalize().dot(mira) < 0.7 || !player.hasLineOfSight(e)) {
                continue;
            }
            e.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 0), player);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2), player);
            e.push(mira.x * 1.2, 0.35, mira.z * 1.2);
            e.hurtMarked = true;
        }
    }
}
