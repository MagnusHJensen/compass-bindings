package dk.magnusjensen.compassbindings.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Stored in config/, and never synced to clients, since they don't need the mod.
 * Registered natively on NeoForge, and through Forge Config API Port on Fabric.
 */
public final class CompassBindingsConfig {
    public static final CompassBindingsConfig CONFIG;
    public static final ModConfigSpec SPEC;

    public final ModConfigSpec.BooleanValue allowPets;
    public final ModConfigSpec.BooleanValue allowBeds;
    public final ModConfigSpec.BooleanValue allowPlayers;
    public final ModConfigSpec.BooleanValue allowAnyPlayer;
    public final ModConfigSpec.IntValue updateIntervalTicks;

    private CompassBindingsConfig(ModConfigSpec.Builder builder) {
        allowPets = builder
            .comment("Shift-right-clicking a tamed pet you own binds a compass to it.")
            .define("allowPets", true);
        allowBeds = builder
            .comment("Shift-right-clicking a bed binds a compass to it.")
            .define("allowBeds", true);
        allowPlayers = builder
            .comment("Shift-right-clicking another player binds a compass to them.")
            .define("allowPlayers", true);
        allowAnyPlayer = builder
            .comment("If false, you can only bind a compass to players on your scoreboard team (/team).",
                "If true, you can bind a compass to any player.")
            .define("allowAnyPlayer", false);
        updateIntervalTicks = builder
            .comment("How often bound compasses update where they point, in ticks. 20 ticks is one second.")
            .defineInRange("updateIntervalTicks", 20, 1, 1200);
    }

    static {
        Pair<CompassBindingsConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(CompassBindingsConfig::new);
        CONFIG = pair.getLeft();
        SPEC = pair.getRight();
    }
}
