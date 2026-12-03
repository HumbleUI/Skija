package io.github.humbleui.skija.test;

import static io.github.humbleui.skija.test.runner.TestRunner.*;

import io.github.humbleui.skija.*;
import io.github.humbleui.skija.test.runner.*;

public class GradientTest implements Executable {
    @Override
    public void execute() throws Exception {
        TestRunner.testMethod(this, "colorSpaceVariantsWithoutPositions");
        TestRunner.testMethod(this, "interpolationColorSpace");
        TestRunner.testMethod(this, "hueMethod");
        TestRunner.testMethod(this, "premul");
    }

    /** Color in the middle of a horizontal red -> blue gradient */
    public static int middle(GradientStyle style) {
        return middle(0xFF0000FF, style);
    }

    /** Color in the middle of a horizontal red -> {@code to} gradient */
    public static int middle(int to, GradientStyle style) {
        try (var surface = Surface.makeRaster(ImageInfo.makeN32Premul(101, 1));
             var shader = Shader.makeLinearGradient(0, 0, 101, 0, new int[] { 0xFFFF0000, to }, null, style);
             var paint = new Paint().setShader(shader))
        {
            surface.getCanvas().drawPaint(paint);
            try (var bitmap = new Bitmap()) {
                bitmap.allocPixels(surface.getImageInfo());
                surface.readPixels(bitmap, 0, 0);
                return bitmap.getColor(50, 0);
            }
        }
    }

    public void colorSpaceVariantsWithoutPositions() throws Exception {
        Color4f[] colors = { new Color4f(1, 0, 0, 1), new Color4f(0, 0, 1, 1) };
        var cs = ColorSpace.getSRGB(); // shared instance, don't close
        try (var linear = Shader.makeLinearGradient(0, 0, 100, 0, colors, cs, null, GradientStyle.DEFAULT);
             var radial = Shader.makeRadialGradient(50, 50, 50, colors, cs, null, GradientStyle.DEFAULT);
             var conical = Shader.makeTwoPointConicalGradient(0, 0, 10, 100, 100, 50, colors, cs, null, GradientStyle.DEFAULT);
             var sweep = Shader.makeSweepGradient(50, 50, 0, 360, colors, cs, null, GradientStyle.DEFAULT))
        {
            assertNotEquals(null, linear);
            assertNotEquals(null, radial);
            assertNotEquals(null, conical);
            assertNotEquals(null, sweep);
        }
    }

    public void interpolationColorSpace() throws Exception {
        int destination = middle(GradientStyle.DEFAULT);
        assertEquals(destination, middle(GradientStyle.DEFAULT.withColorSpace(GradientColorSpace.DESTINATION)));
        assertNotEquals(destination, middle(GradientStyle.DEFAULT.withColorSpace(GradientColorSpace.OKLAB)));
        assertNotEquals(destination, middle(GradientStyle.DEFAULT.withColorSpace(GradientColorSpace.SRGB_LINEAR)));
    }

    public void hueMethod() throws Exception {
        // red is 0°, blue is 240°: the shorter arc passes magenta (300°), the longer one passes green (120°)
        var hsl = GradientStyle.DEFAULT.withColorSpace(GradientColorSpace.HSL);
        int shorter = middle(hsl.withHueMethod(GradientHueMethod.SHORTER));
        assertEquals(true, Color.getG(shorter) < 32);
        assertEquals(true, Color.getR(shorter) > 128 && Color.getB(shorter) > 128);

        int longer = middle(hsl.withHueMethod(GradientHueMethod.LONGER));
        assertEquals(true, Color.getG(longer) > 128);
        assertEquals(true, Color.getR(longer) < 32 && Color.getB(longer) < 32);
    }

    public void premul() throws Exception {
        // red -> transparent blue. Premul: transparent blue is (0, 0, 0, 0), so the middle is half-transparent red.
        // Unpremul (default, same as Skia): blue survives, the middle is half-transparent purple.
        int unpremul = middle(0x000000FF, GradientStyle.DEFAULT);
        assertEquals(true, Color.getB(unpremul) > 96);

        int premul = middle(0x000000FF, GradientStyle.DEFAULT.withPremul(true));
        assertEquals(true, Color.getB(premul) < 32);
        assertEquals(true, Color.getR(premul) > 192);
    }
}
