package io.github.humbleui.skija.test;

import static io.github.humbleui.skija.test.runner.TestRunner.*;

import io.github.humbleui.skija.*;
import io.github.humbleui.skija.test.runner.*;

public class CodecTest implements Executable {
    @Override
    public void execute() throws Exception {
        TestRunner.testMethod(this, "formats");
        TestRunner.testMethod(this, "maxDecodeMemory");
    }

    @SuppressWarnings("deprecation")
    public void formats() throws Exception {
        try (var surface = Surface.makeRaster(ImageInfo.makeN32Premul(8, 8))) {
            surface.getCanvas().clear(0xFFCC3344);
            try (var image = surface.makeImageSnapshot();
                 var png = EncoderPNG.encode(image);
                 var jpeg = EncoderJPEG.encode(image);
                 var webp = EncoderWEBP.encode(image);
                 var pngCodec = Codec.makeFromData(png);
                 var jpegCodec = Codec.makeFromData(jpeg);
                 var webpCodec = Codec.makeFromData(webp))
            {
                assertEquals(EncodedImageFormat.PNG, pngCodec.getEncodedImageFormat());
                assertEquals(EncodedImageFormat.JPEG, jpegCodec.getEncodedImageFormat());
                assertEquals(EncodedImageFormat.WEBP, webpCodec.getEncodedImageFormat());
                try (var bitmap = pngCodec.readPixels()) {
                    assertEquals(0xFFCC3344, bitmap.getColor(4, 4));
                }
            }
        }
    }

    public void maxDecodeMemory() throws Exception {
        try (var surface = Surface.makeRaster(ImageInfo.makeN32Premul(64, 64));
             var paint = new Paint().setColor(0xFFFF0000))
        {
            surface.getCanvas().clear(0xFFFFFFFF).drawCircle(32, 32, 20, paint);
            try (var image = surface.makeImageSnapshot();
                 var jpeg = EncoderJPEG.encode(image);
                 var codec = Codec.makeFromData(jpeg))
            {
                // 0 means no limit
                try (var bitmap = new Bitmap()) {
                    bitmap.allocPixels(codec.getImageInfo());
                    codec.readPixels(bitmap, 0, -1, 0);
                    assertEquals(0xFFFFFFFF, bitmap.getColor(0, 0));
                }

                // Generous budget
                try (var bitmap = new Bitmap()) {
                    bitmap.allocPixels(codec.getImageInfo());
                    codec.readPixels(bitmap, 0, -1, 64L * 1024 * 1024);
                    assertEquals(0xFFFFFFFF, bitmap.getColor(0, 0));
                }

                // libjpeg needs more than 1 byte
                try (var bitmap = new Bitmap()) {
                    bitmap.allocPixels(codec.getImageInfo());
                    assertThrows(RuntimeException.class, () -> codec.readPixels(bitmap, 0, -1, 1));
                }
            }
        }
    }
}
