package net.voxelyn.foodhud.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.voxelyn.api.client.tooltip.TooltipEvents;
import net.voxelyn.api.client.tooltip.TooltipPictureLine;
import net.voxelyn.foodhud.FoodHud;
import net.voxelyn.foodhud.FoodValues;
import net.voxelyn.foodhud.Settings;
import org.joml.Matrix3x2fStack;

/** A food's hunger and saturation, drawn as two rows of icons at the bottom of its tooltip. */
final class FoodTooltip {
    private FoodTooltip() {}

    private static final Identifier NEGATIVE_OUTLINE = FoodHud.id("tooltip_hunger_outline");

    /** The picture's data: what the food gives. */
    record Values(int hunger, float saturation, boolean rotten) implements TooltipComponent {}

    /** {@code TooltipEvents.Item}: adds the picture as the tooltip's last line. */
    static void addTo(TooltipEvents.Item event) {
        ItemStack stack = event.stack();
        if (!shouldShow(stack, event.flag())) {
            return;
        }
        FoodValues.Food food = FoodValues.of(stack);
        if (food == null || food.food().nutrition() == 0) {
            return;
        }
        event.lines().add(TooltipPictureLine.of(new Values(food.food().nutrition(), food.food().saturation(), food.isRotten())));
    }

    private static boolean shouldShow(ItemStack stack, TooltipFlag flag) {
        if (stack.isEmpty()) {
            return false;
        }
        // As vanilla does for its own lines: an item that hides its tooltip shows nothing outside creative mode.
        if (!flag.isCreative() && stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT).hideTooltip()) {
            return false;
        }
        return Settings.TOOLTIP_ALWAYS.getAsBoolean() || (Settings.TOOLTIP_WITH_SHIFT.getAsBoolean() && shiftDown());
    }

    private static boolean shiftDown() {
        return InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
    }

    /** Draws {@link Values}: hunger icons, then smaller saturation icons under them. More than ten become "x12". */
    static final class Picture implements ClientTooltipComponent {
        private final Values values;
        private final int hungerIcons;
        private final String hungerText;
        private final int saturationIcons;
        private final String saturationText;

        Picture(Values values) {
            this.values = values;
            int hunger = (int) Math.ceil(Math.abs(values.hunger()) / 2f);
            if (hunger > 10) {
                hungerText = "x" + ((values.hunger() < 0 ? -1 : 1) * hunger);
                hunger = 1;
            } else {
                hungerText = null;
            }
            hungerIcons = hunger;
            int saturation = (int) Math.ceil(Math.abs(values.saturation()) / 2f);
            if (saturation > 10 || saturation == 0) {
                saturationText = "x" + ((values.saturation() < 0 ? -1 : 1) * saturation);
                saturation = 1;
            } else {
                saturationText = null;
            }
            saturationIcons = saturation;
        }

        @Override
        public int getHeight(Font font) {
            // The hunger row, a gap, the saturation row, and room before the next line.
            return 9 + 1 + 7 + 3;
        }

        @Override
        public int getWidth(Font font) {
            int hungerWidth = hungerIcons * 9 + (hungerText != null ? font.width(hungerText) : 0);
            int saturationWidth = saturationIcons * 7 + (saturationText != null ? font.width(saturationText) : 0);
            return Math.max(hungerWidth, saturationWidth);
        }

        @Override
        public void extractImage(Font font, int left, int top, int width, int height, GuiGraphicsExtractor graphics) {
            Matrix3x2fStack pose = graphics.pose();
            int hunger = values.hunger();
            boolean rotten = values.rotten();

            // Right to left, so a half icon ends up on the left as it does on the HUD.
            int x = left + (hungerIcons - 1) * 9;
            int y = top;
            for (int i = 0; i < hungerIcons * 2; i += 2) {
                graphics.blitSprite(GuiPipeline.TEXTURED, HudOverlays.foodSprite(false, 0), x, y, 9, 9);
                if (hunger < 0) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, NEGATIVE_OUTLINE, x, y, 9, 9, 0xFFFFFFFF);
                } else if (hunger > i) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, HudOverlays.foodSprite(rotten, hunger - 1 == i ? 1 : 2), x, y, 9, 9);
                }
                x -= 9;
            }
            if (hungerText != null) {
                smallText(graphics, pose, font, hungerText, x + 18, y, 2);
            }

            float saturation = Math.abs(values.saturation());
            x = left + (saturationIcons - 1) * 7;
            y += 10;
            for (int i = 0; i < saturationIcons * 2; i += 2) {
                float ofIcon = (saturation - i) / 2f;
                int u = ofIcon >= 1 ? 21 : ofIcon > 0.5 ? 14 : ofIcon > 0.25 ? 7 : ofIcon > 0 ? 0 : 28;
                int v = values.saturation() >= 0 ? 27 : 34;
                graphics.blit(GuiPipeline.TEXTURED, HudOverlays.ICONS, x, y, u, v, 7, 7, 256, 256, HudOverlays.white(saturation <= i ? 0.5F : 1F));
                x -= 7;
            }
            if (saturationText != null) {
                smallText(graphics, pose, font, saturationText, x + 14, y, 1);
            }
        }

        private static void smallText(GuiGraphicsExtractor graphics, Matrix3x2fStack pose, Font font, String text, int x, int y, int dy) {
            pose.pushMatrix();
            pose.translate(x, y);
            pose.scale(0.75f, 0.75f);
            graphics.text(font, text, 2, dy, 0xFFAAAAAA);
            pose.popMatrix();
        }
    }
}
