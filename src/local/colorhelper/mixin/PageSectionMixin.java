package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.colorhelper.*;
import net.minecraft.client.gui.components.MultilineTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultilineTextField.class)
abstract class PageSectionMixin {
    @WrapOperation(method = "insertText", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/StringUtil;filterText(Ljava/lang/String;Z)Ljava/lang/String;"))
    private String colorhelper$filter(String text, boolean lines, Operation<String> normal) {
        return text.indexOf('§') >= 0 && Preview.acceptsInput()
            ? SectionInput.filter(text, part -> normal.call(part,lines)) : normal.call(text,lines);
    }
}
