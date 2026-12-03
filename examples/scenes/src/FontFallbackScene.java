package io.github.humbleui.skija.examples.scenes;

import io.github.humbleui.skija.*;
import io.github.humbleui.skija.paragraph.*;
import io.github.humbleui.types.*;

public class FontFallbackScene extends Scene {
    public final FontCollection fontCollection = new FontCollection().setDefaultFontManager(FontMgr.getDefault());
    public final Font inter11 = new Font(inter, 11);
    public final Paint grayFill = new Paint().setColor(0xFF808080);

    // Families are passed to FontCollection::defaultFallback as a hint.
    // Hints that can't render the character are ignored.
    // These families ship with macOS; on other systems, put your own here
    public final String[] hints = { null, "Hiragino Sans", "PingFang SC", "Songti SC", "Apple SD Gothic Neo", "Helvetica" };
    public final String[] chars = { "刃", "骨", "한", "ॐ" };

    @Override
    public void draw(Canvas canvas, int width, int height, float dpi, int xpos, int ypos) {
        canvas.translate(20, 20);
        canvas.drawString("FontCollection::defaultFallback(char, families, ...)", 0, 13, inter13, blackFill);
        canvas.translate(0, 40);

        float colW = 140;
        for (var hint: hints) {
            canvas.drawString(hint == null ? "no hint" : hint, 0, 40, inter13, blackFill);
            canvas.save();
            canvas.translate(160, 0);
            for (var ch: chars) {
                var families = hint == null ? new String[0] : new String[] { hint };
                try (var typeface = fontCollection.defaultFallback(ch.codePointAt(0), families, FontStyle.NORMAL, "", null)) {
                    if (typeface != null) {
                        try (var font = new Font(typeface, 40)) {
                            canvas.drawString(ch, 0, 40, font, blackFill);
                        }
                        canvas.drawString(typeface.getFamilyName(), 0, 60, inter11, grayFill);
                    }
                }
                canvas.translate(colW, 0);
            }
            canvas.restore();
            canvas.translate(0, 80);
        }
    }
}
