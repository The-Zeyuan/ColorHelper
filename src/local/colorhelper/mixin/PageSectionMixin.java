package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.colorhelper.*;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultilineTextField.class)
abstract class PageSectionMixin {
    @Shadow private int lineLimit;
    @Shadow public abstract int getLineCount();

    // The line limit and the displayed lines must count the same characters.
    @ModifyExpressionValue(method = {"reflowDisplayLines", "overflowsLineLimit"}, at = @At(value = "FIELD",
        target = "Lnet/minecraft/network/chat/Style;EMPTY:Lnet/minecraft/network/chat/Style;"))
    private Style colorhelper$draftStyle(Style original) {
        return Preview.editingBook() ? Preview.DRAFT : original;
    }

    // Drafts written with hidden codes can occupy more lines when reopened.
    // Permit backspace and cut until the page fits again.
    @ModifyExpressionValue(method = "insertText", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/MultilineTextField;overflowsLineLimit(Ljava/lang/String;)Z"))
    private boolean colorhelper$allowShortening(boolean overflow, String insertion) {
        if (overflow && insertion.isEmpty() && getLineCount() > lineLimit && Preview.editingBook()) return false;
        return overflow;
    }

    @WrapOperation(method = "seekCursorLine", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I"))
    private int colorhelper$cursorWidth(Font font, String text, Operation<Integer> normal) {
        return text.indexOf('§') >= 0 && Preview.editingBook()
            ? font.width(Preview.draft(text)) : normal.call(font, text);
    }

    @WrapOperation(method = "insertText", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/StringUtil;filterText(Ljava/lang/String;Z)Ljava/lang/String;"))
    private String colorhelper$filter(String text, boolean lines, Operation<String> normal) {
        return text.indexOf('§') >= 0 && Preview.editingBook()
            ? SectionInput.filter(text, part -> normal.call(part,lines)) : normal.call(text,lines);
    }
}
