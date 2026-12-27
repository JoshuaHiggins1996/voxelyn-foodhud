package net.voxelyn.foodhud.client;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.voxelyn.api.client.hud.HudBar;
import net.voxelyn.api.client.hud.HudFrame;
import net.voxelyn.api.client.hud.VanillaHudLayers;
import net.voxelyn.foodhud.FoodHud;
import net.voxelyn.foodhud.FoodValues;
import net.voxelyn.foodhud.Settings;

/**
 * The three HUD layers: exhaustion under the hunger bar, saturation and the held food's hunger over it, and the held
 * food's health estimate over the hearts. Each draws only on frames where vanilla draws that bar, at the place
 * vanilla reports through {@link HudFrame#bar}.
 */
final class HudOverlays {
    /** Saturation outlines (row 0), the exhaustion bar (row 18) and the tooltip's small saturation icons (rows 27, 34). */
    static final Identifier ICONS = FoodHud.id("textures/icons.png");

    private static final Identifier FOOD_EMPTY = Identifier.withDefaultNamespace("hud/food_empty");
    private static final Identifier FOOD_HALF = Identifier.withDefaultNamespace("hud/food_half");
    private static final Identifier FOOD_FULL = Identifier.withDefaultNamespace("hud/food_full");
    private static final Identifier FOOD_EMPTY_HUNGER = Identifier.withDefaultNamespace("hud/food_empty_hunger");
    private static final Identifier FOOD_HALF_HUNGER = Identifier.withDefaultNamespace("hud/food_half_hunger");
    private static final Identifier FOOD_FULL_HUNGER = Identifier.withDefaultNamespace("hud/food_full_hunger");
    private static final Identifier HEART_CONTAINER = Identifier.withDefaultNamespace("hud/heart/container");
    private static final Identifier HEART_CONTAINER_HARDCORE = Identifier.withDefaultNamespace("hud/heart/container_hardcore");
    private static final Identifier HEART_FULL = Identifier.withDefaultNamespace("hud/heart/full");
    private static final Identifier HEART_FULL_HARDCORE = Identifier.withDefaultNamespace("hud/heart/hardcore_full");
    private static final Identifier HEART_HALF = Identifier.withDefaultNamespace("hud/heart/half");
    private static final Identifier HEART_HALF_HARDCORE = Identifier.withDefaultNamespace("hud/heart/hardcore_half");

    private static final int ICON = 9;

    private float unclampedFlashAlpha;
    private float flashAlpha;
    private byte alphaDirection = 1;
    private final IconShake shake = new IconShake();

    static Identifier foodSprite(boolean rotten, int halves) {
        return switch (halves) {
            case 0 -> rotten ? FOOD_EMPTY_HUNGER : FOOD_EMPTY;
            case 1 -> rotten ? FOOD_HALF_HUNGER : FOOD_HALF;
            default -> rotten ? FOOD_FULL_HUNGER : FOOD_FULL;
        };
    }

    static int white(float alpha) {
        return (Math.round(Math.max(0f, Math.min(1f, alpha)) * 255f) << 24) | 0xFFFFFF;
    }

    /** Once a client tick: the held food's overlays fade in and out. */
    void tick() {
        unclampedFlashAlpha += alphaDirection * 0.125F;
        if (unclampedFlashAlpha >= 1.5F) {
            alphaDirection = -1;
        } else if (unclampedFlashAlpha <= -0.5F) {
            alphaDirection = 1;
        }
        flashAlpha = Math.max(0F, Math.min(1F, unclampedFlashAlpha)) * (float) Settings.MAX_FLASH_ALPHA.getAsDouble();
    }

    private void resetFlash() {
        unclampedFlashAlpha = flashAlpha = 0;
        alphaDirection = 1;
    }

    /** The food the overlays are for: the main hand's if the player can eat it, otherwise (if enabled) the off hand's. */
    private static FoodValues.Food heldFood(Player player) {
        FoodValues.Food food = FoodValues.of(player.getMainHandItem());
        if (food != null && food.canBeEatenBy(player)) {
            return food;
        }
        if (Settings.OFFHAND_FOOD.getAsBoolean()) {
            food = FoodValues.of(player.getOffhandItem());
            if (food != null && food.canBeEatenBy(player)) {
                return food;
            }
        }
        return null;
    }

    private static boolean anyFoodOverlay() {
        return Settings.HELD_FOOD_OVERLAY.getAsBoolean() || Settings.SATURATION_OVERLAY.getAsBoolean() || Settings.HEALTH_ESTIMATE.getAsBoolean();
    }

