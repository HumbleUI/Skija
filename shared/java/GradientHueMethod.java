package io.github.humbleui.skija;

import org.jetbrains.annotations.*;

/**
 * <p>How hue is interpolated in a gradient. Only relevant when {@link GradientColorSpace}
 * is {@link GradientColorSpace#LCH}, {@link GradientColorSpace#OKLCH},
 * {@link GradientColorSpace#HSL} or {@link GradientColorSpace#HWB}.</p>
 *
 * @see <a href="https://www.w3.org/TR/css-color-4/#hue-interpolation">https://www.w3.org/TR/css-color-4/#hue-interpolation</a>
 */
public enum GradientHueMethod {
    SHORTER,
    LONGER,
    INCREASING,
    DECREASING;

    @ApiStatus.Internal public static final GradientHueMethod[] _values = values();
}
