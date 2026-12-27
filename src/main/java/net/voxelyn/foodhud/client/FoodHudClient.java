package net.voxelyn.foodhud.client;

import net.voxelyn.api.client.ClientContext;
import net.voxelyn.api.client.ClientEvents;
import net.voxelyn.api.client.ClientLifecycleEvents;
import net.voxelyn.api.client.ClientModInitializer;
import net.voxelyn.api.client.hud.HudPlacement;
import net.voxelyn.api.client.hud.VanillaHudLayers;
import net.voxelyn.api.client.tooltip.TooltipEvents;
import net.voxelyn.foodhud.FoodHud;
import net.voxelyn.foodhud.SyncPayloads;

/** The client half: the HUD layers around vanilla's hunger bar and hearts, the tooltip picture, and what the server sends. */
public final class FoodHudClient implements ClientModInitializer {
    @Override
    public void onInitializeClient(ClientContext ctx) {
        // From a server that has the mod. Without it the saturation is vanilla's (sent with health and hunger
        // changes) and the exhaustion bar stays hidden.
        ctx.network().receivePlay(SyncPayloads.Saturation.TYPE, (payload, context) -> context.minecraft().execute(() -> {
            if (context.minecraft().player != null) {
                context.minecraft().player.getFoodData().setSaturation(payload.saturation());
            }
        }));
        ctx.network().receivePlay(SyncPayloads.Exhaustion.TYPE, (payload, context) -> ServerFoodState.exhaustion(payload.exhaustion()));
        ctx.network().receivePlay(SyncPayloads.NaturalRegeneration.TYPE,
                (payload, context) -> ServerFoodState.naturalRegeneration(payload.enabled()));
        ctx.events().listen(ClientLifecycleEvents.LeaveWorld.class, e -> ServerFoodState.reset());

        HudOverlays overlays = new HudOverlays();
        ctx.hud().add(FoodHud.id("exhaustion"), HudPlacement.before(VanillaHudLayers.FOOD), overlays::exhaustion);
        ctx.hud().add(FoodHud.id("food"), HudPlacement.after(VanillaHudLayers.FOOD), overlays::food);
        ctx.hud().add(FoodHud.id("health"), HudPlacement.after(VanillaHudLayers.HEALTH), overlays::health);
        ctx.events().listen(ClientEvents.TickEnd.class, e -> overlays.tick());

        ctx.tooltipComponent(FoodTooltip.Values.class, FoodTooltip.Picture::new);
        ctx.events().listen(TooltipEvents.Item.class, FoodTooltip::addTo);
    }
}
