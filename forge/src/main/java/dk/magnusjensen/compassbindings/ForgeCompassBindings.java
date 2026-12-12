package dk.magnusjensen.compassbindings;

import dk.magnusjensen.compassbindings.config.CompassBindingsConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(Constants.MOD_ID)
public class ForgeCompassBindings {

    public ForgeCompassBindings() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CompassBindingsConfig.SPEC);

        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                CompassBindings.onServerTick(event.getServer());
            }
        });
        // Lowest priority so a death another mod cancels (a revive, say) doesn't count.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (LivingDeathEvent event) -> CompassBindings.onLivingDeath(event.getEntity()));
        MinecraftForge.EVENT_BUS.addListener(ForgeCompassBindings::onEntityInteract);
        MinecraftForge.EVENT_BUS.addListener(ForgeCompassBindings::onBlockInteract);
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
