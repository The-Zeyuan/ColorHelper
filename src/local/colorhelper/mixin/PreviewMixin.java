package local.colorhelper.mixin;

import local.colorhelper.*;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class PreviewMixin {
    // The remaining arguments changed in 26.4. Both versions have a single extractor.
    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("TAIL"))
    private void colorhelper$preview(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
        Preview.draw((Screen)(Object)this, graphics);
    }
}

