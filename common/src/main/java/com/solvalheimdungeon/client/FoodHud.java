package com.solvalheimdungeon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.solvalheimdungeon.config.DungeonConfig;
import com.solvalheimdungeon.food.FoodLogic;
import com.solvalheimdungeon.food.FoodSlots;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;

public final class FoodHud {
    private static final int SLOT_SPACING = 20;
    private static final int RED_BELOW = 600;
    // Timers past this point show two digits, so shift the label left
    private static final int TWO_DIGITS = 11400;

    private static BooleanSupplier otherHudDrawsFood = () -> false;

    private FoodHud() {}

    public static void setOtherHudDrawsFood(BooleanSupplier check) {
        otherHudDrawsFood = check;
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null
                || minecraft.options.hideGui
                || player.isCreative()
                || player.isSpectator()
                || otherHudDrawsFood.getAsBoolean()) {
            return;
        }

        Layout layout = Layout.current();
        float originX = graphics.guiWidth() / 2f + layout.x();
        float originY = graphics.guiHeight() + layout.y();
        float scale = (float) layout.scale();

        // Most time left first, keeping slot order on ties since List.sort is stable
        List<FoodSlots.Slot> slots = new ArrayList<>(FoodLogic.slots(player).all());
        slots.sort(Comparator.comparingInt(FoodSlots.Slot::ticksLeft).reversed());
        for (int i = 0; i < slots.size(); i++) {
            drawSlot(graphics, minecraft.font, slots.get(i), originX + SLOT_SPACING * scale * i, originY, scale);
        }
    }

    private static void drawSlot(GuiGraphics graphics, Font font, FoodSlots.Slot slot, float x, float y, float scale) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(scale, scale, 1);
        graphics.fill(-9, -9, 9, 9, 0x66000000);
        graphics.renderOutline(-9, -9, 18, 18, 0x55FFFFFF);
        if (!slot.isEmpty()) {
            graphics.renderItem(slot.stack(), -8, -8);
            int ticks = slot.ticksLeft();
            String minutes = Integer.toString((int) Math.rint(ticks / 1200.0));
            pose.translate(0, 0, 200);
            graphics.drawString(
                    font, minutes, ticks > TWO_DIGITS ? -3 : 3, 0, ticks > RED_BELOW ? 0xFFFFFFFF : 0xFFFF5555, true);
        }
        pose.popPose();
    }

    private record Layout(int x, int y, double scale) {
        static Layout current() {
            return switch (DungeonConfig.HUD_PRESET.get()) {
                case BOTTOM_LEFT -> new Layout(-171, -11, 0.9);
                case BOTTOM_RIGHT -> new Layout(135, -11, 0.9);
                case CUSTOM ->
                    new Layout(
                            DungeonConfig.HUD_X.getAsInt(),
                            DungeonConfig.HUD_Y.getAsInt(),
                            DungeonConfig.HUD_SCALE.getAsDouble());
                case DEFAULT -> new Layout(47, -39, 0.9);
            };
        }
    }
}
