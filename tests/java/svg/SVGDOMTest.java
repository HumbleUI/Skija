package io.github.humbleui.skija.test.svg;

import static io.github.humbleui.skija.test.runner.TestRunner.*;

import java.nio.charset.*;

import io.github.humbleui.skija.*;
import io.github.humbleui.skija.paragraph.TypefaceFontProvider;
import io.github.humbleui.skija.impl.*;
import io.github.humbleui.skija.resources.*;
import io.github.humbleui.skija.shaper.*;
import io.github.humbleui.skija.svg.*;
import io.github.humbleui.skija.test.runner.*;

public class SVGDOMTest implements Executable {
    public static final String TEXT_SVG = "<svg xmlns='http://www.w3.org/2000/svg' width='100' height='40'>"
                                        + "<text x='5' y='30' font-family='Inter' font-size='24' fill='black'>Skija</text>"
                                        + "</svg>";

    // 4x4 opaque red PNG. Skia only supports xlink:href, not SVG 2 href
    public static final String IMAGE_SVG = "<svg xmlns='http://www.w3.org/2000/svg' xmlns:xlink='http://www.w3.org/1999/xlink' width='100' height='40'>"
                                         + "<image x='0' y='0' width='40' height='40' xlink:href='data:image/png;base64,"
                                         + "iVBORw0KGgoAAAANSUhEUgAAAAQAAAAECAYAAACp8Z5+AAAAEklEQVR4nGP4z8DwHxkzkC4AADxAH+HggXe0AAAAAElFTkSuQmCC'/>"
                                         + "</svg>";

    @Override
    public void execute() throws Exception {
        TestRunner.testMethod(this, "textWithoutFontMgr");
        TestRunner.testMethod(this, "textWithCustomFontMgr");
        TestRunner.testMethod(this, "textWithDefaultFontMgr");
        TestRunner.testMethod(this, "textShapingFactory");
        TestRunner.testMethod(this, "imageNeedsResourceProvider");
        TestRunner.testMethod(this, "invalidData");
    }

    public void textWithoutFontMgr() throws Exception {
        try (var data = makeData(TEXT_SVG);
             var empty = new TypefaceFontProvider();
             var dom = new SVGDOMBuilder().setFontManager(empty).buildFromData(data);)
        {
            assertEquals(0, countPixels(dom));
        }
    }

    public void textWithCustomFontMgr() throws Exception {
        try (var data = makeData(TEXT_SVG);
             var fontMgr = new TypefaceFontProvider();
             var inter = FontMgr.getDefault().makeFromFile("fonts/InterHinted-Regular.ttf", 0);)
        {
            fontMgr.registerTypeface(inter, "Inter");
            try (var dom = new SVGDOMBuilder().setFontManager(fontMgr).buildFromData(data)) {
                assertEquals(true, countPixels(dom) > 0);
            }
        }
    }

    @SuppressWarnings("deprecation")
    public void textWithDefaultFontMgr() throws Exception {
        try (var data = makeData(TEXT_SVG)) {
            try (var dom = new SVGDOMBuilder().buildFromData(data)) {
                assertEquals(true, countPixels(dom) > 0);
            }

            try (var dom = new SVGDOMBuilder().setFontManager(null).buildFromData(data)) {
                assertEquals(true, countPixels(dom) > 0);
            }

            try (var dom = SVGDOM.makeFromData(data)) {
                assertEquals(true, countPixels(dom) > 0);
            }

            try (var dom = new SVGDOM(data)) {
                assertEquals(true, countPixels(dom) > 0);
            }
        }
    }

