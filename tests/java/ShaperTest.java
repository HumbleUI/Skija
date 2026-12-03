package io.github.humbleui.skija.test;

import static io.github.humbleui.skija.test.runner.TestRunner.*;

import java.util.*;
import io.github.humbleui.skija.*;
import io.github.humbleui.skija.shaper.*;
import io.github.humbleui.skija.test.runner.*;
import io.github.humbleui.types.*;

public class ShaperTest implements Executable {
    @Override
    public void execute() throws Exception {
        TestRunner.testMethod(this, "runInfoScriptAndLanguage");
    }

    public static class CollectingRunHandler implements RunHandler {
        public final List<RunInfo> infos = new ArrayList<>();
        @Override public void beginLine() {}
        @Override public void runInfo(RunInfo info) { infos.add(info); }
        @Override public void commitRunInfo() {}
        @Override public Point runOffset(RunInfo info) { return new Point(0, 0); }
        @Override public void commitRun(RunInfo info, short[] glyphs, Point[] positions, int[] clusters) {}
        @Override public void commitLine() {}
    }

    public void runInfoScriptAndLanguage() throws Exception {
        try (var typeface = FontMgr.getDefault().makeFromFile("fonts/JetBrainsMono-Regular.ttf", 0);
             var font = new Font(typeface, 12))
        {
            try (var shaper = Shaper.makeShapeThenWrap()) {
                var handler = new CollectingRunHandler();
                shaper.shape("Hello", font, ShapingOptions.DEFAULT, Float.POSITIVE_INFINITY, handler);
                assertEquals(1, handler.infos.size());
                RunInfo info = handler.infos.get(0);
                assertEquals(FourByteTag.fromString("Latn"), info.getScriptTag());
                assertEquals(Locale.getDefault().toLanguageTag(), info.getLanguage());
            }

            // Primitive shaper doesn't know script or language
            try (var shaper = Shaper.makePrimitive()) {
                var handler = new CollectingRunHandler();
                shaper.shape("Hello", font, ShapingOptions.DEFAULT, Float.POSITIVE_INFINITY, handler);
                assertEquals(1, handler.infos.size());
                assertEquals(0, handler.infos.get(0).getScriptTag());
                assertEquals("", handler.infos.get(0).getLanguage());
            }
        }
    }
}
