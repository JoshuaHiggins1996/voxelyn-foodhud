package net.voxelyn.foodhud.client;

/** What only the server knows about the player's food, as last sent by a server that has this mod. */
final class ServerFoodState {
    private ServerFoodState() {}

    private static volatile float exhaustion;
    private static volatile boolean exhaustionKnown;
    private static volatile boolean naturalRegeneration = true;

    static void exhaustion(float value) {
        exhaustion = value;
        exhaustionKnown = true;
    }

    static void naturalRegeneration(boolean enabled) {
        naturalRegeneration = enabled;
    }

    /** Leaving a world: the next server may not have the mod. */
    static void reset() {
        exhaustion = 0;
        exhaustionKnown = false;
        naturalRegeneration = true;
    }

    /** The player's exhaustion, 0 to 4; 0 while the server hasn't said. */
    static float exhaustion() {
        return exhaustion;
    }

    /** False on a server without this mod, which never sends exhaustion. */
    static boolean exhaustionKnown() {
        return exhaustionKnown;
    }

    /** The natural regeneration game rule; assumed on until a server says otherwise. */
    static boolean naturalRegeneration() {
        return naturalRegeneration;
    }
}