    public void textShapingFactory() throws Exception {
        try (var data = makeData(TEXT_SVG);
             var fontMgr = new TypefaceFontProvider();
             var inter = FontMgr.getDefault().makeFromFile("fonts/InterHinted-Regular.ttf", 0);)
        {
            fontMgr.registerTypeface(inter, "Inter");

            try (var dom = new SVGDOMBuilder().setFontManager(fontMgr).setTextShapingFactory(null).buildFromData(data)) {
                assertEquals(true, countPixels(dom) > 0);
            }

            var factories = new java.util.ArrayList<ShaperFactory>();
            factories.add(ShaperFactory.makeBestAvailable());
            factories.add(ShaperFactory.makeHarfbuzz());
            factories.add(ShaperFactory.makePrimitive());
            if (OperatingSystem.CURRENT == OperatingSystem.MACOS)
                factories.add(ShaperFactory.makeCoreText());
            else {
                boolean thrown = false;
                try (var f = ShaperFactory.makeCoreText()) {
                } catch (UnsupportedOperationException e) {
                    thrown = true;
                }
                assertEquals(true, thrown);
            }

            // Primitive shaper doesn't kern, HarfBuzz does: proves the factory is actually used
            try (var kerned = makeData(TEXT_SVG.replace("Skija", "AVAWAV"));
                 var primitive = ShaperFactory.makePrimitive();
                 var harfbuzz = ShaperFactory.makeHarfbuzz();
                 var domPrimitive = new SVGDOMBuilder().setFontManager(fontMgr).setTextShapingFactory(primitive).buildFromData(kerned);
                 var domHarfbuzz = new SVGDOMBuilder().setFontManager(fontMgr).setTextShapingFactory(harfbuzz).buildFromData(kerned);
                 var domDefault = new SVGDOMBuilder().setFontManager(fontMgr).buildFromData(kerned);)
            {
                assertEquals(false, java.util.Arrays.equals(renderPixels(domPrimitive), renderPixels(domHarfbuzz)));
                assertEquals(true, java.util.Arrays.equals(renderPixels(domDefault), renderPixels(domHarfbuzz)));
            }

            for (var factory: factories) {
                try (factory;
                     var dom = new SVGDOMBuilder().setFontManager(fontMgr).setTextShapingFactory(factory).buildFromData(data))
                {
                    assertEquals(true, countPixels(dom) > 0);
                }
            }
        }
    }

    public void imageNeedsResourceProvider() throws Exception {
        try (var data = makeData(IMAGE_SVG);
             var files = FileResourceProvider.make(".");
             var resources = DataURIResourceProviderProxy.make(files);)
        {
            try (var dom = SVGDOM.makeFromData(data)) {
                assertEquals(0, countPixels(dom));
            }

            try (var dom = new SVGDOMBuilder().setResourceProvider(resources).buildFromData(data)) {
                assertEquals(true, countPixels(dom) > 0);
            }
        }
    }

    public void invalidData() throws Exception {
        try (var data = makeData("<not-svg/>")) {
            boolean thrown = false;
            try (var dom = SVGDOM.makeFromData(data)) {
            } catch (IllegalArgumentException e) {
                thrown = true;
            }
            assertEquals(true, thrown);
        }
    }

    public Data makeData(String svg) {
        return Data.makeFromBytes(svg.getBytes(StandardCharsets.UTF_8));
    }

    public byte[] renderPixels(SVGDOM dom) {
        try (var bitmap = new Bitmap()) {
            bitmap.allocN32Pixels(100, 40);
            bitmap.erase(0);
            try (var canvas = new Canvas(bitmap)) {
                dom.render(canvas);
            }
            return bitmap.readPixels();
        }
    }

    public int countPixels(SVGDOM dom) {
        try (var bitmap = new Bitmap()) {
            bitmap.allocN32Pixels(100, 40);
            bitmap.erase(0);
            try (var canvas = new Canvas(bitmap)) {
                dom.render(canvas);
            }
            int count = 0;
            for (int y = 0; y < 40; ++y)
                for (int x = 0; x < 100; ++x)
                    if (bitmap.getColor(x, y) != 0)
                        ++count;
            return count;
        }
    }
}
