package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.colorhelper.*;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBox.class)
abstract class EditSectionMixin {
    @Shadow private String value;
    @Shadow private int cursorPos;
    @Shadow private int highlightPos;
    @Shadow private int maxLength;

    @WrapOperation(method = "insertText", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/StringUtil;filterText(Ljava/lang/String;)Ljava/lang/String;"))
    private String colorhelper$filter(String text, Operation<String> normal) {
        return text.indexOf('§') >= 0 && Preview.acceptsInput()
            ? SectionInput.filter(text, part -> normal.call(part)) : normal.call(text);
    }

    // Reject an oversize paste as a whole instead of silently renaming with its prefix.
    @Inject(method = "insertText", at = @At("HEAD"), cancellable = true)
    private void colorhelper$rejectOversize(String text, CallbackInfo ci) {
        int start = Math.min(cursorPos, highlightPos), end = Math.max(cursorPos, highlightPos);
        long size = (long)value.length() - (end-start) + text.length();
        if (size <= maxLength && size <= TextLimits.NBT_BYTES / 3) return;
        if (Preview.rejectInsertion((EditBox)(Object)this, value, text, start, end, maxLength)) ci.cancel();
    }
}
