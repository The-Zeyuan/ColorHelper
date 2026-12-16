package local.colorhelper.mixin;

import local.colorhelper.*;

import net.minecraft.client.gui.screens.worldselection.EditWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EditWorldScreen.class)
abstract class WorldNameMixin {
    @ModifyVariable(method = "onRename", at = @At("HEAD"), argsOnly = true)
    private String colorhelper$saveName(String value) { return ColorText.legacy(value); }
}
