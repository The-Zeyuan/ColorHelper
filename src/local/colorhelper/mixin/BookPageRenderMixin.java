package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.colorhelper.Preview;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.locale.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiLineEditBox.class)
abstract class BookPageRenderMixin {
    // The plain String overload interprets § before drawing, even for unfinished codes.
    @WrapOperation(method = "extractContents", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V"))
    private void colorhelper$drawDraft(GuiGraphicsExtractor graphics, Font font, String text,
            int x, int y, int color, boolean shadow, Operation<Void> normal) {
        if (text.indexOf('§') < 0 || !Preview.editingBook()) {
            normal.call(graphics, font, text, x, y, color, shadow);
            return;
        }
        var draft = Preview.draft(text);
        graphics.text(font, Language.getInstance().getVisualOrder(draft), x, y, color, shadow);
    }

    @WrapOperation(method = "extractContents", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I"))
    private int colorhelper$draftWidth(Font font, String text, Operation<Integer> normal) {
        return text.indexOf('§') >= 0 && Preview.editingBook()
            ? font.width(Preview.draft(text)) : normal.call(font, text);
    }
}
