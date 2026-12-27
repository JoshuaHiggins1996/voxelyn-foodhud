package net.voxelyn.foodhud;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

/** What a food item gives, and the estimate of how much health eating it restores. Game logic only, no drawing. */
public final class FoodValues {
    private FoodValues() {}

    public static final float REGEN_EXHAUSTION_INCREMENT = 6.0F;
    public static final float MAX_EXHAUSTION = 4.0F;
    /** Vanilla never lets a player's exhaustion pass this (FoodData.addExhaustion). */
    private static final float EXHAUSTION_LIMIT = 40.0F;

    /** A food item's two components. */
    public record Food(ItemStack stack, FoodProperties food, Consumable consumable) {
        public boolean canBeEatenBy(Player player) {
            return player.canEat(food.canAlwaysEat());
        }

        /** True when eating it gives a harmful effect (rotten flesh, raw chicken): drawn with the "hunger" icons. */
        public boolean isRotten() {
            for (var effect : consumable.onConsumeEffects()) {
                if (effect instanceof ApplyStatusEffectsConsumeEffect apply) {
                    for (var instance : apply.effects()) {
                        if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }
    }

    /** The stack's food values, or null when it isn't something to eat. */
    public static Food of(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        FoodProperties food = stack.get(DataComponents.FOOD);
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        return food == null || consumable == null ? null : new Food(stack, food, consumable);
    }

    /**
     * The health eating {@code food} is expected to give back: natural regeneration paid for by the new hunger and
     * saturation, plus a Regeneration effect the food applies.
     *
     * @param exhaustion          the player's exhaustion; 0 when the server doesn't tell us
     * @param naturalRegeneration whether the natural regeneration game rule is on
     */
    public static float estimatedHealthIncrement(Player player, Food food, float exhaustion, boolean naturalRegeneration) {
        if (player.getHealth() <= 0 || player.getHealth() >= player.getMaxHealth()) {
            return 0;
        }
        FoodData stats = player.getFoodData();
        int foodLevel = Math.min(stats.getFoodLevel() + food.food().nutrition(), 20);
        float healthIncrement = 0;

        if (foodLevel >= 18.0F && naturalRegeneration) {
            float saturationLevel = Math.min(stats.getSaturationLevel() + food.food().saturation(), (float) foodLevel);
            healthIncrement = estimatedHealthIncrement(foodLevel, saturationLevel, exhaustion);
        }

        for (var effect : food.consumable().onConsumeEffects()) {
            if (!(effect instanceof ApplyStatusEffectsConsumeEffect apply)) {
                continue;
            }
            for (var instance : apply.effects()) {
                if (instance.getEffect() == MobEffects.REGENERATION) {
                    // Regeneration heals one point every (50 >> amplifier) ticks.
                    healthIncrement += (float) Math.floor(instance.getDuration() / Math.max(50 >> instance.getAmplifier(), 1));
                    break;
                }
            }
        }
        return healthIncrement;
    }

    /** Plays vanilla's food tick forward from the given state until hunger drops below 18, counting health regained. */
    public static float estimatedHealthIncrement(int foodLevel, float saturationLevel, float exhaustionLevel) {
        float health = 0;

        if (!Float.isFinite(exhaustionLevel) || !Float.isFinite(saturationLevel)) {
            return 0;
        }
        // Both numbers come from the server. Far outside vanilla's range, taking 4 off or adding a round no longer
        // changes the float, and the loops below would never end.
        exhaustionLevel = Math.clamp(exhaustionLevel, 0, EXHAUSTION_LIMIT);
        saturationLevel = Math.min(saturationLevel, foodLevel);

        while (foodLevel >= 18) {
            while (exhaustionLevel > MAX_EXHAUSTION) {
                exhaustionLevel -= MAX_EXHAUSTION;
                if (saturationLevel > 0) {
                    saturationLevel = Math.max(saturationLevel - 1, 0);
                } else {
                    foodLevel -= 1;
                }
            }
            // Treat a saturation too small to move the exhaustion's float value as zero, or this never ends.
            if (foodLevel >= 20 && saturationLevel > 1.0e-6F) {
                // Fast regeneration. Only health and exhaustion change in this branch, so it repeats until the
                // exhaustion passes the maximum: add all of those rounds at once instead of looping through them.
                float limitedSaturationLevel = Math.min(saturationLevel, REGEN_EXHAUSTION_INCREMENT);
                float exhaustionUntilAboveMax = Math.nextUp(MAX_EXHAUSTION) - exhaustionLevel;
                int rounds = Math.max(1, (int) Math.ceil(exhaustionUntilAboveMax / limitedSaturationLevel));

                health += (limitedSaturationLevel / REGEN_EXHAUSTION_INCREMENT) * rounds;
                exhaustionLevel += limitedSaturationLevel * rounds;
            } else if (foodLevel >= 18) {
                // Slow regeneration.
                health += 1;
                exhaustionLevel += REGEN_EXHAUSTION_INCREMENT;
            }
        }
        return health;
    }
}
