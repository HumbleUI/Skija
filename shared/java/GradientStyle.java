package io.github.humbleui.skija;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.With;
import org.jetbrains.annotations.*;

@AllArgsConstructor @Data @With
public class GradientStyle {
    public static GradientStyle DEFAULT = new GradientStyle(FilterTileMode.CLAMP, false, null);

    @ApiStatus.Internal @NotNull  public final FilterTileMode _tileMode;
    /** By default (false) gradients will interpolate their colors in unpremul space and then premultiply each of the results. By setting this to true, the gradients will premultiply their colors first, and then interpolate between them. */
    @ApiStatus.Internal           public final boolean _premul;
    @ApiStatus.Internal @Nullable public final Matrix33 _localMatrix;
    /** Color space to interpolate colors in. {@link GradientColorSpace#DESTINATION} by default. */
    @ApiStatus.Internal @NotNull  public final GradientColorSpace _colorSpace;
    /** How to interpolate hue. Only relevant for LCH, OKLCH, HSL and HWB color spaces. {@link GradientHueMethod#SHORTER} by default. */
    @ApiStatus.Internal @NotNull  public final GradientHueMethod _hueMethod;

    public GradientStyle(@NotNull FilterTileMode tileMode, boolean premul, @Nullable Matrix33 localMatrix) {
        this(tileMode, premul, localMatrix, GradientColorSpace.DESTINATION, GradientHueMethod.SHORTER);
    }

    @ApiStatus.Internal
    public float[] _getMatrixArray() {
        return _localMatrix == null ? null : _localMatrix.getMat();
    }
}
