package local.colorhelper;

import local.colorhelper.mixin.SignAccess;

import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookSignScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.EditWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public final class Preview {
    private Preview() {}
    private static String warning;
    private static long warningTime;

    public static void notice(String message) {
        warning = message;
        warningTime = System.nanoTime();
    }

    public static boolean editingSign() {
        var game = Minecraft.getInstance();
        return game != null && game.gui != null && game.gui.screen() instanceof AbstractSignEditScreen;
    }

    public static boolean rejectInsertion(EditBox box, String value, String addition, int start, int end, int limit) {
        var game = Minecraft.getInstance();
        if (game == null || game.gui == null) return false;
        var screen = game.gui.screen();
        if (!(screen instanceof AnvilScreen || screen instanceof ChatScreen) || screen.getFocused() != box) return false;
        if ((long)value.length() - (end-start) + addition.length() > limit) {
            notice("未插入 · 当前上限 " + limit + " 字，原文已保留");
            return true;
        }
        if (screen instanceof AnvilScreen && !TextLimits.fitsName(value.substring(0,start) + addition + value.substring(end))) {
            notice("未插入 · 超出名称存档大小，原文已保留");
            return true;
        }
        return false;
    }

    private static boolean accepts(Screen screen) {
        if (screen instanceof MenuName menu) return menu.colorhelper$editingName();
        if (screen instanceof CreateWorldScreen create)
            return screen.getFocused() instanceof EditBox box
                && Objects.equals(create.getUiState().getName(), box.getValue());
        return screen instanceof ChatScreen || screen instanceof AnvilScreen
            || screen instanceof AbstractSignEditScreen || screen instanceof BookEditScreen
            || screen instanceof BookSignScreen || screen instanceof EditWorldScreen;
    }

    public static boolean acceptsInput() {
        var game = Minecraft.getInstance();
        return game != null && game.gui != null && accepts(game.gui.screen());
    }


    private static String value(Screen screen) {
        if (screen instanceof SignAccess sign) {
            boolean hasCode = false;
            StringBuilder lines = new StringBuilder();
            for (String s : sign.colorhelper$lines()) {
                if (s == null || s.isBlank()) continue;
                if (!lines.isEmpty()) lines.append("&r\n");
                hasCode |= ColorText.mightFormat(s);
                lines.append(s);
            }
            return hasCode ? lines.toString() : "";
        }
        var focus = screen.getFocused();
        if (focus instanceof EditBox edit) return edit.getValue();
        if (focus instanceof MultiLineEditBox page) return page.getValue();
        return "";
    }

    public static void draw(Screen screen, GuiGraphicsExtractor graphics) {
        if (!accepts(screen)) return;
        String raw = value(screen);
        var game = Minecraft.getInstance();
        boolean chat = screen instanceof ChatScreen;
        boolean anvil = screen instanceof AnvilScreen;
        boolean blocked = anvil && ClientSupport.unsupportedAnvilLiteral(raw);
        if (chat || anvil) {
            String info = null;
            boolean alert = false;
            if (warning != null && System.nanoTime() - warningTime < 3_000_000_000L) {
                info = warning;
                alert = true;
            } else if (blocked) {
                info = "未改名 · 显示分节符需要双方安装彩字助手 1.1.2";
                alert = true;
            } else if (chat && raw.length() > TextLimits.VANILLA_CHAT) {
                int max = screen instanceof ChatCapacity cap ? cap.colorhelper$sendLimit() : TextLimits.VANILLA_CHAT;
                alert = raw.length() > max;
                info = alert ? "此连接最多 " + max + " 字 · 未发送" : (raw.startsWith("/") ? "长指令" : "长消息") + " · " + raw.length() + " / " + max;
            } else if (!chat && raw.length() > TextLimits.VANILLA_NAME) {
                info = "长名称 · " + raw.length() + " / " + TextLimits.NAME;
            }
            if (info != null) {
                int width = game.font.width(info);
                int x = Math.max(2,graphics.guiWidth()-width-8);
                int y = chat ? graphics.guiHeight()-72 : 47;
                graphics.fill(x-3,y-2,x+width+3,y+11,0xED161921);
                graphics.text(game.font,info,x,y,alert?0xFFFFCD68:0xFF94E4C4,false);
            }
        }
        if (blocked) return;
        if (chat && raw.startsWith("/")) {
            if (!raw.startsWith("/colorhelper ")) return;
            raw = raw.substring(13);
        }
        if (!ColorText.mightFormat(raw)) return;
        boolean local = screen instanceof EditWorldScreen || screen instanceof CreateWorldScreen
            || screen instanceof MenuName;
        boolean legacy = local || screen instanceof BookSignScreen;
        boolean shortened = raw.length() > 1024;
        if (shortened) raw = ColorText.previewEnd(raw,1024);
        var preview = legacy ? Component.literal(local ? ColorText.legacy(raw) : ColorText.bookTitle(raw))
            : chat ? ColorText.chat(ColorText.chatWire(raw))
            : anvil ? ColorText.anvilName(raw) : ColorText.format(raw,false);
        if (!legacy && preview.getString().equals(raw) && !((chat || anvil) && raw.indexOf('§') >= 0)) return;
        Font font = game.font;
        int w = graphics.guiWidth(), h = graphics.guiHeight();
        if (w < 100 || h < 80) return;
        boolean book = screen instanceof BookEditScreen;
        boolean side = book && w >= 314;
        int width = side ? Math.min(172, (w - 210) / 2) : Math.min(w - 16, chat ? w - 16 : 255);
        String label = !local && !ClientSupport.paired() ? "预览 · 联机需服主支持" :
            book ? "签名后预览" : "彩字预览";
        if (shortened) label += " · 仅预览末段";
        List<FormattedCharSequence> lines = font.split(preview, width - 12);
        if (lines.isEmpty()) return;
        int limit = side ? Math.min(16, (h - 38) / 10) : screen instanceof SignAccess ? 4 : book ? 3 : 2;
        int count = Math.min(limit, lines.size());
        if (count < lines.size()) label += " · 末" + count + "行";
        if (font.width(label) > width-12) label = local || ClientSupport.paired() ? "预览" : "需服主支持";
        int panelHeight = 19 + count * 10;
        int x = side ? w - width - 5 : chat ? 5 : (w - width) / 2;
        int y = side ? (h - panelHeight) / 2 : chat ? h - panelHeight - 17 : 4;
        if (book && !side) {
            if (h < 225 + panelHeight) return;
            y = h - panelHeight - 3;
        }
        graphics.fill(x, y, x + width, y + panelHeight, 0xE5161921);
        graphics.fill(x, y, x + 2, y + panelHeight, 0xFF55FFFF);
        graphics.text(font, label, x + 6, y + 4, 0xFFB8C3D2, false);
        for (int i = 0; i < count; i++) {
            graphics.text(font, lines.get(lines.size() - count + i), x + 6, y + 15 + i * 10, 0xFFFFFFFF);
        }
    }
}
