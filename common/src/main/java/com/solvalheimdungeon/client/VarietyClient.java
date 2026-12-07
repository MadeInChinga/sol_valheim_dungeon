package com.solvalheimdungeon.client;

import com.solvalheimdungeon.config.DungeonConfig;
import com.solvalheimdungeon.network.VarietyPayload;
import com.solvalheimdungeon.variety.VarietyLogic;
import com.solvalheimdungeon.variety.VarietyRules;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

public final class VarietyClient {
    private VarietyClient() {}

    public static void receive(VarietyPayload payload) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        VarietyLogic.data(player).setTried(payload.tried());
        FoodBookScreen.refreshIfOpen();
        switch (payload.event()) {
            case NEW_FOOD -> newFood(player);
            case TIER -> newTier(player);
            case SYNC -> {}
        }
    }

    private static void newFood(Player player) {
        particles(player, ParticleTypes.END_ROD, 12);
    }

    private static void newTier(Player player) {
        int tier = VarietyLogic.tier(player);
        int max = VarietyRules.maxTier();
        Component rewards = VarietyText.perTier();
        if (!rewards.getString().isEmpty()) {
            show(
                    player,
                    Component.translatable("message.sol_valheim_dungeon.variety.tier", rewards)
                            .withStyle(tier >= max ? ChatFormatting.GOLD : ChatFormatting.DARK_AQUA));
        }
        if (tier >= max) {
            particles(player, ParticleTypes.HAPPY_VILLAGER, 16);
        }
        particles(player, ParticleTypes.HEART, 12);
        if (DungeonConfig.VARIETY_SOUNDS.isEnabled()) {
            player.level()
                    .playLocalSound(
                            player.getX(),
                            player.getY(),
                            player.getZ(),
                            SoundEvents.PLAYER_LEVELUP,
                            SoundSource.PLAYERS,
                            1,
                            1,
                            false);
        }
    }

    private static void show(Player player, Component message) {
        player.displayClientMessage(message, DungeonConfig.VARIETY_HOTBAR_MESSAGES.isEnabled());
    }

    private static void particles(Player player, ParticleOptions type, int count) {
        if (!DungeonConfig.VARIETY_PARTICLES.isEnabled()) {
            return;
        }
        RandomSource random = player.getRandom();
        for (int i = 0; i < count; i++) {
            player.level()
                    .addParticle(
                            type,
                            player.getX() + random.nextGaussian() * 0.5,
                            player.getEyeY() + random.nextGaussian() * 0.5,
                            player.getZ() + random.nextGaussian() * 0.5,
                            0,
                            0.02,
                            0);
        }
    }
}