    // ---------------------------------------------------------------- under the hunger bar

    void exhaustion(GuiGraphicsExtractor graphics, HudFrame frame) {
        HudBar bar = frame.bar(VanillaHudLayers.FOOD);
        if (bar == null || !Settings.EXHAUSTION_UNDERLAY.getAsBoolean() || !ServerFoodState.exhaustionKnown()) {
            return;
        }
        float ratio = Math.min(1, Math.max(0, ServerFoodState.exhaustion() / FoodValues.MAX_EXHAUSTION));
        int width = (int) (ratio * 81);
        graphics.blit(GuiPipeline.TEXTURED, ICONS, bar.x() - width, bar.y(), 81 - width, 18, width, ICON, 256, 256, white(0.75F));
    }

    // ---------------------------------------------------------------- over the hunger bar

    void food(GuiGraphicsExtractor graphics, HudFrame frame) {
        HudBar bar = frame.bar(VanillaHudLayers.FOOD);
        Player player = frame.player();
        if (bar == null || player == null || !anyFoodOverlay()) {
            return;
        }
        FoodData stats = player.getFoodData();
        int[] offsets = shake.food(frame.minecraft(), player);
        boolean showSaturation = Settings.SATURATION_OVERLAY.getAsBoolean();
        if (showSaturation) {
            drawSaturation(graphics, bar, offsets, 0, stats.getSaturationLevel(), 1F);
        }

        FoodValues.Food held = heldFood(player);
        if (held == null) {
            resetFlash();
            return;
        }
        if (!Settings.HELD_FOOD_OVERLAY.getAsBoolean()) {
            return;
        }
        int hunger = held.food().nutrition();
        float saturation = held.food().saturation();
        drawHungerRestored(graphics, bar, offsets, hunger, stats.getFoodLevel(), flashAlpha, held.isRotten());

        if (showSaturation) {
            int newFood = stats.getFoodLevel() + hunger;
            float newSaturation = stats.getSaturationLevel() + saturation;
            // Saturation can't go above the hunger level.
            float gained = newSaturation > newFood ? newFood - stats.getSaturationLevel() : saturation;
            drawSaturation(graphics, bar, offsets, gained, stats.getSaturationLevel(), flashAlpha);
        }
    }

    private static void drawSaturation(GuiGraphicsExtractor graphics, HudBar bar, int[] offsets, float gained, float level, float alpha) {
        if (level + gained < 0) {
            return;
        }
        float shown = Math.max(0, Math.min(level + gained, 20));
        // The gained part starts where the current saturation ends.
        int start = gained != 0 ? (int) Math.max(level / 2.0F, 0) : 0;
        int end = (int) Math.ceil(shown / 2.0F);
        int color = white(alpha);
        for (int i = start; i < end && i < 10; i++) {
            float ofIcon = (shown / 2.0F) - i;
            int u = ofIcon >= 1 ? 3 * ICON : ofIcon > .5 ? 2 * ICON : ofIcon > .25 ? ICON : 0;
            graphics.blit(GuiPipeline.TEXTURED, ICONS, bar.iconX(i), bar.rowY(0) + offsets[i], u, 0, ICON, ICON, 256, 256, color);
        }
    }

    private static void drawHungerRestored(GuiGraphicsExtractor graphics, HudBar bar, int[] offsets, int restored, int level,
                                           float alpha, boolean rotten) {
        if (restored <= 0) {
            return;
        }
        int shown = Math.max(0, Math.min(20, level + restored));
        int start = Math.max(0, level / 2);
        int end = (int) Math.ceil(shown / 2.0F);
        for (int i = start; i < end && i < 10; i++) {
            int x = bar.iconX(i);
            int y = bar.rowY(0) + offsets[i];
            graphics.blitSprite(GuiPipeline.TEXTURED, foodSprite(rotten, 0), x, y, ICON, ICON, white(alpha * 0.25F));
            boolean half = i * 2 + 1 == shown;
            graphics.blitSprite(GuiPipeline.TEXTURED, foodSprite(rotten, half ? 1 : 2), x, y, ICON, ICON, white(alpha));
        }
    }

    // ---------------------------------------------------------------- over the hearts

