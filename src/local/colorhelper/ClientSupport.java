package local.colorhelper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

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
        return acceptsSections(Support.AnvilText.TYPE);
    }

    public static boolean bookSections() {
        return acceptsSections(Support.BookText.TYPE);
    }

    public static boolean signSections() {
        return acceptsSections(Support.SignLines.TYPE);
    }

    private static boolean acceptsSections(CustomPacketPayload.Type<?> channel) {
        var game = Minecraft.getInstance();
        if (game == null || game.getConnection() == null || Compatibility.usesPandaColors()) return false;
        return game.hasSingleplayerServer() || ClientPlayNetworking.canSend(channel);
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
