package dk.magnusjensen.compassbindings.binding;

import dk.magnusjensen.compassbindings.Constants;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Reads and writes a binding on a compass stack.
 * <p>
 * The binding lives in the {@code minecraft:custom_data} component. Where the needle points is a vanilla
 * {@code minecraft:lodestone_tracker} with {@code tracked} set to false, so vanilla clients draw it without the mod
 * and vanilla never clears it for lacking a lodestone.
 */
public final class BoundCompass {
    public static final String NAME_KEY = "item." + Constants.MOD_ID + ".bound_compass";
    private static final String TAG = Constants.MOD_ID;

    private BoundCompass() {
    }

    public static @Nullable Binding get(ItemStack stack) {
        if (!stack.is(Items.COMPASS)) {
            return null;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return null;
        }
        CompoundTag root = data.copyTag();
        if (!root.contains(TAG, Tag.TAG_COMPOUND)) {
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
        CustomData.update(DataComponents.CUSTOM_DATA, stack, root -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("type", binding.type().serializedName());
            if (binding.entity() != null) {
                tag.putUUID("entity", binding.entity());
            }
            if (binding.bed() != null) {
                GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, binding.bed()).result().ifPresent(bed -> tag.put("bed", bed));
            }
            root.put(TAG, tag);
        });

        // Never overwrite a name the player gave the compass in an anvil.
        if (!stack.has(DataComponents.CUSTOM_NAME) || hasOurName(stack)) {
            stack.set(DataComponents.CUSTOM_NAME, Component.translatableWithFallback(NAME_KEY, "Compass: %s", targetName)
                .withStyle(style -> style.withItalic(false)));
        }
    }

    public static void clear(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, root -> root.remove(TAG));
        if (stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
        }
        stack.remove(DataComponents.LODESTONE_TRACKER);
        if (hasOurName(stack)) {
            stack.remove(DataComponents.CUSTOM_NAME);
        }
    }

    public static Optional<GlobalPos> getTarget(ItemStack stack) {
        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        return tracker == null ? Optional.empty() : tracker.target();
    }

    /**
     * An empty target makes the needle spin, the same as a lodestone compass whose lodestone is gone.
     */
    public static void setTarget(ItemStack stack, Optional<GlobalPos> target) {
        stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(target, false));
    }

    private static boolean hasOurName(ItemStack stack) {
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        return name != null && name.getContents() instanceof TranslatableContents contents && contents.getKey().equals(NAME_KEY);
    }
}
