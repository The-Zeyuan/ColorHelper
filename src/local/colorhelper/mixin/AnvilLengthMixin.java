package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import local.colorhelper.TextLimits;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Applies even when Panda Colors owns the actual styling. */
@Mixin(AnvilMenu.class)
abstract class AnvilLengthMixin {
    @ModifyExpressionValue(method = "validateName", at = @At(value = "CONSTANT", args = "intValue=50"))
    private static int colorhelper$longerNames(int current) {
        return Math.max(current, TextLimits.NAME);
    }

    @ModifyReturnValue(method = "validateName", at = @At("RETURN"))
    private static String colorhelper$persistable(String value) {
        return value == null || TextLimits.fitsName(value) ? value : null;
    }
}
