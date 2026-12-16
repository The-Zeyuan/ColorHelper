package local.colorhelper.mixin;

import java.util.function.Function;
import local.colorhelper.SectionInput;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class SignPacketMixin {
    // Both versions map ChatFormatting::stripFormatting over the four sign rows.
    // Keep the original codes for the later text filter and normal sign edit checks.
    @ModifyArg(method = "handleSignUpdate", at = @At(value = "INVOKE",
        target = "Ljava/util/stream/Stream;map(Ljava/util/function/Function;)Ljava/util/stream/Stream;"))
    private Function<String, String> colorhelper$signFormatting(Function<String, String> strip) {
        return line -> SectionInput.filter(line, strip::apply);
    }
}
