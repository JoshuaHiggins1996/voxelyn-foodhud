package net.voxelyn.foodhud;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.voxelyn.api.ModContext;
import net.voxelyn.api.event.PlayerEvents;
import net.voxelyn.api.event.ServerEvents;
import net.voxelyn.api.network.ServerNetwork;

/**
 * The server half: sends each player their saturation and exhaustion when they change, and everyone the natural
 * regeneration game rule. Players whose client doesn't have this mod are skipped, so vanilla-style clients lose
 * nothing.
 */
final class ServerSync {
    private ServerSync() {}

    private static final Map<UUID, Float> LAST_SATURATION = new ConcurrentHashMap<>();
    private static final Map<UUID, Float> LAST_EXHAUSTION = new ConcurrentHashMap<>();
    /** What clients assume until told otherwise, so it's only sent when it is (or becomes) false. */
    private static volatile boolean naturalRegeneration = true;

    static void register(ModContext ctx) {
        ServerNetwork network = ctx.serverNetwork();
        ctx.events().listen(PlayerEvents.Tick.class, e -> onPlayerTick(network, e.player()));
        ctx.events().listen(PlayerEvents.Joined.class, e -> {
            forget(e.player());
            if (!naturalRegeneration && network.canReceive(e.player(), SyncPayloads.NaturalRegeneration.TYPE)) {
                network.send(e.player(), new SyncPayloads.NaturalRegeneration(false));
            }
        });
        // A respawned player is a new object on the client too, with default food values: send ours again.
        ctx.events().listen(PlayerEvents.Clone.class, e -> forget(e.newPlayer()));
        ctx.events().listen(PlayerEvents.Left.class, e -> forget(e.player()));
        ctx.events().listen(ServerEvents.TickEnd.class, e -> onServerTick(network, e.server()));
        ctx.events().listen(ServerEvents.Stopping.class, e -> {
            LAST_SATURATION.clear();
            LAST_EXHAUSTION.clear();
            naturalRegeneration = true;
        });
    }

    private static void forget(ServerPlayer player) {
        LAST_SATURATION.remove(player.getUUID());
        LAST_EXHAUSTION.remove(player.getUUID());
    }

    private static void onPlayerTick(ServerNetwork network, ServerPlayer player) {
        if (!network.canReceive(player, SyncPayloads.Saturation.TYPE)) {
            return;
        }
        UUID id = player.getUUID();
        float saturation = player.getFoodData().getSaturationLevel();
        Float lastSaturation = LAST_SATURATION.get(id);
        if (lastSaturation == null || lastSaturation != saturation) {
            network.send(player, new SyncPayloads.Saturation(saturation));
            LAST_SATURATION.put(id, saturation);
        }
        float exhaustion = player.getFoodData().exhaustionLevel; // private in vanilla; opened by foodhud.accesswidener
        Float lastExhaustion = LAST_EXHAUSTION.get(id);
        if (lastExhaustion == null || Math.abs(lastExhaustion - exhaustion) >= 0.01f) {
            network.send(player, new SyncPayloads.Exhaustion(exhaustion));
            LAST_EXHAUSTION.put(id, exhaustion);
        }
    }

    private static void onServerTick(ServerNetwork network, MinecraftServer server) {
        boolean now = server.overworld().getGameRules().get(GameRules.NATURAL_HEALTH_REGENERATION);
        if (now != naturalRegeneration) {
            naturalRegeneration = now;
            network.sendToAll(server, new SyncPayloads.NaturalRegeneration(now));
        }
    }
}
