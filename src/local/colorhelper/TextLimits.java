package local.colorhelper;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Limits on the wire and in NBT, independent of the old 50/256-character UI caps. */
public final class TextLimits {
    public static final int VANILLA_CHAT = 256;
    public static final int VANILLA_NAME = 50;
    // Carpet TIS uses 32000, and vanilla command completion accepts up to 32500.
    public static final int CHAT = 32000;
    public static final int NAME = 32767;
    public static final int NBT_BYTES = 65535;
    private TextLimits() {}

    // NBT DataOutput.writeUTF counts UTF-16 surrogate pairs as 3 + 3 bytes.
    public static int modifiedBytes(String value) {
        int bytes = 0;
        for (int i=0; i<value.length(); i++) {
            char c = value.charAt(i);
            bytes += c >= 1 && c <= 127 ? 1 : c <= 2047 ? 2 : 3;
            if (bytes > NBT_BYTES) return bytes;
        }
        return bytes;
    }

    public static boolean fitsName(String name) {
        // Only the optional third-party formatter persists the original name in one NBT string.
        return name.length() <= NAME && (name.length() <= NBT_BYTES / 3
            || !Compatibility.usesPandaColors() || modifiedBytes(name) <= NBT_BYTES);
    }

    // Long plain text in a component can be represented by multiple literal children.
    public static MutableComponent literal(String text) {
        if (text.length() <= NBT_BYTES/3 || modifiedBytes(text) <= NBT_BYTES) return Component.literal(text);
        MutableComponent root = Component.empty();
        for (int a=0,b; a<text.length(); a=b) {
            b = Math.min(text.length(), a+NBT_BYTES/3);
            if (b<text.length() && Character.isHighSurrogate(text.charAt(b-1))) b--;
            root.append(Component.literal(text.substring(a,b)));
        }
        return root;
    }
}
