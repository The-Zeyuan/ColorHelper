package local.colorhelper.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import local.colorhelper.TextLimits;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Only change the two bounded strings. The actual fields and packet format stay intact. */
@Mixin({ServerboundChatPacket.class, SignedMessageBody.Packed.class})
abstract class ChatLengthMixin {
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "CONSTANT", args = "intValue=256"))
    private static int colorhelper$extendedChat(int current) {
        return Math.max(current, TextLimits.CHAT);
    }
}
