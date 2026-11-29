package io.github.humbleui.skija.shaper;

import org.jetbrains.annotations.*;
import io.github.humbleui.skija.impl.*;

/**
 * <p>Mirrors SkShapers::Factory: creates shapers and run iterators for modules
 * that shape text themselves, e.g. {@link io.github.humbleui.skija.svg.SVGDOMBuilder}.</p>
 */
public class ShaperFactory extends RefCnt {
    static { Library.staticLoad(); }

    /**
     * HarfBuzz + ICU if available, otherwise CoreText, otherwise primitive.
     * In Skija builds this is HarfBuzz.
     */
    @NotNull @Contract("-> new")
    public static ShaperFactory makeBestAvailable() {
        Stats.onNativeCall();
        return new ShaperFactory(_nMakeBestAvailable());
    }

    /**
     * Shapes with HarfBuzz, uses ICU for bidi and line breaking.
     */
    @NotNull @Contract("-> new")
    public static ShaperFactory makeHarfbuzz() {
        Stats.onNativeCall();
        return new ShaperFactory(_nMakeHarfbuzz());
    }

    /**
     * Shapes with CoreText. No bidi or script itemization.
     *
     * @throws UnsupportedOperationException  if not on macOS
     */
    @NotNull @Contract("-> new")
    public static ShaperFactory makeCoreText() {
        Stats.onNativeCall();
        long ptr = _nMakeCoreText();
        if (ptr == 0)
            throw new UnsupportedOperationException("CoreText not available");
        return new ShaperFactory(ptr);
    }

    /**
     * One glyph per character, no ligatures, kerning, bidi or complex scripts.
     */
    @NotNull @Contract("-> new")
    public static ShaperFactory makePrimitive() {
        Stats.onNativeCall();
        return new ShaperFactory(_nMakePrimitive());
    }

    @ApiStatus.Internal
    public ShaperFactory(long ptr) {
        super(ptr);
    }

    @ApiStatus.Internal public static native long _nMakeBestAvailable();
    @ApiStatus.Internal public static native long _nMakeHarfbuzz();
    @ApiStatus.Internal public static native long _nMakeCoreText();
    @ApiStatus.Internal public static native long _nMakePrimitive();
}
