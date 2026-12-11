package dk.magnusjensen.compassbindings;

import dk.magnusjensen.compassbindings.binding.Binding;
import dk.magnusjensen.compassbindings.binding.BoundCompass;
import dk.magnusjensen.compassbindings.config.CompassBindingsConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

/**
 * All of the mod's behaviour. The loader entrypoints only forward events here, on the logical server.
 */
public final class CompassBindings {
    private static int ticksUntilUpdate = 0;

    private CompassBindings() {
    }

    /**
     * @return true if the interaction was handled and vanilla should not run.
     */
    public static boolean onUseEntity(ServerPlayer player, InteractionHand hand, Entity target) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown() || !stack.is(Items.COMPASS) || player.isSpectator()) {
            return false;
        }

        if (target instanceof ServerPlayer targetPlayer) {
            if (!CompassBindingsConfig.CONFIG.allowPlayers.get() || targetPlayer == player) {
                return false;
            }
            if (!canTrack(player, targetPlayer)) {
                player.sendOverlayMessage(message("not_teammate", "You can only bind a compass to players on your team").withStyle(ChatFormatting.RED));
                return true;
            }
            bind(player, hand, Binding.player(targetPlayer.getUUID()), targetPlayer.getName(), positionOf(targetPlayer));
            return true;
        }

        if (target instanceof OwnableEntity ownable && target instanceof LivingEntity) {
            UUID owner = ownerOf(ownable);
            if (!CompassBindingsConfig.CONFIG.allowPets.get() || owner == null) {
                return false;
            }
            if (!owner.equals(player.getUUID())) {
                player.sendOverlayMessage(message("not_owner", "You can only bind a compass to your own pets").withStyle(ChatFormatting.RED));
                return true;
            }
            bind(player, hand, Binding.pet(target.getUUID()), target.getName(), positionOf(target));
            return true;
        }

        return false;
    }

    /**
     * @return true if the interaction was handled and vanilla should not run.
     */
    public static boolean onUseBlock(ServerPlayer player, InteractionHand hand, BlockPos pos) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.COMPASS) || player.isSpectator()) {
            return false;
        }

        ServerLevel level = player.level();
        BlockState state = level.getBlockState(pos);
        if (state.is(Blocks.LODESTONE)) {
            // Let vanilla turn it into a plain lodestone compass, without our binding fighting over the needle.
            if (BoundCompass.get(stack) != null) {
                BoundCompass.clear(stack);
            }
            return false;
        }

        if (!player.isShiftKeyDown() || !CompassBindingsConfig.CONFIG.allowBeds.get() || !isBed(state)) {
            return false;
        }

        BlockPos head = state.getValue(AbstractBedBlock.PART) == BedPart.HEAD ? pos : pos.relative(AbstractBedBlock.getConnectedDirection(state));
        GlobalPos bed = GlobalPos.of(level.dimension(), head);
        bind(player, hand, Binding.bed(bed), state.getBlock().getName(), bed);
        return true;
    }

    public static void onServerTick(MinecraftServer server) {
        if (--ticksUntilUpdate > 0) {
            return;
        }
        ticksUntilUpdate = CompassBindingsConfig.CONFIG.updateIntervalTicks.get();

        for (ServerPlayer holder : server.getPlayerList().getPlayers()) {
            updateCompasses(server, holder);
        }
    }

    public static void updateCompasses(MinecraftServer server, ServerPlayer holder) {
        forEachBoundCompass(holder, (stack, binding) -> {
            Optional<GlobalPos> current = BoundCompass.getTarget(stack);
            Optional<GlobalPos> next = locate(server, holder, binding, current);
            if (shouldUpdate(holder, current, next)) {
                BoundCompass.setTarget(stack, next);
            }
        });
    }

    /**
     * A dead pet can't be told apart from one in an unloaded chunk later on, so compasses bound to it give up now.
     */
    public static void onLivingDeath(LivingEntity entity) {
        if (!(entity instanceof OwnableEntity) || !(entity.level() instanceof ServerLevel level)) {
            return;
        }
        UUID uuid = entity.getUUID();
        for (ServerPlayer holder : level.getServer().getPlayerList().getPlayers()) {
            forEachBoundCompass(holder, (stack, binding) -> {
                if (binding.type() == Binding.Type.PET && uuid.equals(binding.entity())) {
                    BoundCompass.setTarget(stack, Optional.empty());
                }
            });
        }
    }

    private static void bind(ServerPlayer player, InteractionHand hand, Binding binding, Component targetName, GlobalPos targetPos) {
        ItemStack stack = player.getItemInHand(hand);
        Component name = targetName.copy();

        if (binding.equals(BoundCompass.get(stack))) {
            BoundCompass.clear(stack);
            player.sendOverlayMessage(message("unbound", "The compass no longer points to %s", name));
            return;
        }

        // Same rules as a lodestone: a single compass is bound in place, otherwise one is split off the stack.
        boolean inPlace = !player.hasInfiniteMaterials() && stack.getCount() == 1;
        ItemStack bound = inPlace ? stack : stack.copyWithCount(1);
        BoundCompass.bind(bound, binding, name);
        BoundCompass.setTarget(bound, Optional.of(targetPos));
        if (!inPlace) {
            stack.consume(1, player);
            player.getInventory().placeItemBackInInventory(bound, Prediction.SERVER_ONLY);
        }

        player.level().playSound(null, player.blockPosition(), SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.sendOverlayMessage(message("bound", "The compass now points to %s", name));
    }

    private static Optional<GlobalPos> locate(MinecraftServer server, ServerPlayer holder, Binding binding, Optional<GlobalPos> current) {
        return switch (binding.type()) {
            case PET -> {
                Entity pet = findEntity(server, binding.entity());
                // Not found means unloaded (or dead, handled on death), so keep the last known position.
                yield pet != null && pet.isAlive() ? Optional.of(positionOf(pet)) : current;
            }
            case PLAYER -> {
                ServerPlayer target = server.getPlayerList().getPlayer(binding.entity());
                if (target == null || target.isSpectator()) {
                    yield current;
                }
                // Someone who left your team can no longer be followed.
                yield canTrack(holder, target) ? Optional.of(positionOf(target)) : Optional.empty();
            }
            case BED -> {
                GlobalPos bed = binding.bed();
                ServerLevel level = server.getLevel(bed.dimension());
                if (level == null) {
                    yield Optional.empty();
                }
                if (!level.isLoaded(bed.pos())) {
                    yield current;
                }
                yield isBed(level.getBlockState(bed.pos())) ? Optional.of(bed) : Optional.empty();
            }
        };
    }

    /**
     * Every change to a held item makes vanilla clients replay the equip animation, so small moves are skipped.
     * The further away the target is, the less a few blocks change where the needle points.
     */
    private static boolean shouldUpdate(ServerPlayer holder, Optional<GlobalPos> current, Optional<GlobalPos> next) {
        if (current.isEmpty() || next.isEmpty()) {
            return current.isPresent() != next.isPresent();
        }
        GlobalPos from = current.get();
        GlobalPos to = next.get();
        if (!from.dimension().equals(to.dimension())) {
            return true;
        }
        double moved = Math.sqrt(from.pos().distSqr(to.pos()));
        if (moved == 0) {
            return false;
        }
        if (!holder.level().dimension().equals(to.dimension())) {
            // The needle spins in other dimensions anyway.
            return moved >= 16;
        }
        double distance = Math.sqrt(holder.blockPosition().distSqr(to.pos()));
        return moved >= Math.max(2, distance / 16);
    }

    private static void forEachBoundCompass(ServerPlayer player, BoundCompassConsumer consumer) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.is(Items.COMPASS)) {
                continue;
            }
            Binding binding = BoundCompass.get(stack);
            if (binding != null) {
                consumer.accept(stack, binding);
            }
        }
    }

    private static boolean canTrack(ServerPlayer player, ServerPlayer target) {
        return CompassBindingsConfig.CONFIG.allowAnyPlayer.get() || player.isAlliedTo(target);
    }

    private static boolean isBed(BlockState state) {
        return state.getBlock() instanceof AbstractBedBlock;
    }

    private static @Nullable UUID ownerOf(OwnableEntity ownable) {
        EntityReference<LivingEntity> owner = ownable.getOwnerReference();
        return owner == null ? null : owner.getUUID();
    }

    private static @Nullable Entity findEntity(MinecraftServer server, UUID uuid) {
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity != null) {
                return entity;
            }
        }
        return null;
    }

    private static GlobalPos positionOf(Entity entity) {
        return GlobalPos.of(entity.level().dimension(), entity.blockPosition());
    }

    private static MutableComponent message(String key, String fallback, Object... args) {
        return Component.translatableWithFallback("message." + Constants.MOD_ID + "." + key, fallback, args);
    }

    @FunctionalInterface
    private interface BoundCompassConsumer {
        void accept(ItemStack stack, Binding binding);
    }
}
