package local.colorhelper;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/**
 * Translate only colors and the five legacy text styles. No tags, click actions,
 * player selectors, NBT expressions or command expansion are interpreted.
 */
public final class ColorText {
    private static final String CODES = "0123456789abcdefklmnor";
    private static final char SECTION = '\u00a7';
    private ColorText() {}

    public static String wire(String value) {
        return value == null ? null : value.replace(SECTION, '&');
    }

    // Only a literal sign needs a longer escape. A real color code keeps its
    // two-character representation on the wire, including for older servers.
    static final String SIGN_ESCAPE = "&{s}";
    // Escape a preceding backslash as well, so e.g. two typed slashes
    // followed by a literal sign cannot turn into the reserved wire token.
    private static final String SLASH_ESCAPE = "&{b}";

    public record ChatInput(String wire, boolean literal) {}

    public static String chatWire(String text) {
        return chatInput(text).wire();
    }

    public static ChatInput chatInput(String text) {
        return chatInput(text, false);
    }

    // Stored legacy names already use § codes. Their ampersands are ordinary
    // characters, and a hex prefix is not a supported legacy color.
    private static ChatInput chatInput(String text, boolean storedName) {
        if (text.indexOf(SECTION) < 0 && !text.contains(SIGN_ESCAPE) && !text.contains(SLASH_ESCAPE)) return new ChatInput(text,false);
        boolean meaningful = false;
        for (int i=0; i<text.length();) {
            char c = text.charAt(i);
            if (c == SECTION || (!storedName && c == '&')) {
                if (codeAt(text,i) >= 0) { i+=2; continue; }
                if (!storedName && hexAt(text,i) >= 0) { i+=8; continue; }
            }
            if (!Character.isWhitespace(c)) { meaningful = true; break; }
            i++;
        }
        var out = new StringBuilder(text.length());
        boolean styled = false, literal = false;
        for (int i=0;i<text.length();i++) {
            char c = text.charAt(i);
            if (c == '\\' && i+1 < text.length()) {
                char next = text.charAt(i+1);
                if (next == SECTION) {
                    int before = out.length();
                    while (before > 0 && out.charAt(before-1)=='\\') before--;
                    int count=out.length()-before;
                    if (count>0) {
                        out.setLength(before);
                        out.append(SLASH_ESCAPE.repeat(count));
                    }
                    out.append(SIGN_ESCAPE); literal=true; i++; continue;
                }
                if (!storedName && next == '&') { out.append("\\&"); i++; continue; }
            }
            if (c == '&' && (storedName || text.startsWith(SIGN_ESCAPE,i) || text.startsWith(SLASH_ESCAPE,i))) { out.append("\\&"); continue; }
            if (c == SECTION || c == '&') {
                int length = codeAt(text,i) >= 0 ? 2 : !storedName && hexAt(text,i) >= 0 ? 8 : 0;
                if (meaningful && length > 0 && (i+length < text.length() || styled)) {
                    out.append('&').append(text,i+1,i+length);
                    styled=true; i+=length-1; continue;
                }
                if (c == SECTION) {out.append(SIGN_ESCAPE); literal=true; continue;}
            }
            out.append(c);
        }
        return new ChatInput(out.toString(),literal);
    }

    public static boolean fitsChat(String encoded) {
        return encoded.length() <= 2048 || tryFormat(encoded,false,2048,true) != null;
    }

    public static MutableComponent chat(String encoded) {
        var message = tryFormat(encoded,false,2048,true);
        return message != null ? message : TextLimits.literal(encoded);
    }

    public static Component chatMessage(Component message) {
        if (message == null || !message.getStyle().isEmpty() || !message.getSiblings().isEmpty()
              || !(message.getContents() instanceof net.minecraft.network.chat.contents.PlainTextContents literal)
              || !mightFormat(literal.text())) return message;
        return chat(literal.text());
    }

    public static java.util.List<String> wireLines(java.util.List<String> lines) {
        for (String line : lines) {
            if (line.indexOf(SECTION) >= 0)
                return lines.stream().map(ColorText::wire).toList();
        }
        return lines;
    }

    public static boolean mightFormat(String value) {
        return value != null && (value.indexOf('&') >= 0 || value.indexOf(SECTION) >= 0);
    }

    /** Restore literal glyphs only in the displayed name, leaving its saved string intact. */
    public static MutableComponent legacyLabel(String stored) {
        if (stored.indexOf(SECTION) < 0) return Component.literal(stored);
        var input = chatInput(stored, true);
        return input.literal() ? chat(input.wire()) : Component.literal(stored);
    }

