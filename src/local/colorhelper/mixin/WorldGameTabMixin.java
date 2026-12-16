package local.colorhelper.mixin;

import local.colorhelper.MenuName;
import net.minecraft.client.gui.components.EditBox;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$GameTab")
abstract class WorldGameTabMixin implements MenuName {
    @Shadow @Final private EditBox nameEdit;

    @Override public EditBox colorhelper$nameField() {
        return nameEdit;
    }
}
