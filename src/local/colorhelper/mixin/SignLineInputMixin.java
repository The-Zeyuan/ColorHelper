package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.colorhelper.SectionInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

// 26.4 removes whole color pairs before handing pasted text to EditBox.
@Pseudo
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen$SignLineEditBox")
abstract class SignLineInputMixin {
    @WrapOperation(method = "insertText", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/ChatFormatting;stripFormatting(Ljava/lang/String;)Ljava/lang/String;"))
    private String colorhelper$signPaste(String text, Operation<String> normal) {
        return SectionInput.filter(text, part -> normal.call(part));
    }
}
