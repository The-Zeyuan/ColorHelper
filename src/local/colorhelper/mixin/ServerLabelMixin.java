package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.colorhelper.ColorText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.screens.multiplayer.ServerSelectionList$OnlineServerEntry")
abstract class ServerLabelMixin {
    // The server-provided description and status use other text overloads.
    @WrapOperation(method = "extractContent", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V", ordinal = 0))
    private void colorhelper$serverLabel(GuiGraphicsExtractor graphics, Font font, String name,
            int x, int y, int color, Operation<Void> normal) {
        if (name == null || name.indexOf('§') < 0) normal.call(graphics, font, name, x, y, color);
        else graphics.text(font, ColorText.legacyLabel(name), x, y, color);
    }
}
