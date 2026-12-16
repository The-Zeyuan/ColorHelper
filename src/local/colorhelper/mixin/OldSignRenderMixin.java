package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.colorhelper.Preview;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// 26.3 shapes bidirectional text before calling the drawing routine.
@Mixin(AbstractSignEditScreen.class)
abstract class OldSignRenderMixin {
    // 26.3 checks only pixel width. Zero-width characters can exceed the packet cap.
    @ModifyReturnValue(method = "lambda$new$1", at = @At("RETURN"))
    private boolean colorhelper$fitsSign(boolean fits, SignBlockEntity sign, String text) {
        if (fits && text.length() <= 384) return true;
        Preview.signFull();
        return false;
    }

    @WrapOperation(method = "extractSignText", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)V"))
    private void colorhelper$signDraft(GuiGraphicsExtractor graphics, Font font, String text,
            int x, int y, int color, boolean shadow, Operation<Void> normal) {
        if (text.indexOf('§') < 0) normal.call(graphics, font, text, x, y, color, shadow);
        else graphics.text(font, FormattedCharSequence.forward(text, Style.EMPTY), x, y, color, shadow);
    }

    @WrapOperation(method = {"extractSignText", "lambda$new$1"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I"))
    private int colorhelper$signWidth(Font font, String text, Operation<Integer> normal) {
        return text.indexOf('§') >= 0 ? font.width(Preview.draft(text)) : normal.call(font, text);
    }
}
