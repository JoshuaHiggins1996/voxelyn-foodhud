package net.voxelyn.foodhud;

import net.voxelyn.api.config.ConfigSpec;

/** The player's own settings (config/foodhud-client.toml, and the Mods menu). */
public final class Settings {
    private Settings() {}

    public static final ConfigSpec SPEC;
    public static final ConfigSpec.BooleanValue TOOLTIP_WITH_SHIFT;
    public static final ConfigSpec.BooleanValue TOOLTIP_ALWAYS;
    public static final ConfigSpec.BooleanValue SATURATION_OVERLAY;
    public static final ConfigSpec.BooleanValue HELD_FOOD_OVERLAY;
    public static final ConfigSpec.BooleanValue OFFHAND_FOOD;
    public static final ConfigSpec.BooleanValue EXHAUSTION_UNDERLAY;
    public static final ConfigSpec.BooleanValue HEALTH_ESTIMATE;
    public static final ConfigSpec.BooleanValue FOLLOW_ICON_SHAKE;
    public static final ConfigSpec.DoubleValue MAX_FLASH_ALPHA;

    static {
        ConfigSpec.Builder b = new ConfigSpec.Builder();
        b.push("tooltip");
        TOOLTIP_WITH_SHIFT = b.comment("Show a food's hunger and saturation in its tooltip while Shift is held.")
                .define("showWithShift", true);
        TOOLTIP_ALWAYS = b.comment("Show a food's hunger and saturation in its tooltip without holding Shift.")
                .define("showAlways", true);
        b.pop();
        b.push("hud");
        SATURATION_OVERLAY = b.comment("Show your saturation as an outline on the hunger bar.")
                .define("saturation", true);
        HELD_FOOD_OVERLAY = b.comment("Show the hunger (and saturation) the food in your hand would restore, flashing on the hunger bar.")
                .define("heldFood", true);
        OFFHAND_FOOD = b.comment("Also do this for food in your off hand, when the main hand holds nothing you can eat.")
                .define("offhandFood", true);
        EXHAUSTION_UNDERLAY = b.comment("Show exhaustion as a bar behind the hunger bar. Needs the mod on the server too.")
                .define("exhaustion", true);
        HEALTH_ESTIMATE = b.comment("Show the health the food in your hand is expected to restore, flashing on the hearts.")
                .define("healthEstimate", true);
        FOLLOW_ICON_SHAKE = b.comment("Move the overlays with the game's own icon shake (low health, hunger with no saturation).")
                .define("followIconShake", true);
        MAX_FLASH_ALPHA = b.comment("How solid the flashing icons get at their brightest: 0 is invisible, 1 is solid.")
                .defineInRange("maxFlashAlpha", 0.65, 0.0, 1.0);
        b.pop();
        SPEC = b.build();
    }
}
