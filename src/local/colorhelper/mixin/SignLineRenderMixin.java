package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.colorhelper.Preview;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// 26.4 adds its own formatter to each of the four EditBox widgets.
@Mixin(AbstractSignEditScreen.class)
abstract class SignLineRenderMixin {
    @WrapOperation(method = "lambda$init$0", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/chat/FormattedText;of(Ljava/lang/String;)Lnet/minecraft/network/chat/FormattedText;"))
    private static FormattedText colorhelper$signDraft(String text, Operation<FormattedText> normal) {
        return text.indexOf('§') >= 0 ? Preview.draft(text) : normal.call(text);
    }

    @WrapOperation(method = "getLineWidth", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I"))
    private int colorhelper$signWidth(Font font, String text, Operation<Integer> normal) {
        return text.indexOf('§') >= 0 ? font.width(Preview.draft(text)) : normal.call(font, text);
    }
}
