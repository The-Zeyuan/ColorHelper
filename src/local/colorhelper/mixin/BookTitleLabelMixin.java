package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import local.colorhelper.ColorText;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
abstract class BookTitleLabelMixin {
    @ModifyExpressionValue(method = "getStyledHoverName", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;getHoverName()Lnet/minecraft/network/chat/Component;"))
    private Component colorhelper$bookLabel(Component original) {
        var stack = (ItemStack)(Object)this;
        if (!stack.has(DataComponents.WRITTEN_BOOK_CONTENT) || stack.has(DataComponents.CUSTOM_NAME)) return original;
        var title = stack.get(DataComponents.WRITTEN_BOOK_CONTENT).title().raw();
        if (title.indexOf('§') < 0 || !original.equals(Component.literal(title))) return original;
        return ColorText.legacyLabel(title);
    }
}