    private static int codeAt(String s, int start) {
        if (start + 1 >= s.length() || (s.charAt(start) != '&' && s.charAt(start) != SECTION)) return -1;
        return CODES.indexOf(Character.toLowerCase(s.charAt(start + 1)));
    }

    private static int hexAt(String s, int start) {
        if (start + 8 > s.length() || s.charAt(start + 1) != '#') return -1;
        int rgb = 0;
        for (int i = start + 2; i < start + 8; i++) {
            int digit = Character.digit(s.charAt(i), 16);
            if (digit < 0) return -1;
            rgb = 16 * rgb + digit;
        }
        return rgb;
    }

    // Minecraft itself clears decorations on every legacy color. Emit the color
    // first, then the active flags once, even when the user entered them in reverse.
    public static String legacy(String value) {
        if (!mightFormat(value)) return value;
        StringBuilder out = new StringBuilder(value.length());
        boolean visible = false, styled = false, reset = false;
        int color = -1, flags = 0, emitted = 0, lastColor = -1;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            int code = codeAt(value,i);
            boolean escapedSection = c == '\\' && i+1 < value.length() && value.charAt(i+1) == SECTION;
            if (escapedSection) {
                c = SECTION; i++;
            } else if (c == '\\' && i+1 < value.length() && value.charAt(i+1) == '&') {
                c = '&'; i++;
            } else if (code >= 0 && (i+2 < value.length() || styled)) {
                styled = true;
                if (code < 16) color = code;
                else if (code == CODES.indexOf('r')) { color = -1; flags = 0; reset = true; }
                else flags |= 1 << (code-16);
                i++;
                continue;
            }
            // Keep an explicit reset when dropping flags, even before another
            // color. Reopening the same label must not make old styles reappear.
            if (reset && ((emitted & ~flags) != 0 || color == -1 && lastColor != -1)) {
                out.append(SECTION).append('r');
                lastColor=-1; emitted=0;
            }
            reset=false;
            if (color != lastColor) {
                if (color != -1) out.append(SECTION).append(CODES.charAt(color));
                emitted=0; lastColor=color;
            }
            if (emitted != flags) {
                for (int bit=0;bit<5;bit++) if (((flags & ~emitted)&(1<<bit))!=0)
                    out.append(SECTION).append(CODES.charAt(16+bit));
                emitted = flags;
            }
            visible |= !Character.isWhitespace(c);
            if (escapedSection) out.append('\\');
            out.append(c);
        }
        return visible ? out.toString() : value;
    }

    /** Retain the active codes without asking the font renderer to wrap the entire draft. */
    public static String previewEnd(String text, int size) {
        if (text.length() <= size) return text;
        int cut = text.length()-size;
        String color = "";
        int decorations = 0;
        int i = 0;
        while (i < cut) {
            char c = text.charAt(i);
            if (c == '\\' && i+1 < text.length() && (text.charAt(i+1)=='&' || text.charAt(i+1)==SECTION)) { i+=2; continue; }
            if (c == SECTION || c == '&') {
                int code = codeAt(text,i);
                if (code >= 0) {
                    if (code < 16) color = text.substring(i,i+2);
                    else if (code == CODES.indexOf('r')) {
                        color = "";
                        decorations = 0;
                    } else decorations |= 1 << (code-16);
                    i += 2;
                    continue;
                }
                if (hexAt(text,i) >= 0) {
                    color = text.substring(i,i+8);
                    i += 8;
                    continue;
                }
            }
            i += Character.charCount(text.codePointAt(i));
        }
        StringBuilder part = new StringBuilder(color);
        for(int bit=0;bit<5;bit++) if ((decorations&(1<<bit))!=0)
            part.append(SECTION).append(CODES.charAt(16+bit));
        return part.append(text,i,text.length()).toString();
    }

    /** Common entry point for anvil previews and both menu result paths.
     * Raw section signs travel unchanged. The reversible chat tokenization
     * stays local, so a sign costs one position regardless of how it is used.
     */
    public static MutableComponent anvilName(String source) {
        return formatWithLiterals(source, true, 2048);
    }

    public static MutableComponent bookPage(String source) {
        return source.indexOf(SECTION) >= 0
            ? formatWithLiterals(source, false, 128) : format(source, false, 128);
    }

    public static MutableComponent signLine(String source) {
        return source.indexOf(SECTION) >= 0
            ? formatWithLiterals(source, false, 2048) : format(source, false);
    }

    private static MutableComponent formatWithLiterals(String source, boolean item, int maxRuns) {
        if (!mightFormat(source)) return TextLimits.literal(source);
        var message = tryFormat(chatInput(source).wire(), item, maxRuns, true);
        if (message != null) return message;
        // Keep the original text readable if it exceeds the style run budget.
        var plain = TextLimits.literal(source);
        if (source.indexOf(SECTION) >= 0) plain.setStyle(Style.EMPTY.withInsertion("§"));
        return plain;
    }

    public static MutableComponent format(String source, boolean item) {
        return item ? anvilName(source) : format(source,false,2048);
    }

    private static MutableComponent format(String source, boolean item, int maxRuns) {
        var message = tryFormat(source,item,maxRuns,false);
        return message != null ? message : TextLimits.literal(source);
    }

    // A caller preparing chat may reject an over-complex draft before sending.
    // Existing item and book formatters keep a plain-text fallback.
    private static MutableComponent tryFormat(String source, boolean item, int maxRuns, boolean decodeLiterals) {
        if (!mightFormat(source)) return TextLimits.literal(source);
        MutableComponent root = Component.empty();
        if (item) root.setStyle(Style.EMPTY.withItalic(false));
        StringBuilder text = new StringBuilder();
        Style style = Style.EMPTY;
        boolean changed = false;
        boolean visible = false;
        int runs = 0;
        for (int i = 0; i < source.length(); i++) {
            char c = source.charAt(i);
            if (c == '\\' && i+1 < source.length() && source.charAt(i+1) == '&') {
                text.append('&'); changed = visible = true; i++;
                continue;
            }
            if (decodeLiterals && c == '&' && source.startsWith(SLASH_ESCAPE,i)) {
                text.append('\\'); changed = visible = true; i+=SLASH_ESCAPE.length()-1;
                continue;
            }
            if (decodeLiterals && c == '&' && source.startsWith(SIGN_ESCAPE, i)) {
                if (!text.isEmpty()) {
                    if (++runs > maxRuns) return null;
                    root.append(TextLimits.literal(text.toString()).setStyle(style));
                    text.setLength(0);
                }
                if (++runs > maxRuns) return null;
                int end = i + SIGN_ESCAPE.length();
                while (source.startsWith(SIGN_ESCAPE,end)) end += SIGN_ESCAPE.length();
                String signs = "§".repeat((end-i)/SIGN_ESCAPE.length());
                root.append(Component.literal(signs).setStyle(style.withInsertion("§")));
                changed = visible = true;
                i = end-1;
                continue;
            }
            if (c == '&' || c == SECTION) {
                int code = codeAt(source, i);
                int hex = code == -1 ? hexAt(source, i) : -1;
                if ((code != -1 || hex != -1) && (i + (hex == -1 ? 2 : 8) < source.length() || changed)) {
                    if (!text.isEmpty()) {
                        // Avoid pathological output sizes on books with many tiny runs.
                        if (++runs > maxRuns) return null;
                        root.append(TextLimits.literal(text.toString()).setStyle(style));
                        text.setLength(0);
                    }
                    changed = true;
                    if (hex != -1) {
                        style = style.withColor(hex);
                        i += 7;
                    } else {
                        ChatFormatting token = ChatFormatting.getByCode(CODES.charAt(code));
                        if (code < 16) style = style.withColor(token);
                        else if (token == ChatFormatting.RESET) style = Style.EMPTY;
                        else style = style.applyFormat(token);
                        i++;
                    }
                    continue;
                }
            }
            visible |= !Character.isWhitespace(c);
            text.append(c);
        }
        if (!changed || !visible) return TextLimits.literal(source);
        if (!text.isEmpty()) {
            if (runs >= maxRuns) return null;
            root.append(TextLimits.literal(text.toString()).setStyle(style));
        }
        return root;
    }

    public static String bookTitle(String value) {
        String styled = legacy(value);
        // Reapplying flags on each new color can expand a short original title.
        // Preserve the original title if another editor provided an unusually
        // dense set of formatting instructions. Never drop text to fit a style.
        return styled.length() <= WrittenBookContent.TITLE_MAX_LENGTH ? styled : value;
    }

    public static WrittenBookContent signedBook(WrittenBookContent book) {
        return new WrittenBookContent(
            book.title().map(ColorText::bookTitle), book.author(), book.generation(),
            book.pages().stream().map(page -> page.map(text -> stylePlain(text, ColorText::bookPage))).toList(), book.resolved());
    }

    public static Component stylePlain(Component original) {
        return stylePlain(original, text -> format(text, false));
    }

    private static Component stylePlain(Component original, java.util.function.Function<String, Component> formatter) {
        if (original == null || !original.getStyle().isEmpty() || !original.getSiblings().isEmpty()
                || !(original.getContents() instanceof net.minecraft.network.chat.contents.PlainTextContents literal)
                || !mightFormat(literal.text())) return original;
        return formatter.apply(literal.text());
    }
}
