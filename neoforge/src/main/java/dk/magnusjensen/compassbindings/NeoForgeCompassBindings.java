package dk.magnusjensen.compassbindings;

import dk.magnusjensen.compassbindings.config.CompassBindingsConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod(Constants.MOD_ID)
public class NeoForgeCompassBindings {

    public NeoForgeCompassBindings(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, CompassBindingsConfig.SPEC);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> CompassBindings.onServerTick(event.getServer()));
        // Lowest priority so a death another mod cancels (a revive, say) doesn't count.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (LivingDeathEvent event) -> CompassBindings.onLivingDeath(event.getEntity()));
        NeoForge.EVENT_BUS.addListener(NeoForgeCompassBindings::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(NeoForgeCompassBindings::onBlockInteract);
    }

    private static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity() instanceof ServerPlayer player && CompassBindings.onUseEntity(player, event.getHand(), event.getTarget())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static void onBlockInteract(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && CompassBindings.onUseBlock(player, event.getHand(), event.getPos())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }
}
