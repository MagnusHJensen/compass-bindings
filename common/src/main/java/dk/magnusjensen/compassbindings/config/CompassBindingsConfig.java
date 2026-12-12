package dk.magnusjensen.compassbindings.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Stored in config/, and never synced to clients, since they don't need the mod.
 * Registered natively on Forge, and through Forge Config API Port on Fabric.
 */
public final class CompassBindingsConfig {
    public static final CompassBindingsConfig CONFIG;
    public static final ForgeConfigSpec SPEC;

    public final ForgeConfigSpec.BooleanValue allowPets;
    public final ForgeConfigSpec.BooleanValue allowBeds;
    public final ForgeConfigSpec.BooleanValue allowPlayers;
    public final ForgeConfigSpec.BooleanValue allowAnyPlayer;
    public final ForgeConfigSpec.IntValue updateIntervalTicks;

    private CompassBindingsConfig(ForgeConfigSpec.Builder builder) {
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
        Pair<CompassBindingsConfig, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(CompassBindingsConfig::new);
        CONFIG = pair.getLeft();
        SPEC = pair.getRight();
    }
}
