package dk.magnusjensen.compassbindings.binding;

import net.minecraft.core.GlobalPos;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.UUID;

/**
 * What a compass is bound to. Pets and players are tracked by UUID, beds by their position.
 */
public record Binding(Type type, @Nullable UUID entity, @Nullable GlobalPos bed) {

    public static Binding pet(UUID uuid) {
        return new Binding(Type.PET, uuid, null);
    }

    public static Binding player(UUID uuid) {
        return new Binding(Type.PLAYER, uuid, null);
    }

    public static Binding bed(GlobalPos pos) {
        return new Binding(Type.BED, null, pos);
    }

    public enum Type {
        PET,
        PLAYER,
        BED;

        public String serializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static @Nullable Type bySerializedName(String name) {
            for (Type type : values()) {
                if (type.serializedName().equals(name)) {
                    return type;
                }
            }
            return null;
        }
    }
}
