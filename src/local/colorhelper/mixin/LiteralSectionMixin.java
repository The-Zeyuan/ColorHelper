package local.colorhelper.mixin;

import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StringDecomposer.class)
abstract class LiteralSectionMixin {
    // Ordinary strings and all existing legacy color processing are untouched.
    // Only the literal sign components and unformatted anvil overflow carry
    // this insertion marker. Normal legacy components keep vanilla behavior.
    @Inject(method = "iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z",
        at = @At("HEAD"), cancellable = true)
    private static void colorhelper$literalSection(String text, int offset, Style style, Style reset,
            FormattedCharSink sink, CallbackInfoReturnable<Boolean> result) {
        if (!"§".equals(style.getInsertion()) || text.indexOf('§') < 0) return;
        if (offset <= 0) {
            result.setReturnValue(StringDecomposer.iterate(text,style,sink));
        } else if (offset >= text.length()) {
            result.setReturnValue(true);
        } else {
            result.setReturnValue(StringDecomposer.iterate(text.substring(offset),style,
                (i,current,cp) -> sink.accept(offset+i,current,cp)));
        }
    }
}
