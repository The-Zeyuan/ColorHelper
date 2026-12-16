package local.colorhelper.mixin;

import java.util.List;
import java.util.Optional;
import local.colorhelper.ClientSupport;
import local.colorhelper.ColorText;
import net.minecraft.client.gui.screens.inventory.BookSignScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BookSignScreen.class)
abstract class BookSendMixin {
    // Unsigned drafts retain their original § characters. Only adapt the payload on signing.
    @ModifyArg(method = "saveChanges", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/protocol/game/ServerboundEditBookPacket;<init>(ILjava/util/List;Ljava/util/Optional;)V"), index = 1)
    private List<String> colorhelper$pages(List<String> pages) {
        return ClientSupport.bookSections() ? pages : ColorText.wireLines(pages);
    }
    @ModifyArg(method = "saveChanges", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/network/protocol/game/ServerboundEditBookPacket;<init>(ILjava/util/List;Ljava/util/Optional;)V"), index = 2)
    private Optional<String> colorhelper$title(Optional<String> title) {
        return ClientSupport.bookSections() ? title : title.map(ColorText::wire);
    }
}
