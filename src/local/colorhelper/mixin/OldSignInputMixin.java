package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.colorhelper.*;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.util.StringUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// 26.3 only. The 26.4 sign editor uses EditBox.
@Pseudo
@Mixin(targets = "net.minecraft.client.gui.font.TextFieldHelper")
abstract class OldSignInputMixin {
    @ModifyExpressionValue(method = "charTyped", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/input/CharacterEvent;isAllowedChatCharacter()Z"))
    private boolean colorhelper$signKey(boolean accepted, CharacterEvent key) {
        return accepted || (key.codepoint() == '§' && Preview.editingSign());
    }

    @WrapOperation(method = "getClipboardContents", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/ChatFormatting;stripFormatting(Ljava/lang/String;)Ljava/lang/String;"))
    private static String colorhelper$signClipboard(String text, Operation<String> original) {
        return Preview.editingSign()
            ? SectionInput.filter(text, part -> StringUtil.filterText(original.call(part))) : original.call(text);
    }
}
