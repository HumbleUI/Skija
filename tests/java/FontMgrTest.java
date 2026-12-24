package io.github.humbleui.skija.test;

import static io.github.humbleui.skija.test.runner.TestRunner.assertArrayEquals;
import static io.github.humbleui.skija.test.runner.TestRunner.assertDoesNotThrow;
import static io.github.humbleui.skija.test.runner.TestRunner.assertEquals;
import static io.github.humbleui.skija.test.runner.TestRunner.assertNotEquals;
import static io.github.humbleui.skija.test.runner.TestRunner.assertNotNull;

import io.github.humbleui.skija.Bitmap;
import io.github.humbleui.skija.Canvas;
import io.github.humbleui.skija.Data;
import io.github.humbleui.skija.Font;
import io.github.humbleui.skija.FontMgr;
import io.github.humbleui.skija.FontStyle;
import io.github.humbleui.skija.Paint;
import io.github.humbleui.skija.Typeface;
import io.github.humbleui.skija.paragraph.FontCollection;
import io.github.humbleui.skija.paragraph.TypefaceFontProvider;
import io.github.humbleui.skija.test.runner.Executable;
import io.github.humbleui.skija.test.runner.TestRunner;

public class FontMgrTest implements Executable {
    @Override
    public void execute() throws Exception {
         TestRunner.testMethod(this, "base");
         TestRunner.testMethod(this, "legacyMakeTypeface");
         TestRunner.testMethod(this, "dWriteUseSystemRenderingParams");
    }

    public void legacyMakeTypeface() {
        try (TypefaceFontProvider empty = new TypefaceFontProvider()) {
            assertEquals(null, empty.legacyMakeTypeface(null, FontStyle.NORMAL));
            assertEquals(null, empty.legacyMakeTypeface("JetBrains Mono", FontStyle.NORMAL));
        }

        try (TypefaceFontProvider fm = new TypefaceFontProvider();
             Typeface jbMono = FontMgr.getDefault().makeFromFile("fonts/JetBrainsMono-Regular.ttf", 0);
             Typeface jbMonoBold = FontMgr.getDefault().makeFromFile("fonts/JetBrainsMono-Bold.ttf", 0);
             Typeface inter = FontMgr.getDefault().makeFromFile("fonts/InterHinted-Regular.ttf", 0))
        {
            fm.registerTypeface(jbMono);
            fm.registerTypeface(jbMonoBold);
            fm.registerTypeface(inter, "Interface");

            try (Typeface face = fm.legacyMakeTypeface("Interface", FontStyle.NORMAL)) {
                assertEquals(inter, face);
            }
            try (Typeface face = fm.legacyMakeTypeface("JetBrains Mono", FontStyle.BOLD)) {
                assertEquals(jbMonoBold, face);
            }

            assertEquals(null, fm.matchFamilyStyle("No Such Family", FontStyle.NORMAL));
            try (Typeface face = fm.legacyMakeTypeface("No Such Family", FontStyle.NORMAL)) {
                assertEquals(jbMono, face);
            }
            try (Typeface face = fm.legacyMakeTypeface(null, FontStyle.NORMAL)) {
                assertEquals(jbMono, face);
            }
        }

        // Only null family: Android returns null for families it can't find
        for (FontStyle style: new FontStyle[] { FontStyle.NORMAL, FontStyle.BOLD }) {
            try (Typeface face = FontMgr.getDefault().legacyMakeTypeface(null, style)) {
                assertNotNull(face);
                assertNotEquals((short) 0, face.getUTF32Glyph('A'));
            }
        }
    }

