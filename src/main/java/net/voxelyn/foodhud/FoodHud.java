package net.voxelyn.foodhud;

import net.minecraft.resources.Identifier;
import net.voxelyn.api.ModContext;
import net.voxelyn.api.ModInitializer;
import net.voxelyn.api.config.ConfigType;

/**
 * Voxelyn Food HUD: food and saturation information on the HUD and in item tooltips. A modified version of
 * AppleSkin by squeek502 (public domain, see LICENSE and NOTICE.md), rewritten on the Voxelyn mod API.
 *
 * <p>The mod loads on clients and servers, and neither needs the other to have it ({@code "side": "either"}). On a
 * server it only sends each player their saturation and exhaustion, which vanilla doesn't keep the client told of.
 */
public final class FoodHud implements ModInitializer {
    public static final String ID = "foodhud";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    @Override
    public void onInitialize(ModContext ctx) {
        ctx.registerConfig(ConfigType.CLIENT, Settings.SPEC);
        ctx.network().playToClient(SyncPayloads.Saturation.TYPE, SyncPayloads.Saturation.STREAM_CODEC);
        ctx.network().playToClient(SyncPayloads.Exhaustion.TYPE, SyncPayloads.Exhaustion.STREAM_CODEC);
        ctx.network().playToClient(SyncPayloads.NaturalRegeneration.TYPE, SyncPayloads.NaturalRegeneration.STREAM_CODEC);
        ServerSync.register(ctx);
    }
}
