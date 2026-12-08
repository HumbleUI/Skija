package io.github.humbleui.skija.test;

import static io.github.humbleui.skija.test.runner.TestRunner.assertEquals;

import io.github.humbleui.skija.*;
import io.github.humbleui.skija.test.runner.Executable;
import io.github.humbleui.types.Rect;

public class PictureTest implements Executable {
    @Override
    public void execute() throws Exception {
        ImageInfo info = new ImageInfo(16, 16, ColorType.BGRA_8888, ColorAlphaType.PREMUL);
        try (Surface surface = Surface.makeRaster(info)) {
            surface.getCanvas().clear(0xFF336699);
            try (Image raster = surface.makeImageSnapshot();
                 Data png = EncoderPNG.encode(raster);
                 Image encoded = Image.makeDeferredFromEncodedBytes(png.getBytes())) {
                assertEquals(0xFF336699, roundTrip(raster));
                assertEquals(0xFF336699, roundTrip(encoded));
            }
        }
    }

    // Images survive serializeToData/makeFromData, raster images included
    public static int roundTrip(Image image) {
        try (PictureRecorder recorder = new PictureRecorder()) {
            recorder.beginRecording(Rect.makeWH(32, 32)).drawImage(image, 8, 8);
            try (Picture picture = recorder.finishRecordingAsPicture();
                 Data data = picture.serializeToData();
                 Picture back = Picture.makeFromData(data);
                 Surface target = Surface.makeRasterN32Premul(32, 32)) {
                target.getCanvas().drawPicture(back);
                try (Bitmap bitmap = new Bitmap()) {
                    bitmap.allocPixels(target.getImageInfo());
                    target.readPixels(bitmap, 0, 0);
                    return bitmap.getColor(16, 16);
                }
            }
        }
    }
}
