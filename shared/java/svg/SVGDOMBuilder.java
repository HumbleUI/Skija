package io.github.humbleui.skija.svg;

import org.jetbrains.annotations.*;
import io.github.humbleui.skija.*;
import io.github.humbleui.skija.impl.*;
import io.github.humbleui.skija.resources.*;
import io.github.humbleui.skija.shaper.*;

/**
 * Mirrors SkSVGDOM::Builder.
 */
public class SVGDOMBuilder {
    static { Library.staticLoad(); }

    @ApiStatus.Internal @Nullable public FontMgr _fontMgr = null;
    @ApiStatus.Internal @Nullable public ResourceProvider _resourceProvider = null;
    @ApiStatus.Internal @Nullable public ShaperFactory _textShapingFactory = null;

    /**
     * <p>Specify a font manager for loading fonts to render &lt;text&gt; nodes.</p>
     *
     * <p>If null or not set, {@link FontMgr#getDefault()} is used. To not render text at all,
     * pass an empty {@link io.github.humbleui.skija.paragraph.TypefaceFontProvider}.</p>
     */
    @NotNull @Contract("_ -> this")
    public SVGDOMBuilder setFontManager(@Nullable FontMgr fontMgr) {
        _fontMgr = fontMgr;
        return this;
    }

    /**
     * <p>Specify a resource provider for loading images referenced by &lt;image&gt; nodes.</p>
     *
     * <p>Inline data: URIs need a provider too, e.g. {@link DataURIResourceProviderProxy}.
     * If not set, images are not rendered.</p>
     */
    @NotNull @Contract("_ -> this")
    public SVGDOMBuilder setResourceProvider(@Nullable ResourceProvider resourceProvider) {
        _resourceProvider = resourceProvider;
        return this;
    }

    /**
     * <p>Specify how &lt;text&gt; nodes are shaped.</p>
     *
     * <p>If null or not set, {@link ShaperFactory#makeBestAvailable()} is used (HarfBuzz).</p>
     */
    @NotNull @Contract("_ -> this")
    public SVGDOMBuilder setTextShapingFactory(@Nullable ShaperFactory textShapingFactory) {
        _textShapingFactory = textShapingFactory;
        return this;
    }

    /**
     * @throws IllegalArgumentException  if data is not a valid SVG document
     */
    @NotNull @Contract("!null -> new; null -> fail")
    public SVGDOM buildFromData(@NotNull Data data) {
        assert data != null : "Can’t buildFromData with data == null";
        FontMgr fontMgr = _fontMgr != null ? _fontMgr : FontMgr.getDefault();
        try {
            Stats.onNativeCall();
            long ptr = _nBuildFromData(Native.getPtr(data), Native.getPtr(fontMgr), Native.getPtr(_resourceProvider), Native.getPtr(_textShapingFactory));
            if (ptr == 0)
                throw new IllegalArgumentException("Failed to create SVGDOM from data");
            return new SVGDOM(ptr);
        } finally {
            ReferenceUtil.reachabilityFence(data);
            ReferenceUtil.reachabilityFence(fontMgr);
            ReferenceUtil.reachabilityFence(_resourceProvider);
            ReferenceUtil.reachabilityFence(_textShapingFactory);
        }
    }

    @ApiStatus.Internal public static native long _nBuildFromData(long dataPtr, long fontMgrPtr, long resourceProviderPtr, long textShapingFactoryPtr);
}
