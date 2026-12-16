package local.colorhelper;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;

public final class ChatDisplay {
    private ChatDisplay() {}
    public static Component forVanilla(PlayerChatMessage message) {
        if (message.isFullyFiltered()) return null;
        if (!message.filterMask().isEmpty()) {
            String visible = message.filterMask().apply(message.signedContent());
            return visible == null ? null : TextLimits.literal(visible);
        }
        return message.unsignedContent() == null
            ? TextLimits.literal(message.signedContent()) : message.unsignedContent();
    }
}
