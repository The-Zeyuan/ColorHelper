package local.colorhelper.mixin;

import local.colorhelper.*;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ManageServerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ManageServerScreen.class)
abstract class ServerNameMixin implements MenuName {
    @Shadow private EditBox nameEdit;

    @Override public boolean colorhelper$editingName() {
        return nameEdit != null && nameEdit.isFocused();
    }

    // Only the first getValue() is the name. Never modify the server address.
    @ModifyExpressionValue(method = "onAdd", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/EditBox;getValue()Ljava/lang/String;", ordinal = 0))
    private String colorhelper$storeName(String value) { return ColorText.legacy(value); }
}
