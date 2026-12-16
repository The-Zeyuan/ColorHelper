package local.colorhelper.mixin;

import java.util.List;
import local.colorhelper.ColorText;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AbstractSignEditScreen.class)
abstract class SignSendMixin {
    @ModifyArg(method = "removed", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/protocol/game/ServerboundSignUpdatePacket;<init>(Lnet/minecraft/core/BlockPos;Ljava/util/List;Lnet/minecraft/world/level/block/entity/SignTextSlot;)V"), index = 1)
    private List<String> colorhelper$send(List<String> lines) {
        return ColorText.wireLines(lines);
    }
}
