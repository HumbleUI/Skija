package io.github.humbleui.skija.svg;

import org.jetbrains.annotations.*;
import io.github.humbleui.skija.*;
import io.github.humbleui.skija.impl.*;
import io.github.humbleui.types.*;

public class SVGDOM extends RefCnt {
    static { Library.staticLoad(); }

    /**
     * Same as {@code new SVGDOMBuilder().buildFromData(data)}: renders text with {@link FontMgr#getDefault()}, no images.
     *
     * @throws IllegalArgumentException  if data is not a valid SVG document
     */
    @NotNull @Contract("!null -> new; null -> fail")
    public static SVGDOM makeFromData(@NotNull Data data) {
        return new SVGDOMBuilder().buildFromData(data);
    }

    /**
     * @deprecated  Use {@link #makeFromData(Data)} or {@link SVGDOMBuilder}
     */
    @Deprecated
    public SVGDOM(@NotNull Data data) {
        this(SVGDOMBuilder._nBuildFromData(Native.getPtr(data), Native.getPtr(FontMgr.getDefault()), 0, 0));
        Stats.onNativeCall();
        ReferenceUtil.reachabilityFence(data);
    }

    @Nullable
    public SVGSVG getRoot() {
        try {
            Stats.onNativeCall();
            long ptr = _nGetRoot(_ptr);
            return ptr == 0 ? null : new SVGSVG(ptr);
        } finally {
            ReferenceUtil.reachabilityFence(this);
        }
    }

    /**
     * Deprecated. Use getRoot().getIntrinsicSize() instead
     */
    @NotNull @Deprecated
    public Point getContainerSize() {
        try {
            return _nGetContainerSize(_ptr);
        } finally {
            ReferenceUtil.reachabilityFence(this);
        }
    }

    @NotNull @Contract("-> this")
    public SVGDOM setContainerSize(float width, float height) {
        Stats.onNativeCall();
        _nSetContainerSize(_ptr, width, height);
        return this;
    }

    @NotNull @Contract("-> this")
    public SVGDOM setContainerSize(Point size) {
        Stats.onNativeCall();
        _nSetContainerSize(_ptr, size._x, size._y);
        return this;
    }

    // sk_sp<SkSVGNode>* findNodeById(const char* id);

    @NotNull @Contract("-> this")
    public SVGDOM render(@NotNull Canvas canvas) {
        try {
            Stats.onNativeCall();
            _nRender(_ptr, Native.getPtr(canvas));
            return this;
        } finally {
            ReferenceUtil.reachabilityFence(canvas);
        }
    }

    @ApiStatus.Internal
    public SVGDOM(long ptr) {
        super(ptr);
    }

    @ApiStatus.Internal public static native long  _nGetRoot(long ptr);
    @ApiStatus.Internal public static native Point _nGetContainerSize(long ptr);
    @ApiStatus.Internal public static native void  _nSetContainerSize(long ptr, float width, float height);
    @ApiStatus.Internal public static native void  _nRender(long ptr, long canvasPtr);
}