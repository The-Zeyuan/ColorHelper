package local.colorhelper;

import java.util.function.UnaryOperator;

/** Preserve exactly U+00A7 and keep the field's normal filters for everything else. */
public final class SectionInput {
    private SectionInput() {}

    public static String filter(String text, UnaryOperator<String> normal) {
        int next = text.indexOf('§');
        if (next < 0) return normal.apply(text);
        var result = new StringBuilder(text.length());
        int start=0;
        while (next >= 0) {
            if (next > start) result.append(normal.apply(text.substring(start,next)));
            result.append('§');
            start=next+1;
            next=text.indexOf('§',start);
        }
        if (start < text.length()) result.append(normal.apply(text.substring(start)));
        return result.toString();
    }
}
