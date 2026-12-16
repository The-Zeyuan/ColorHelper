package local.colorhelper.mixin;

import local.colorhelper.*;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CreateWorldScreen.class)
abstract class CreateWorldMixin {
    @ModifyExpressionValue(method = "createLevelSettings", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screens/worldselection/WorldCreationUiState;getName()Ljava/lang/String;"))
    private String colorhelper$worldTitle(String value) { return ColorText.legacy(value); }
}

