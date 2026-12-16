package local.colorhelper.mixin;

import local.colorhelper.*;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AnvilScreen.class)
abstract class AnvilScreenMixin {
    @ModifyArg(method = "subInit", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/EditBox;setMaxLength(I)V"))
    private int colorhelper$length(int original) {
        return ClientSupport.paired() ? Math.max(original, TextLimits.NAME) : original;
    }

    @ModifyVariable(method = "onNameChanged", at = @At("HEAD"), argsOnly = true)
    private String colorhelper$transmit(String displayed) {
        // Use the original name for both menu prediction and the standard rename packet.
        if (displayed == null || displayed.indexOf('§') < 0 || ClientSupport.anvilSections()) return displayed;
        if (!ColorText.chatInput(displayed).literal()) return ColorText.wire(displayed);

        // An old formatter cannot represent a literal sign. Revert any earlier
        // partial rename to the input item's name while the draft stays editable.
        var input = ((AnvilScreen)(Object)this).getMenu().getSlot(0).getItem();
        return input.isEmpty() ? "" : input.getHoverName().getString();
    }
}
