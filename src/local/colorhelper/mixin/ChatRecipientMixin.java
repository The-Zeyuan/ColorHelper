package local.colorhelper.mixin;

import local.colorhelper.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A vanilla recipient cannot decode a signed body longer than 256 UTF-16 units. */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class ChatRecipientMixin {
    @Inject(method = "sendPlayerChatMessage", at = @At("HEAD"), cancellable = true)
    private void colorhelper$recipient(PlayerChatMessage message, ChatType.Bound type, CallbackInfo ci) {
        if (message.signedContent().length() <= TextLimits.VANILLA_CHAT) return;
        ServerGamePacketListenerImpl listener = (ServerGamePacketListenerImpl)(Object)this;
        if (ServerPlayNetworking.canSend(listener, Support.TYPE)) return;
        ci.cancel();
        // Stop before advancing this connection's signed chat counters. Use the original
        // server-bound sender identity and the filter mask applied for this recipient.
        Component display = ChatDisplay.forVanilla(message);
        if (display != null) listener.sendDisguisedChatMessage(display, type);
    }
}
