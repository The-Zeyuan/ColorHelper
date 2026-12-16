package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.colorhelper.*;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ChatScreen.class, priority = 900)
abstract class ChatScreenMixin implements ChatCapacity {
    @Shadow protected EditBox input;
    @Unique private int colorhelper$externalLimit = TextLimits.VANILLA_CHAT;

    // Preserve any longer limit provided by another mod. Limit checking for
    // unsupported servers is done at submit, so the player can still edit a draft.
    @ModifyArg(method = "init", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/EditBox;setMaxLength(I)V"))
    private int colorhelper$editLength(int existing) {
        colorhelper$externalLimit = existing;
        return Math.max(existing, TextLimits.CHAT);
    }

    @Override public int colorhelper$sendLimit() {
        return ClientSupport.paired() ? Math.max(colorhelper$externalLimit, TextLimits.CHAT) : colorhelper$externalLimit;
    }

    @WrapOperation(method = "normalizeChatMessage", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/StringUtil;trimChatMessage(Ljava/lang/String;)Ljava/lang/String;"))
    private String colorhelper$keepLong(String value, Operation<String> original) {
        return value.length() > TextLimits.VANILLA_CHAT ? value : original.call(value);
    }

    @Inject(method = "keyPressed", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screens/ChatScreen;handleChatInput(Ljava/lang/String;Z)V"), cancellable = true)
    private void colorhelper$keepDraft(KeyEvent key, CallbackInfoReturnable<Boolean> ci) {
        if (!colorhelper$canSend(input.getValue())) ci.setReturnValue(true);
    }

    @Inject(method = "handleChatInput", at = @At("HEAD"), cancellable = true)
    private void colorhelper$checkSubmit(String value, boolean saveHistory, CallbackInfo ci) {
        if (!colorhelper$canSend(value)) ci.cancel();
    }

    @Unique private boolean colorhelper$canSend(String value) {
        String trimmed = ((ChatScreen)(Object)this).normalizeChatMessage(value);
        if ((!trimmed.startsWith("/") || trimmed.startsWith("/colorhelper ")) && ColorText.mightFormat(value)) {
            String body = trimmed.startsWith("/") ? trimmed.substring(13) : trimmed;
            var draft = ColorText.chatInput(body);
            boolean supported = ClientSupport.literalSupport();
            if (draft.literal() && !supported) {
                Preview.notice("未发送 · 显示分节符需要双方安装彩字助手 1.1.1");
                return false;
            }
            if (supported && draft.wire().length() > body.length()
                    && (long)trimmed.length()+draft.wire().length()-body.length() > colorhelper$sendLimit()) {
                Preview.notice("未发送 · 分节符转义后超长，已保留输入");
                return false;
            }
            if (supported && !ColorText.fitsChat(draft.wire())) {
                Preview.notice("未发送 · 样式段超过 2,048，已保留输入");
                return false;
            }
        }
        if (trimmed.length() <= TextLimits.VANILLA_CHAT) return true;
        int cap = colorhelper$sendLimit();
        if (trimmed.length() <= cap) return true;
        Preview.notice("未发送 · 此连接最多 " + cap + " 字，已保留输入");
        return false;
    }

    // History and the actual editor retain §. Adapt only at the two network boundaries.
    @ModifyArg(method = "handleChatInput", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;sendChat(Ljava/lang/String;)V"))
    private String colorhelper$chat(String message) {
        return ClientSupport.literalSupport() ? ColorText.chatWire(message) : ColorText.wire(message);
    }

    @ModifyArg(method = "handleChatInput", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/multiplayer/ClientPacketListener;sendCommand(Ljava/lang/String;)V"))
    private String colorhelper$command(String command) {
        if (command.startsWith("colorhelper ") && ClientSupport.literalSupport())
            return "colorhelper " + ColorText.chatWire(command.substring(12));
        return ColorText.wire(command);
    }
}
