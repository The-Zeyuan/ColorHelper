package local.colorhelper.mixin;

import local.colorhelper.*;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.AnvilMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilMenu.class)
abstract class AnvilMixin {
    // Both 26.3 and 26.4 carry sections in the normal rename packet. Preserve
    // exactly that character through the anvil's own validation. Other control
    // characters and the original (possibly modded) length checks stay in place.
    @WrapOperation(method = "validateName", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/util/StringUtil;filterText(Ljava/lang/String;)Ljava/lang/String;"))
    private static String colorhelper$filterName(String value, Operation<String> normal) {
        return SectionInput.filter(value, part -> normal.call(part));
    }

    @ModifyExpressionValue(method = {"createResult", "setItemName"}, require = 2,
        at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"))
    private MutableComponent colorhelper$name(MutableComponent original) {
        String value = original.getString();
        return ColorText.mightFormat(value) || value.length() > TextLimits.NBT_BYTES / 3
                ? ColorText.anvilName(value) : original;
    }
}
