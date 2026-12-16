package local.colorhelper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class ClientSupport implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(Support.TYPE, (payload, context) -> {});
    }
    public static boolean literalSupport() {
        var game = Minecraft.getInstance();
        if (game == null || game.getConnection() == null) return false;
        if (game.hasSingleplayerServer()) return !Compatibility.usesPandaColors();
        return ClientPlayNetworking.canSend(Support.Literal.TYPE);
    }

    public static boolean anvilSections() {
        var game = Minecraft.getInstance();
        if (game == null || game.getConnection() == null || Compatibility.usesPandaColors()) return false;
        return game.hasSingleplayerServer() || ClientPlayNetworking.canSend(Support.AnvilText.TYPE);
    }

    public static boolean unsupportedAnvilLiteral(String value) {
        return value.indexOf('§') >= 0 && !anvilSections() && ColorText.chatInput(value).literal();
    }

    public static boolean paired() {
        var game = Minecraft.getInstance();
        if (game == null || game.getConnection() == null) return false;
        if (game.hasSingleplayerServer()) return true;
        return ClientPlayNetworking.canSend(Support.TYPE);
    }
}