    void health(GuiGraphicsExtractor graphics, HudFrame frame) {
        HudBar bar = frame.bar(VanillaHudLayers.HEALTH);
        Player player = frame.player();
        if (bar == null || player == null || !anyFoodOverlay()) {
            return;
        }
        FoodValues.Food held = heldFood(player);
        if (held == null) {
            resetFlash();
            return;
        }
        if (!shouldEstimateHealth(player, bar)) {
            return;
        }
        float gain = FoodValues.estimatedHealthIncrement(player, held, ServerFoodState.exhaustion(), ServerFoodState.naturalRegeneration());
        float health = player.getHealth();
        float after = Math.min(health + gain, player.getMaxHealth());
        if (after <= health) {
            return;
        }
        boolean hardcore = player.level().getLevelData().isHardcore();
        int[] offsets = shake.health(frame.minecraft(), player, bar.rows() * 10);
        int afterHalves = (int) Math.ceil(after);
        int start = (int) Math.max(0, Math.ceil(health) / 2.0F);
        int end = (int) Math.max(0, Math.ceil(after / 2.0F));
        for (int i = start; i < end && i < offsets.length; i++) {
            int x = bar.iconX(i % 10);
            int y = bar.rowY(i / 10) + offsets[i];
            graphics.blitSprite(GuiPipeline.TEXTURED, hardcore ? HEART_CONTAINER_HARDCORE : HEART_CONTAINER, x, y, ICON, ICON, white(flashAlpha * 0.25F));
            boolean half = i * 2 + 1 == afterHalves;
            Identifier heart = half ? (hardcore ? HEART_HALF_HARDCORE : HEART_HALF) : (hardcore ? HEART_FULL_HARDCORE : HEART_FULL);
            graphics.blitSprite(GuiPipeline.TEXTURED, heart, x, y, ICON, ICON, white(flashAlpha));
        }
    }

    /** The estimate would only confuse while something else is changing the player's health anyway. */
    private static boolean shouldEstimateHealth(Player player, HudBar hearts) {
        if (!Settings.HEALTH_ESTIMATE.getAsBoolean() || hearts.rows() == 0 || hearts.rows() > 100) {
            return false;
        }
        if (player.level().getDifficulty() == Difficulty.PEACEFUL || player.getFoodData().getFoodLevel() >= 18) {
            return false;
        }
        return !player.hasEffect(MobEffects.POISON) && !player.hasEffect(MobEffects.WITHER) && !player.hasEffect(MobEffects.REGENERATION);
    }

    // ---------------------------------------------------------------- vanilla's icon shake

    /**
     * Vanilla moves single icons up or down a pixel: hearts at low health, food icons when there is no saturation.
     * It draws the hearts first and the food after, from one random generator it seeds from the HUD's tick count each
     * frame, so drawing from the same seed in the same order gives the same offsets.
     */
    private static final class IconShake {
        private final Random random = new Random();
        private final int[] food = new int[10];
        private int[] health = new int[0];
        private int tick = -1;
        private int hearts = -1;

        int[] food(Minecraft minecraft, Player player) {
            update(minecraft, player, Math.max(hearts, 0));
            return food;
        }

        int[] health(Minecraft minecraft, Player player, int heartCount) {
            update(minecraft, player, heartCount);
            return health;
        }

        private void update(Minecraft minecraft, Player player, int heartCount) {
            int now = minecraft.gui.hud.getGuiTicks();
            if (now == tick && heartCount == hearts) {
                return;
            }
            tick = now;
            hearts = heartCount;
            if (health.length != heartCount) {
                health = new int[heartCount];
            }
            java.util.Arrays.fill(health, 0);
            java.util.Arrays.fill(food, 0);
            if (!Settings.FOLLOW_ICON_SHAKE.getAsBoolean()) {
                return;
            }
            FoodData stats = player.getFoodData();
            boolean shakeFood = stats.getSaturationLevel() <= 0.0F && now % (stats.getFoodLevel() * 3 + 1) == 0;
            boolean shakeHealth = Math.ceil(player.getHealth()) <= 4;
            random.setSeed((long) (now * 312871));
            // The same count and order as vanilla: every heart from the last to the first, then the ten food icons.
            int vanillaHearts = (int) Math.ceil((player.getMaxHealth() + (float) Math.ceil(player.getAbsorptionAmount())) / 2.0F);
            if (vanillaHearts < 0 || vanillaHearts > 1000) {
                vanillaHearts = 0;
            }
            for (int i = vanillaHearts - 1; i >= 0; i--) {
                int y = shakeHealth ? random.nextInt(2) : 0;
                if (i < health.length) {
                    health[i] = y;
                }
            }
            for (int i = 0; i < food.length; i++) {
                food[i] = shakeFood ? random.nextInt(3) - 1 : 0;
            }
        }
    }
}