    public void base() {
        // FontManager
        TypefaceFontProvider fm = new TypefaceFontProvider();
        Typeface jbMono = FontMgr.getDefault().makeFromFile("fonts/JetBrainsMono-Regular.ttf", 0);
        fm.registerTypeface(jbMono);
        Typeface jbMonoBold = FontMgr.getDefault().makeFromFile("fonts/JetBrainsMono-Bold.ttf", 0);
        fm.registerTypeface(jbMonoBold);
        Typeface inter = FontMgr.getDefault().makeFromFile("fonts/InterHinted-Regular.ttf", 0);
        fm.registerTypeface(inter, "Interface");

        assertEquals(2, fm.getFamiliesCount());
        assertEquals("JetBrains Mono", fm.getFamilyName(0));
        assertEquals("Interface", fm.getFamilyName(1));

        try (var ss = fm.makeStyleSet(0)) {
            assertEquals(2, ss.count()); // ?
        }

        try (var ss = fm.makeStyleSet(1)) {
            assertEquals(1, ss.count()); // ?
        }

        // FontStyleSet
        try (var ss = fm.matchFamily("JetBrains Mono")) {
            assertEquals(2, ss.count());
            assertEquals(FontStyle.NORMAL, ss.getStyle(0));
            assertEquals("JetBrains Mono", ss.getStyleName(0));

            assertEquals(FontStyle.BOLD, ss.getStyle(1));
            assertEquals("JetBrains Mono", ss.getStyleName(1));

            assertEquals(2, jbMono.getRefCount());
            try (var face = ss.getTypeface(0)) {
                assertEquals(3, jbMono.getRefCount());
                assertEquals(jbMono, face);
            }
            assertEquals(2, jbMono.getRefCount());

            assertEquals(2, jbMonoBold.getRefCount());
            try (var face = ss.getTypeface(1)) {
                assertEquals(3, jbMonoBold.getRefCount());
                assertEquals(jbMonoBold, face);
            }
            assertEquals(2, jbMonoBold.getRefCount());

            assertEquals(2, jbMono.getRefCount());
            try (var face = ss.matchStyle(FontStyle.NORMAL)) {
                assertEquals(3, jbMono.getRefCount());
                assertEquals(jbMono, face);
            }
            assertEquals(2, jbMono.getRefCount());            

            assertEquals(2, jbMonoBold.getRefCount());
            try (var face = ss.matchStyle(FontStyle.BOLD)) {
                assertEquals(3, jbMonoBold.getRefCount());
                assertEquals(jbMonoBold, face);
            }
            assertEquals(2, jbMonoBold.getRefCount());

            assertEquals(jbMono, ss.matchStyle(FontStyle.ITALIC)); // ?
        }

        assertNotNull(fm.matchFamilyStyle("JetBrains Mono", FontStyle.BOLD));
        assertNotNull(fm.matchFamilyStyle("Interface", FontStyle.NORMAL));

        assertEquals(null, fm.matchFamilyStyleCharacter("JetBrains Mono", FontStyle.BOLD, new String[] {"en-US"}, 65 /* A */)); // ?

        try (var data = Data.makeFromFileName("fonts/JetBrainsMono-Italic.ttf");
             var face = fm.makeFromData(data);
             var ss = fm.matchFamily("JetBrains Mono"); )
        {
            assertEquals(2, fm.getFamiliesCount());
            assertEquals(2, ss.count()); // ?
        }

        fm.close();
    }

    public void dWriteUseSystemRenderingParams() {
        Typeface jbMono = FontMgr.getDefault().makeFromFile("fonts/JetBrainsMono-Regular.ttf", 0);
        Font font = new Font(jbMono, 14);

        try (Bitmap a = new Bitmap();
             Paint p = new Paint();)
        {
            a.allocN32Pixels(10, 20);
            try(Canvas canvas = new Canvas(a)) {
                assertDoesNotThrow(() -> {
                    FontMgr.useSystemRenderingParams(true);
                    canvas.drawString("Test1", 0, 10, font, p);
                    FontMgr.useSystemRenderingParams(false);
                    canvas.drawString("Test2", 0, 20, font, p);
                    }
                );
            }
        }

        font.close();
        jbMono.close();
    }
}
