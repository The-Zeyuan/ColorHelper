package local.colorhelper.mixin;

import local.colorhelper.*;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.component.WrittenBookContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class BookMixin {
    @ModifyExpressionValue(method = "signBook", at = @At(value = "NEW", target = "net/minecraft/world/item/component/WrittenBookContent"))
    private WrittenBookContent colorhelper$sign(WrittenBookContent book) {
        // Keep the game's distinct raw and filtered variants, author and generation.
        return ColorText.signedBook(book);
    }
}
