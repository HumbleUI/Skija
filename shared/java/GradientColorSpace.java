package io.github.humbleui.skija;

import org.jetbrains.annotations.*;

/**
 * <p>Color space in which gradient colors are interpolated.</p>
 *
 * <p>Not to be confused with the {@link ColorSpace} the gradient colors are specified in.</p>
 *
 * @see <a href="https://www.w3.org/TR/css-color-4/#interpolation-space">https://www.w3.org/TR/css-color-4/#interpolation-space</a>
 */
public enum GradientColorSpace {
    /** Default Skia behavior: interpolate in the color space of the destination surface */
    DESTINATION,

    SRGB_LINEAR,
    LAB,
    OKLAB,

    /**
     * Same as {@link #OKLAB}, with a simplified version of the CSS gamut mapping algorithm
     * into Rec2020 space applied to it.
     *
     * <p>Experimental, should not be used in production.</p>
     *
     * @see <a href="https://www.w3.org/TR/css-color-4/#css-gamut-mapping">https://www.w3.org/TR/css-color-4/#css-gamut-mapping</a>
     */
    @ApiStatus.Experimental
    OKLAB_GAMUT_MAP,

    LCH,
    OKLCH,

    /**
     * Same as {@link #OKLCH}, with the same gamut mapping applied to it as {@link #OKLAB_GAMUT_MAP}.
     *
     * <p>Experimental, should not be used in production.</p>
     */
    @ApiStatus.Experimental
    OKLCH_GAMUT_MAP,

    SRGB,
    HSL,
    HWB,

    DISPLAY_P3,
    REC2020,
    PROPHOTO_RGB,
    A98_RGB;

    @ApiStatus.Internal public static final GradientColorSpace[] _values = values();
}
