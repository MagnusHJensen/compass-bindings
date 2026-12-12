package dk.magnusjensen.compassbindings.binding;

import dk.magnusjensen.compassbindings.Constants;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Reads and writes a binding on a compass stack.
 * <p>
 * The binding lives in the stack's NBT under {@value #TAG}. Where the needle points uses the vanilla lodestone tags
 * with {@code LodestoneTracked} set to false, so vanilla clients draw it without the mod and vanilla never clears it
 * for lacking a lodestone.
 */
public final class BoundCompass {
    public static final String NAME_KEY = "item." + Constants.MOD_ID + ".bound_compass";
    private static final String TAG = Constants.MOD_ID;
    private static final String LODESTONE_POS = "LodestonePos";
    private static final String LODESTONE_DIMENSION = "LodestoneDimension";
    private static final String LODESTONE_TRACKED = "LodestoneTracked";

    private BoundCompass() {
    }

    public static @Nullable Binding get(ItemStack stack) {
        if (!stack.is(Items.COMPASS)) {
            return null;
        }
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(TAG, Tag.TAG_COMPOUND)) {
            return null;
        }
        CompoundTag tag = root.getCompound(TAG);
        Binding.Type type = Binding.Type.bySerializedName(tag.getString("type"));
        if (type == null) {
            return null;
        }
        return switch (type) {
            case PET, PLAYER -> tag.hasUUID("entity") ? new Binding(type, tag.getUUID("entity"), null) : null;
            case BED -> GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.get("bed")).result().map(Binding::bed).orElse(null);
        };
    }

    public static void bind(ItemStack stack, Binding binding, Component targetName) {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", binding.type().serializedName());
        if (binding.entity() != null) {
            tag.putUUID("entity", binding.entity());
        }
        if (binding.bed() != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, binding.bed()).result().ifPresent(bed -> tag.put("bed", bed));
        }
        stack.getOrCreateTag().put(TAG, tag);

        // Never overwrite a name the player gave the compass in an anvil.
        if (!stack.hasCustomHoverName() || hasOurName(stack)) {
            stack.setHoverName(Component.translatableWithFallback(NAME_KEY, "Compass: %s", targetName)
                .withStyle(style -> style.withItalic(false)));
        }
    }

    public static void clear(ItemStack stack) {
        boolean ourName = hasOurName(stack);
        CompoundTag root = stack.getTag();
        if (root != null) {
            root.remove(TAG);
            root.remove(LODESTONE_POS);
            root.remove(LODESTONE_DIMENSION);
            root.remove(LODESTONE_TRACKED);
        }
        if (ourName) {
            stack.resetHoverName();
        }
        if (stack.getTag() != null && stack.getTag().isEmpty()) {
            stack.setTag(null);
        }
    }

    public static Optional<GlobalPos> getTarget(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(LODESTONE_POS) || !root.contains(LODESTONE_DIMENSION)) {
            return Optional.empty();
        }
        return Level.RESOURCE_KEY_CODEC.parse(NbtOps.INSTANCE, root.get(LODESTONE_DIMENSION)).result()
            .map(dimension -> GlobalPos.of(dimension, NbtUtils.readBlockPos(root.getCompound(LODESTONE_POS))));
    }

    /**
     * An empty target makes the needle spin, the same as a lodestone compass whose lodestone is gone.
     */
    public static void setTarget(ItemStack stack, Optional<GlobalPos> target) {
        CompoundTag root = stack.getOrCreateTag();
        root.putBoolean(LODESTONE_TRACKED, false);
        if (target.isPresent()) {
            root.put(LODESTONE_POS, NbtUtils.writeBlockPos(target.get().pos()));
            encodeDimension(target.get().dimension()).ifPresent(dimension -> root.put(LODESTONE_DIMENSION, dimension));
        } else {
            // Keeping the dimension still marks it as a lodestone compass, which spins without a position.
            root.remove(LODESTONE_POS);
            if (!root.contains(LODESTONE_DIMENSION)) {
                encodeDimension(Level.OVERWORLD).ifPresent(dimension -> root.put(LODESTONE_DIMENSION, dimension));
            }
        }
    }

    private static Optional<Tag> encodeDimension(ResourceKey<Level> dimension) {
        return Level.RESOURCE_KEY_CODEC.encodeStart(NbtOps.INSTANCE, dimension).result();
    }

    private static boolean hasOurName(ItemStack stack) {
        return stack.hasCustomHoverName()
            && stack.getHoverName().getContents() instanceof TranslatableContents contents
            && contents.getKey().equals(NAME_KEY);
    }
}
