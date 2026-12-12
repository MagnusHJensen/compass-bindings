package dk.magnusjensen.compassbindings;

import dk.magnusjensen.compassbindings.config.CompassBindingsConfig;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.neoforged.fml.config.ModConfig;

public class FabricCompassBindings implements ModInitializer {

    @Override
    public void onInitialize() {
        NeoForgeConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.COMMON, CompassBindingsConfig.SPEC);
        ServerTickEvents.END_SERVER_TICK.register(CompassBindings::onServerTick);
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> CompassBindings.onLivingDeath(entity));

        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            // Called once with a hit result (interact at) and once without (interact) for the same click.
            // Only handle the second, or the binding would toggle twice.
            if (hitResult != null || !(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }
            return CompassBindings.onUseEntity(serverPlayer, hand, entity) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        });

        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResult.PASS;
            }
            return CompassBindings.onUseBlock(serverPlayer, hand, hitResult.getBlockPos()) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        });
    }
}
