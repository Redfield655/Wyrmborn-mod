package com.wyrmborn;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Rechtsklick: Du wirst zum Drachen (und schaltest damit den Formwechsel dauerhaft frei). */
public class DragonHeartItem extends Item {

    public DragonHeartItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DragonData data = DragonData.of(player);
        if (data.dragon) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.wyrmborn.already_dragon"), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            DragonLogic.setDragon(serverPlayer, true);
            stack.consume(1, player);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 0.8F, 1.3F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, player.getX(), player.getY() + 1.0D,
                        player.getZ(), 40, 0.5D, 0.8D, 0.5D, 0.05D);
            }
            serverPlayer.displayClientMessage(Component.translatable("message.wyrmborn.become_dragon"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
