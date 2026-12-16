package local.colorhelper.mixin;

import local.colorhelper.*;

import java.util.List;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SignBlockEntity.class)
abstract class SignMixin {
    @ModifyReturnValue(method = "updateMessages", at = @At("RETURN"))
    private static SignText colorhelper$lines(SignText result, List<FilteredText> edits, SignText previous, boolean filteredOnly) {
        var changed = result.asMutable();
        var oldRaw = previous.getMessages(filteredOnly);
        var oldFiltered = previous.getMessages(true);
        var newRaw = result.getMessages(false);
        var newFiltered = result.getMessages(true);
        for (int i=0; i<edits.size() && i<newRaw.size(); i++) {
            Component raw = colorhelper$line(oldRaw.get(i), newRaw.get(i));
            Component filtered = colorhelper$line(oldFiltered.get(i), newFiltered.get(i));
            changed.setLine(i, raw, filtered);
        }
        return changed.asImmutable();
    }

    @Unique
    private static Component colorhelper$line(Component previous, Component next) {
        String text = next.getString();
        if (previous.getString().equals(text)) return previous;
        return ColorText.mightFormat(text) ? ColorText.format(text, false) : next;
    }
}

