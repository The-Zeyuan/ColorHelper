package local.colorhelper.mixin;

import java.util.List;
import local.colorhelper.ClientSupport;
import local.colorhelper.ColorText;
import local.colorhelper.Preview;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractSignEditScreen.class)
abstract class SignSendMixin {
    @Inject(method = "setMessage", at = @At("TAIL"))
    private void colorhelper$edited(CallbackInfo ci) {
        Preview.signChanged();
    }

    @ModifyArg(method = "removed", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/protocol/game/ServerboundSignUpdatePacket;<init>(Lnet/minecraft/core/BlockPos;Ljava/util/List;Lnet/minecraft/world/level/block/entity/SignTextSlot;)V"), index = 1)
    private List<String> colorhelper$send(List<String> lines) {
        return ClientSupport.signSections() ? lines : ColorText.wireLines(lines);
    }
}
