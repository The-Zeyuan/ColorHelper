package local.colorhelper.mixin;

import local.colorhelper.*;

import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractSignEditScreen.class)
public interface SignAccess {
    @Accessor("messages") String[] colorhelper$lines();
}

