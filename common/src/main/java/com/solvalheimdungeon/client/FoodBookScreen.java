package com.solvalheimdungeon.client;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;
import com.solvalheimdungeon.config.DungeonConfig;
import com.solvalheimdungeon.variety.VarietyData;
import com.solvalheimdungeon.variety.VarietyEntries;
import com.solvalheimdungeon.variety.VarietyLogic;
import com.solvalheimdungeon.variety.VarietyRewards;
import com.solvalheimdungeon.variety.VarietyRules;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public final class FoodBookScreen extends Screen {
    private static final int BOOK_WIDTH = 192;
    private static final int BOOK_HEIGHT = 192;
    private static final int VISIBLE_WIDTH = 146;
    private static final int VISIBLE_HEIGHT = 180;
    private static final float BOOK_CENTER_X = 92.5F;
    private static final float BOOK_CENTER_Y = 90.5F;

    private static final int PAGE_X = 36;
    private static final int PAGE_WIDTH = 114;
    private static final int PAGE_CENTER_X = PAGE_X + PAGE_WIDTH / 2;
    private static final int HEADER_Y = 15;
    private static final int TOP_DIVIDER_Y = 26;

    private static final int GRID_X = 39;
    private static final int GRID_Y = 30;
    private static final int GRID_COLS = 6;
    private static final int GRID_ROWS = 5;
    private static final int GRID_CELL = 18;
    private static final int ITEMS_PER_PAGE = GRID_COLS * GRID_ROWS;

    private static final int STATS_DIVIDER_Y = 123;
    private static final int TIER_ROW_Y = 127;
    private static final int STATS_ROW_Y = 139;

    private static final int BACK_X = 43;
    private static final int FORWARD_X = 116;
    private static final int ARROW_Y = 155;
    private static final int ARROW_W = 23;
    private static final int ARROW_H = 13;

    private static final ResourceLocation PAGE_FORWARD = ResourceLocation.withDefaultNamespace("widget/page_forward");
    private static final ResourceLocation PAGE_FORWARD_HOVER =
            ResourceLocation.withDefaultNamespace("widget/page_forward_highlighted");
    private static final ResourceLocation PAGE_BACKWARD = ResourceLocation.withDefaultNamespace("widget/page_backward");
    private static final ResourceLocation PAGE_BACKWARD_HOVER =
            ResourceLocation.withDefaultNamespace("widget/page_backward_highlighted");

    private static final int COLOR_INK = 0xFF3A2A1C;
    private static final int COLOR_MUTED = 0xFF7A6650;
    private static final int COLOR_WINE = 0xFF7D1528;
    private static final int COLOR_GREEN = 0xFF235D28;
    private static final int COLOR_DIVIDER = 0x558B6D4B;
    private static final int COLOR_SLOT_BG = 0x16000000;
    private static final int COLOR_HOVER_BG = 0x307D1528;
    private static final int COLOR_HOVER_BORDER = 0xAA7D1528;

    private final Player player;
    private final List<FoodGridPage> pages = new ArrayList<>();

    private float bookScale = 1.0F;
    private float originX;
    private float originY;

    private int currentPage;
    private int notEatenStartPage;
    private int eatenCount;
    private int notEatenCount;
    private int currentTier;
    private int maxTier;
    private int nextThreshold = -1;

    private Component eatenTabLabel = Component.empty();
    private Component notEatenTabLabel = Component.empty();
    private Component statsLine = Component.empty();
    private int eatenTabWidth;
    private int notEatenTabX;
    private int notEatenTabWidth;

    private List<FormattedCharSequence> disabledLines = List.of();
    private List<FormattedCharSequence> eatenEmptyLines = List.of();
    private List<FormattedCharSequence> notEatenEmptyLines = List.of();

    private FoodBookScreen(Player player) {
        super(text("title"));
        this.player = player;
    }

    public static void open(Player player) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new FoodBookScreen(player));
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    public static void refreshIfOpen() {
        if (Minecraft.getInstance().screen instanceof FoodBookScreen screen) {
            screen.rebuildPages();
        }
    }

    @Override
    protected void init() {
        updateLayout();
        rebuildPages();
    }

    // Size the book from physical window pixels so it stays crisp and consistent at any Minecraft GUI scale
    private void updateLayout() {
        Window window = Minecraft.getInstance().getWindow();
        double guiScale = Math.max(1.0, window.getGuiScale());
        int windowW = window.getWidth();
        int windowH = window.getHeight();
        int maxFit = Math.max(1, Math.min((windowW - 24) / VISIBLE_WIDTH, (windowH - 24) / VISIBLE_HEIGHT));
        int targetPhysical = Math.max(1, (int) Math.round(windowH * 0.72 / VISIBLE_HEIGHT));
        int physicalScale = Math.min(maxFit, targetPhysical);
        bookScale = (float) (physicalScale / guiScale);
        originX = width / 2.0F - BOOK_CENTER_X * bookScale;
        originY = height / 2.0F - BOOK_CENTER_Y * bookScale;
    }

    private void rebuildPages() {
        pages.clear();
        disabledLines = font.split(text("disabled"), PAGE_WIDTH);
        eatenEmptyLines = font.split(text("eaten.empty"), PAGE_WIDTH);
        notEatenEmptyLines = font.split(text("not_eaten.empty"), PAGE_WIDTH);

        eatenTabLabel = text("tab.eaten");
        notEatenTabLabel = text("tab.not_eaten");
        eatenTabWidth = font.width(eatenTabLabel);
        notEatenTabWidth = font.width(notEatenTabLabel);
        notEatenTabX = PAGE_X + eatenTabWidth + 8;

        if (!VarietyRules.enabled()) {
            pages.add(new FoodGridPage(List.of(), true));
            notEatenStartPage = 0;
            currentPage = 0;
            return;
        }

        VarietyData data = VarietyLogic.data(player);
        List<ItemStack> eaten = new ArrayList<>();
        List<ItemStack> notEaten = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = item.getDefaultInstance();
            if (!VarietyRules.counts(stack, player)) {
                continue;
            }
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (data.contains(id)) {
                eaten.add(stack);
            } else {
                notEaten.add(stack);
            }
        }
        Comparator<ItemStack> byName =
                Comparator.comparing(stack -> stack.getHoverName().getString(), String.CASE_INSENSITIVE_ORDER);
        eaten.sort(byName);
        notEaten.sort(byName);

        eatenCount = eaten.size();
        notEatenCount = notEaten.size();
        List<Integer> tiers = VarietyEntries.tiers();
        maxTier = tiers.size();
        currentTier = VarietyRules.tier(eatenCount);
        nextThreshold = VarietyRules.nextThreshold(eatenCount);
        statsLine = buildStatsLine(currentTier);

        addFoodPages(eaten, true);
        notEatenStartPage = pages.size();
        addFoodPages(notEaten, false);

        currentPage = Math.clamp(currentPage, 0, Math.max(0, pages.size() - 1));
    }

    private void addFoodPages(List<ItemStack> items, boolean eaten) {
        if (items.isEmpty()) {
            pages.add(new FoodGridPage(List.of(), eaten));
            return;
        }
        for (int start = 0; start < items.size(); start += ITEMS_PER_PAGE) {
            int end = Math.min(start + ITEMS_PER_PAGE, items.size());
            pages.add(new FoodGridPage(items.subList(start, end), eaten));
        }
    }

    private static Component buildStatsLine(int tier) {
        List<Component> parts = new ArrayList<>();
        int healthPerTier = DungeonConfig.VARIETY_HEALTH.getAsInt();
        if (healthPerTier > 0) {
            parts.add(rewardKey("health", formatNumber(tier * healthPerTier / 2.0)));
        }
        int damagePerTier = DungeonConfig.VARIETY_DAMAGE.getAsInt();
        if (damagePerTier > 0) {
            parts.add(rewardKey("damage", tier * damagePerTier));
        }
        if (VarietyRewards.ironsActive() && DungeonConfig.VARIETY_IRONS_POWER.getAsInt() > 0) {
            parts.add(rewardKey("irons", tier * DungeonConfig.VARIETY_IRONS_POWER.getAsInt()));
        }
        if (VarietyRewards.spellEngineActive() && DungeonConfig.VARIETY_SPELL_ENGINE_POWER.getAsInt() > 0) {
            parts.add(rewardKey("spell_engine", tier * DungeonConfig.VARIETY_SPELL_ENGINE_POWER.getAsInt()));
        }
        int custom = countCustomBonuses(tier);
        if (custom > 0) {
            parts.add(text("bonuses_extra", custom));
        }
        MutableComponent joined = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                joined.append(", ");
            }
            joined.append(parts.get(i));
        }
        return joined;
    }

    private static int countCustomBonuses(int tier) {
        if (tier <= 0) {
            return 0;
        }
        int count = VarietyEntries.attributesPerTier().size();
        for (VarietyEntries.AttributeBonus bonus : VarietyEntries.attributesAtTier()) {
            if (tier >= bonus.tier()) {
                count++;
            }
        }
        for (VarietyEntries.EffectBonus bonus : VarietyEntries.effects()) {
            if (tier >= bonus.tier()) {
                count++;
            }
        }
        return count;
    }

    private void jumpToPage(int target) {
        int clamped = Math.clamp(target, 0, Math.max(0, pages.size() - 1));
        if (clamped != currentPage) {
            currentPage = clamped;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
        }
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(graphics);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (pages.isEmpty()) {
            return;
        }

        double localX = (mouseX - originX) / bookScale;
        double localY = (mouseY - originY) / bookScale;
        FoodGridPage page = pages.get(currentPage);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(originX, originY, 0);
        pose.scale(bookScale, bookScale, 1.0F);

        graphics.blit(BookViewScreen.BOOK_LOCATION, 0, 0, 0, 0, BOOK_WIDTH, BOOK_HEIGHT);
        ItemStack hovered = null;

        if (!VarietyRules.enabled()) {
            renderDisabled(graphics);
        } else {
            renderTabs(graphics, page.eaten(), localX, localY);
            hovered = renderFoodGrid(graphics, page, localX, localY);
            renderStatsBar(graphics);
            renderFooter(graphics, localX, localY);
        }

        pose.popPose();

        if (hovered != null) {
            graphics.renderTooltip(font, hovered, mouseX, mouseY);
        }
    }

    private void renderDisabled(GuiGraphics graphics) {
        Component title = text("title");
        graphics.drawString(font, title, PAGE_CENTER_X - font.width(title) / 2, HEADER_Y, COLOR_WINE, false);
        graphics.fill(PAGE_X, TOP_DIVIDER_Y, PAGE_X + PAGE_WIDTH, TOP_DIVIDER_Y + 1, COLOR_DIVIDER);
        int y = 62;
        for (FormattedCharSequence line : disabledLines) {
            graphics.drawString(font, line, PAGE_CENTER_X - font.width(line) / 2, y, COLOR_INK, false);
            y += 10;
        }
    }

    private void renderTabs(GuiGraphics graphics, boolean showingEaten, double localX, double localY) {
        boolean eatenHover = isInside(localX, localY, PAGE_X - 2, HEADER_Y - 2, eatenTabWidth + 4, 12);
        boolean notEatenHover = isInside(localX, localY, notEatenTabX - 2, HEADER_Y - 2, notEatenTabWidth + 4, 12);

        if (eatenHover && !showingEaten) {
            graphics.fill(PAGE_X - 2, HEADER_Y - 2, PAGE_X + eatenTabWidth + 2, HEADER_Y + 10, COLOR_HOVER_BG);
        }
        if (notEatenHover && showingEaten) {
            graphics.fill(
                    notEatenTabX - 2, HEADER_Y - 2, notEatenTabX + notEatenTabWidth + 2, HEADER_Y + 10, COLOR_HOVER_BG);
        }

        int eatenColor = showingEaten ? COLOR_GREEN : eatenHover ? COLOR_INK : COLOR_MUTED;
        int notEatenColor = !showingEaten ? COLOR_WINE : notEatenHover ? COLOR_INK : COLOR_MUTED;
        graphics.drawString(font, eatenTabLabel, PAGE_X, HEADER_Y, eatenColor, false);
        graphics.drawString(font, notEatenTabLabel, notEatenTabX, HEADER_Y, notEatenColor, false);

        int activeX = showingEaten ? PAGE_X : notEatenTabX;
        int activeW = showingEaten ? eatenTabWidth : notEatenTabWidth;
        int activeColor = showingEaten ? COLOR_GREEN : COLOR_WINE;
        graphics.fill(activeX, TOP_DIVIDER_Y - 1, activeX + activeW, TOP_DIVIDER_Y + 1, activeColor);

        String count = Integer.toString(showingEaten ? eatenCount : notEatenCount);
        graphics.drawString(font, count, PAGE_X + PAGE_WIDTH - font.width(count), HEADER_Y, COLOR_MUTED, false);

        graphics.fill(PAGE_X, TOP_DIVIDER_Y, PAGE_X + PAGE_WIDTH, TOP_DIVIDER_Y + 1, COLOR_DIVIDER);
    }

    @Nullable
    private ItemStack renderFoodGrid(GuiGraphics graphics, FoodGridPage page, double localX, double localY) {
        if (page.items().isEmpty()) {
            List<FormattedCharSequence> emptyLines = page.eaten() ? eatenEmptyLines : notEatenEmptyLines;
            int y = 64;
            for (FormattedCharSequence line : emptyLines) {
                graphics.drawString(font, line, PAGE_CENTER_X - font.width(line) / 2, y, COLOR_MUTED, false);
                y += 10;
            }
            return null;
        }

        ItemStack hovered = null;
        for (int i = 0; i < page.items().size(); i++) {
            int col = i % GRID_COLS;
            int row = i / GRID_COLS;
            int cellX = GRID_X + col * GRID_CELL;
            int cellY = GRID_Y + row * GRID_CELL;
            ItemStack stack = page.items().get(i);
            boolean over = isInside(localX, localY, cellX, cellY, 16, 16);
            if (over) {
                hovered = stack;
                graphics.fill(cellX, cellY, cellX + 16, cellY + 16, COLOR_HOVER_BG);
                graphics.renderOutline(cellX - 1, cellY - 1, 18, 18, COLOR_HOVER_BORDER);
            } else {
                graphics.fill(cellX, cellY, cellX + 16, cellY + 16, COLOR_SLOT_BG);
            }
            graphics.renderItem(stack, cellX, cellY);
        }
        return hovered;
    }

    private void renderStatsBar(GuiGraphics graphics) {
        graphics.fill(PAGE_X, STATS_DIVIDER_Y, PAGE_X + PAGE_WIDTH, STATS_DIVIDER_Y + 1, COLOR_DIVIDER);

        if (maxTier > 0) {
            boolean maxed = nextThreshold <= 0;
            Component tierLabel = text("tier_short", currentTier, maxTier);
            graphics.drawString(font, tierLabel, PAGE_X, TIER_ROW_Y, maxed ? COLOR_GREEN : COLOR_WINE, false);

            Component rightLabel = maxed ? text("max_short") : text("next_short", nextThreshold - eatenCount);
            graphics.drawString(
                    font,
                    rightLabel,
                    PAGE_X + PAGE_WIDTH - font.width(rightLabel),
                    TIER_ROW_Y,
                    maxed ? COLOR_GREEN : COLOR_MUTED,
                    false);
        } else {
            Component totalLabel = text("eaten_total", eatenCount, eatenCount + notEatenCount);
            graphics.drawString(font, totalLabel, PAGE_X, TIER_ROW_Y, COLOR_INK, false);
        }

        if (!statsLine.getString().isEmpty()) {
            int lineWidth = font.width(statsLine);
            int color = currentTier > 0 ? COLOR_INK : COLOR_MUTED;
            if (lineWidth <= PAGE_WIDTH) {
                graphics.drawString(font, statsLine, PAGE_X, STATS_ROW_Y, color, false);
            } else {
                float textScale = (float) PAGE_WIDTH / lineWidth;
                PoseStack pose = graphics.pose();
                pose.pushPose();
                pose.translate(PAGE_X, STATS_ROW_Y + (1.0F - textScale) * 4.0F, 0);
                pose.scale(textScale, textScale, 1.0F);
                graphics.drawString(font, statsLine, 0, 0, color, false);
                pose.popPose();
            }
        }
    }

    private void renderFooter(GuiGraphics graphics, double localX, double localY) {
        if (currentPage > 0) {
            boolean overBack = isInside(localX, localY, BACK_X, ARROW_Y, ARROW_W, ARROW_H);
            graphics.blitSprite(overBack ? PAGE_BACKWARD_HOVER : PAGE_BACKWARD, BACK_X, ARROW_Y, ARROW_W, ARROW_H);
        }
        if (currentPage < pages.size() - 1) {
            boolean overForward = isInside(localX, localY, FORWARD_X, ARROW_Y, ARROW_W, ARROW_H);
            graphics.blitSprite(overForward ? PAGE_FORWARD_HOVER : PAGE_FORWARD, FORWARD_X, ARROW_Y, ARROW_W, ARROW_H);
        }
        String pageCounter = (currentPage + 1) + "/" + pages.size();
        graphics.drawString(
                font, pageCounter, PAGE_CENTER_X - font.width(pageCounter) / 2, ARROW_Y + 2, COLOR_MUTED, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && VarietyRules.enabled() && !pages.isEmpty()) {
            double localX = (mouseX - originX) / bookScale;
            double localY = (mouseY - originY) / bookScale;
            if (isInside(localX, localY, PAGE_X - 2, HEADER_Y - 2, eatenTabWidth + 4, 12)) {
                jumpToPage(0);
                return true;
            }
            if (isInside(localX, localY, notEatenTabX - 2, HEADER_Y - 2, notEatenTabWidth + 4, 12)) {
                jumpToPage(notEatenStartPage);
                return true;
            }
            if (currentPage > 0 && isInside(localX, localY, BACK_X, ARROW_Y, ARROW_W, ARROW_H)) {
                jumpToPage(currentPage - 1);
                return true;
            }
            if (currentPage < pages.size() - 1 && isInside(localX, localY, FORWARD_X, ARROW_Y, ARROW_W, ARROW_H)) {
                jumpToPage(currentPage + 1);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY < 0) {
            jumpToPage(currentPage + 1);
            return true;
        }
        if (scrollY > 0) {
            jumpToPage(currentPage - 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_LEFT || keyCode == GLFW.GLFW_KEY_PAGE_UP) {
            jumpToPage(currentPage - 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_RIGHT || keyCode == GLFW.GLFW_KEY_PAGE_DOWN) {
            jumpToPage(currentPage + 1);
            return true;
        }
        if (minecraft != null && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static boolean isInside(double x, double y, int boxX, int boxY, int width, int height) {
        return x >= boxX && x < boxX + width && y >= boxY && y < boxY + height;
    }

    private static MutableComponent text(String key, Object... args) {
        return Component.translatable("screen.sol_valheim_dungeon.food_book." + key, args);
    }

    private static Component rewardKey(String reward, Object amount) {
        return Component.translatable("message.sol_valheim_dungeon.variety.reward." + reward, amount);
    }

    private static String formatNumber(double value) {
        return value == Math.rint(value)
                ? Long.toString((long) value)
                : String.format(Locale.ROOT, "%.2f", value)
                        .replaceAll("0+$", "")
                        .replaceAll("\\.$", "");
    }

    private record FoodGridPage(List<ItemStack> items, boolean eaten) {}
}
