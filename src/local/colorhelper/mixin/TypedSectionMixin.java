package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import local.colorhelper.Preview;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.input.CharacterEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({EditBox.class, MultiLineEditBox.class})
abstract class TypedSectionMixin {
    @ModifyExpressionValue(method = "charTyped", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/input/CharacterEvent;isAllowedChatCharacter()Z"))
    private boolean colorhelper$section(boolean accepted, CharacterEvent key) {
        return accepted || (key.codepoint() == '§' && Preview.acceptsInput(this));
    }
}
