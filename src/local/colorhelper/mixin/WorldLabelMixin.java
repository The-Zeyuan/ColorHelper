package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import local.colorhelper.ColorText;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.WorldSelectionList$WorldListEntry")
abstract class WorldLabelMixin {
    // Only the display name. The next literal is the folder name and last-played time.
    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/chat/Component;literal(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;", ordinal = 0))
    private MutableComponent colorhelper$worldLabel(MutableComponent name) {
        String text = name.getString();
        return text.indexOf('§') < 0 ? name : ColorText.legacyLabel(text);
    }
}
