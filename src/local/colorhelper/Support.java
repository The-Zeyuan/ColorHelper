package local.colorhelper;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Fabric advertises registered play channels per connection. No extra data need
 * be sent, no connection is required to support the extension, and ordinary
 * player messages still take the game's signed chat, filter and logging path.
 */
public record Support() implements CustomPacketPayload {
    public static final Type<Support> TYPE = new Type<>(Identifier.fromNamespaceAndPath("colorhelper", "extended_text_v1"));
    @Override public Type<Support> type() { return TYPE; }

    public record Literal() implements CustomPacketPayload {
        public static final Type<Literal> TYPE = new Type<>(Identifier.fromNamespaceAndPath("colorhelper", "literal_section_v1"));
        @Override public Type<Literal> type() { return TYPE; }
    }

    // Renaming uses a different packet from chat. Old peers only understand
    // the ampersand spelling and must not be sent raw section signs.
    public record AnvilText() implements CustomPacketPayload {
        public static final Type<AnvilText> TYPE = new Type<>(Identifier.fromNamespaceAndPath("colorhelper", "anvil_section_v1"));
        @Override public Type<AnvilText> type() { return TYPE; }
    }

    public record BookText() implements CustomPacketPayload {
        public static final Type<BookText> TYPE = new Type<>(Identifier.fromNamespaceAndPath("colorhelper", "book_section_v1"));
        @Override public Type<BookText> type() { return TYPE; }
    }

    public record SignLines() implements CustomPacketPayload {
        public static final Type<SignLines> TYPE = new Type<>(Identifier.fromNamespaceAndPath("colorhelper", "sign_section_v1"));
        @Override public Type<SignLines> type() { return TYPE; }
    }

    public static void register() {
        PayloadTypeRegistry.serverboundPlay().register(SignLines.TYPE, StreamCodec.unit(new SignLines()));
        PayloadTypeRegistry.serverboundPlay().register(BookText.TYPE, StreamCodec.unit(new BookText()));
        PayloadTypeRegistry.serverboundPlay().register(AnvilText.TYPE, StreamCodec.unit(new AnvilText()));
        PayloadTypeRegistry.serverboundPlay().register(Literal.TYPE, StreamCodec.unit(new Literal()));
        if (!Compatibility.usesPandaColors()) {
            ServerPlayNetworking.registerGlobalReceiver(SignLines.TYPE, (payload, context) -> {});
            ServerPlayNetworking.registerGlobalReceiver(BookText.TYPE, (payload, context) -> {});
            ServerPlayNetworking.registerGlobalReceiver(AnvilText.TYPE, (payload, context) -> {});
            ServerPlayNetworking.registerGlobalReceiver(Literal.TYPE, (payload, context) -> {});
        }
        PayloadTypeRegistry.serverboundPlay().register(TYPE, StreamCodec.unit(new Support()));
        PayloadTypeRegistry.clientboundPlay().register(TYPE, StreamCodec.unit(new Support()));
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) -> {});
    }
}
