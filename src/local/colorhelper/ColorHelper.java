package local.colorhelper;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.ArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.message.v1.ServerMessageDecoratorEvent;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.ChatFormatting;

/** The preview command is private to its sender. It also identifies compatible servers. */
public final class ColorHelper implements ModInitializer {
    // In 26.4 the server requires Minecraft's serializable Brigadier wrapper.
    @SuppressWarnings("unchecked")
    private static ArgumentType<String> greedyText() {
        try {
            var api = Class.forName("net.minecraft.commands.arguments.StringArgument");
            return (ArgumentType<String>) api.getMethod("greedyString").invoke(null);
        } catch (ClassNotFoundException oldVersion) {
            return StringArgumentType.greedyString();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot register /colorhelper", error);
        }
    }

    public static Component copyLink(String label, String value) {
        return Component.literal(label).withStyle(style -> style.withColor(ChatFormatting.AQUA)
            .withUnderlined(true).withClickEvent(new ClickEvent.CopyToClipboard(value)));
    }

    @Override
    public void onInitialize() {
        Support.register();
        if (!Compatibility.usesPandaColors()) {
            ServerMessageDecoratorEvent.EVENT.register((player, message) ->
                player == null ? message : ColorText.chatMessage(message));
        }
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) ->
            dispatcher.register(Commands.literal("colorhelper")
                .executes(ctx -> {
                    ctx.getSource().sendSystemMessage(Component.literal("彩字助手  ·  ")
                        .append(copyLink("[复制分节符]","§")).append("    ")
                        .append(copyLink("[复制彩字示例]","§6§l星光§r·§b仓库")));
                    ctx.getSource().sendSystemMessage(Component.literal("0–f 颜色   l 粗体   o 斜体   n 下划线   m 删除线   k 混淆   r 重置"));
                    ctx.getSource().sendSystemMessage(Component.literal("颜色和样式可交换顺序，r 重置。试色 /colorhelper 文字   ")
                        .append(ColorText.format("§6§l星光§r·§b仓库", false)));
                    return 1;
                })
                .then(Commands.argument("text", greedyText()).executes(ctx -> {
                    String text = ctx.getArgument("text", String.class);
                    ctx.getSource().sendSystemMessage(ColorText.chat(text));
                    return 1;
                }))));
    }
}
