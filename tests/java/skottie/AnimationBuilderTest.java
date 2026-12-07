package io.github.humbleui.skija.test.skottie;

import static io.github.humbleui.skija.test.runner.TestRunner.*;

import java.util.*;

import io.github.humbleui.skija.*;
import io.github.humbleui.skija.paragraph.TypefaceFontProvider;
import io.github.humbleui.skija.shaper.*;
import io.github.humbleui.skija.skottie.*;
import io.github.humbleui.skija.test.runner.*;

public class AnimationBuilderTest implements Executable {
    // Single text layer, "AVAWAV" in Inter 24px
    public static final String TEXT_LOTTIE =
        "{\"v\":\"5.7.4\",\"fr\":30,\"ip\":0,\"op\":30,\"w\":100,\"h\":40,"
      + " \"fonts\":{\"list\":[{\"fName\":\"Inter\",\"fFamily\":\"Inter\",\"fStyle\":\"Regular\",\"ascent\":75}]},"
      + " \"layers\":[{\"ty\":5,\"ind\":1,\"ip\":0,\"op\":30,\"st\":0,"
      + "   \"ks\":{\"o\":{\"a\":0,\"k\":100},\"r\":{\"a\":0,\"k\":0},\"p\":{\"a\":0,\"k\":[5,30,0]},\"a\":{\"a\":0,\"k\":[0,0,0]},\"s\":{\"a\":0,\"k\":[100,100,100]}},"
      + "   \"t\":{\"d\":{\"k\":[{\"s\":{\"s\":24,\"f\":\"Inter\",\"t\":\"AVAWAV\",\"j\":0,\"tr\":0,\"lh\":28.8,\"ls\":0,\"fc\":[0,0,0]},\"t\":0}]},"
      + "        \"p\":{},\"m\":{\"g\":1,\"a\":{\"a\":0,\"k\":[0,0]}},\"a\":[]}}]}";

    // Same layer, but "aaa" in all caps, and "A" is a glyph composition
    public static final String GLYPH_LOTTIE = TEXT_LOTTIE
        .replace("\"t\":\"AVAWAV\"", "\"t\":\"aaa\",\"ca\":1")
        .replace("\"fonts\"", "\"assets\":[{\"id\":\"A\",\"w\":50,\"h\":40,\"layers\":[{\"ty\":1,\"ip\":0,\"op\":30,\"ks\":{},\"sw\":50,\"sh\":40,\"sc\":\"#000000\"}]}],"
                           + " \"chars\":[{\"ch\":\"A\",\"fFamily\":\"Inter\",\"style\":\"Regular\",\"w\":60,\"t\":1,\"data\":{\"refId\":\"A\",\"ip\":0,\"op\":30}}],"
                           + " \"fonts\"");

    @Override
    public void execute() throws Exception {
        TestRunner.testMethod(this, "textShapingFactory");
    }

    public void textShapingFactory() throws Exception {
        try (var fontMgr = new TypefaceFontProvider();
             var inter = FontMgr.getDefault().makeFromFile("fonts/InterHinted-Regular.ttf", 0);
             var primitive = ShaperFactory.makePrimitive();
             var harfbuzz = ShaperFactory.makeHarfbuzz();)
        {
            fontMgr.registerTypeface(inter, "Inter");

            byte[] pixelsDefault   = render(TEXT_LOTTIE, fontMgr, null);
            byte[] pixelsPrimitive = render(TEXT_LOTTIE, fontMgr, primitive);
            byte[] pixelsHarfbuzz  = render(TEXT_LOTTIE, fontMgr, harfbuzz);

            assertEquals(true, countPixels(pixelsDefault) > 0);
            assertEquals(true, countPixels(pixelsPrimitive) > 0);
            // Primitive shaper doesn't kern, HarfBuzz does: proves the factory is actually used
            assertEquals(false, Arrays.equals(pixelsPrimitive, pixelsHarfbuzz));
            // Default is HarfBuzz
            assertEquals(true, Arrays.equals(pixelsDefault, pixelsHarfbuzz));

            // Not set is HarfBuzz, too
            try (var builder = new AnimationBuilder().setFontManager(fontMgr);
                 var animation = builder.buildFromString(TEXT_LOTTIE);)
            {
                assertEquals(true, Arrays.equals(render(animation), pixelsHarfbuzz));
            }

            // Animation.makeFrom* have no font manager, text is only drawn if it has glyph compositions.
            // Primitive shaper can't do all caps, HarfBuzz can
            try (var animation = Animation.makeFromString(GLYPH_LOTTIE)) {
                byte[] glyphsPrimitive = render(GLYPH_LOTTIE, null, primitive);
                byte[] glyphsHarfbuzz  = render(GLYPH_LOTTIE, null, harfbuzz);
                assertEquals(false, Arrays.equals(glyphsPrimitive, glyphsHarfbuzz));
                assertEquals(true, Arrays.equals(render(animation), glyphsHarfbuzz));
            }
        }
    }

    public byte[] render(String lottie, FontMgr fontMgr, ShaperFactory factory) {
        try (var builder = new AnimationBuilder().setFontManager(fontMgr).setTextShapingFactory(factory);
             var animation = builder.buildFromString(lottie);)
        {
            return render(animation);
        }
    }

    public byte[] render(Animation animation) {
        try (var bitmap = new Bitmap()) {
            bitmap.allocN32Pixels(100, 40);
            bitmap.erase(0);
            try (var canvas = new Canvas(bitmap)) {
                animation.seek(0).render(canvas);
            }
            return bitmap.readPixels();
        }
    }

    public int countPixels(byte[] pixels) {
        int count = 0;
        for (byte b: pixels)
            if (b != 0)
                ++count;
        return count;
    }
}
