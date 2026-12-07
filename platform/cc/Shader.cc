#include <iostream>
#include <jni.h>
#include <vector>
#include "SkColorFilter.h"
#include "SkImage.h"
#include "SkShader.h"
#include "SkGradient.h"
#include "SkPerlinNoiseShader.h"
#include "interop.hh"

static std::vector<SkColor4f> skColor4fVector(const jint* colors, jsize count) {
    std::vector<SkColor4f> result(count);
    for (jsize i = 0; i < count; ++i)
        result[i] = SkColor4f::FromColor(static_cast<SkColor>(colors[i]));
    return result;
}

static SkGradient skGradient(const SkColor4f* colors, size_t count, const float* pos, size_t posCount, jint tileModeInt, jboolean premul, jint colorSpaceInt, jint hueMethodInt, sk_sp<SkColorSpace> colorSpace = nullptr) {
    SkGradient::Colors gradientColors(SkSpan<const SkColor4f>(colors, count),
                                      SkSpan<const float>(pos, pos != nullptr && posCount == count ? posCount : 0),
                                      static_cast<SkTileMode>(tileModeInt),
                                      std::move(colorSpace));
    SkGradient::Interpolation interpolation;
    interpolation.fInPremul = premul ? SkGradient::Interpolation::InPremul::kYes : SkGradient::Interpolation::InPremul::kNo;
    interpolation.fColorSpace = static_cast<SkGradient::Interpolation::ColorSpace>(colorSpaceInt);
    interpolation.fHueMethod = static_cast<SkGradient::Interpolation::HueMethod>(hueMethodInt);
    return SkGradient(gradientColors, interpolation);
}

extern "C" JNIEXPORT jboolean JNICALL Java_io_github_humbleui_skija_Shader__1nIsOpaque
  (JNIEnv* env, jclass jclass, jlong ptr) {
    SkShader* instance = reinterpret_cast<SkShader*>(static_cast<uintptr_t>(ptr));
    return instance->isOpaque();
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nGetImage
  (JNIEnv* env, jclass jclass, jlong ptr) {
    SkShader* instance = reinterpret_cast<SkShader*>(static_cast<uintptr_t>(ptr));
    SkImage* image = instance->isAImage(nullptr, nullptr);
    if (image) {
        image->ref();
        return reinterpret_cast<jlong>(image);
    }
    return 0;
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeWithLocalMatrix
  (JNIEnv* env, jclass jclass, jlong ptr, jfloatArray matrixArray) {
    SkShader* instance = reinterpret_cast<SkShader*>(static_cast<uintptr_t>(ptr));
    std::unique_ptr<SkMatrix> localMatrix = skMatrix(env, matrixArray);
    SkShader* newPtr = instance->makeWithLocalMatrix(*localMatrix).release();
    return reinterpret_cast<jlong>(newPtr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeWithWorkingColorSpace
  (JNIEnv* env, jclass jclass, jlong ptr, jlong inputColorSpacePtr, jlong outputColorSpacePtr) {
    SkShader* instance = reinterpret_cast<SkShader*>(static_cast<uintptr_t>(ptr));
    sk_sp<SkColorSpace> inputCS = sk_ref_sp<SkColorSpace>(reinterpret_cast<SkColorSpace*>(static_cast<uintptr_t>(inputColorSpacePtr)));
    sk_sp<SkColorSpace> outputCS = sk_ref_sp<SkColorSpace>(reinterpret_cast<SkColorSpace*>(static_cast<uintptr_t>(outputColorSpacePtr)));
    SkShader* newPtr = instance->makeWithWorkingColorSpace(inputCS, outputCS).release();
    return reinterpret_cast<jlong>(newPtr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeWithColorFilter
  (JNIEnv* env, jclass jclass, jlong ptr, jlong filterPtr) {
    SkShader* instance = reinterpret_cast<SkShader*>(static_cast<uintptr_t>(ptr));
    SkColorFilter* filter = reinterpret_cast<SkColorFilter*>(static_cast<uintptr_t>(filterPtr));
    SkShader* newPtr = instance->makeWithColorFilter(sk_ref_sp(filter)).release();
    return reinterpret_cast<jlong>(newPtr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeLinearGradient
  (JNIEnv* env, jclass jclass, jfloat x0, jfloat y0, jfloat x1, jfloat y1, jintArray colorsArray, jfloatArray posArray, jint tileModeInt, jboolean premul, jint colorSpaceInt, jint hueMethodInt, jfloatArray matrixArray) {
    SkPoint pts[2] {SkPoint::Make(x0, y0), SkPoint::Make(x1, y1)};
    jint* colors = env->GetIntArrayElements(colorsArray, nullptr);
    jsize count = env->GetArrayLength(colorsArray);
    std::vector<SkColor4f> colors4f = skColor4fVector(colors, count);
    float* pos = posArray == nullptr ? nullptr : env->GetFloatArrayElements(posArray, nullptr);
    jsize posCount = posArray == nullptr ? 0 : env->GetArrayLength(posArray);
    std::unique_ptr<SkMatrix> localMatrix = skMatrix(env, matrixArray);
    SkShader* ptr = SkShaders::LinearGradient(pts, skGradient(colors4f.data(), count, pos, posCount, tileModeInt, premul, colorSpaceInt, hueMethodInt), localMatrix.get()).release();
    env->ReleaseIntArrayElements(colorsArray, colors, JNI_ABORT);
    if (posArray != nullptr)
        env->ReleaseFloatArrayElements(posArray, pos, JNI_ABORT);
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeLinearGradientCS
  (JNIEnv* env, jclass jclass, jfloat x0, jfloat y0, jfloat x1, jfloat y1, jfloatArray colorsArray, jlong colorSpacePtr, jfloatArray posArray, jint tileModeInt, jboolean premul, jint colorSpaceInt, jint hueMethodInt, jfloatArray matrixArray) {
    SkPoint pts[2] {SkPoint::Make(x0, y0), SkPoint::Make(x1, y1)};
    float* colors = env->GetFloatArrayElements(colorsArray, nullptr);
    jsize count = env->GetArrayLength(colorsArray) / 4;
    sk_sp<SkColorSpace> colorSpace = sk_ref_sp<SkColorSpace>(reinterpret_cast<SkColorSpace*>(static_cast<uintptr_t>(colorSpacePtr)));
    float* pos = posArray == nullptr ? nullptr : env->GetFloatArrayElements(posArray, nullptr);
    jsize posCount = posArray == nullptr ? 0 : env->GetArrayLength(posArray);
    std::unique_ptr<SkMatrix> localMatrix = skMatrix(env, matrixArray);
    SkShader* ptr = SkShaders::LinearGradient(pts, skGradient(reinterpret_cast<SkColor4f*>(colors), count, pos, posCount, tileModeInt, premul, colorSpaceInt, hueMethodInt, colorSpace), localMatrix.get()).release();
    env->ReleaseFloatArrayElements(colorsArray, colors, JNI_ABORT);
    if (posArray != nullptr)
        env->ReleaseFloatArrayElements(posArray, pos, JNI_ABORT);
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeRadialGradient
  (JNIEnv* env, jclass jclass, jfloat x, jfloat y, jfloat r, jintArray colorsArray, jfloatArray posArray, jint tileModeInt, jboolean premul, jint colorSpaceInt, jint hueMethodInt, jfloatArray matrixArray) {
    jint* colors = env->GetIntArrayElements(colorsArray, nullptr);
    jsize count = env->GetArrayLength(colorsArray);
    std::vector<SkColor4f> colors4f = skColor4fVector(colors, count);
    float* pos = posArray == nullptr ? nullptr : env->GetFloatArrayElements(posArray, nullptr);
    jsize posCount = posArray == nullptr ? 0 : env->GetArrayLength(posArray);
    std::unique_ptr<SkMatrix> localMatrix = skMatrix(env, matrixArray);
    SkShader* ptr = SkShaders::RadialGradient(SkPoint::Make(x, y), r, skGradient(colors4f.data(), count, pos, posCount, tileModeInt, premul, colorSpaceInt, hueMethodInt), localMatrix.get()).release();
    env->ReleaseIntArrayElements(colorsArray, colors, JNI_ABORT);
    if (posArray != nullptr)
        env->ReleaseFloatArrayElements(posArray, pos, JNI_ABORT);
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeRadialGradientCS
  (JNIEnv* env, jclass jclass, jfloat x, jfloat y, jfloat r, jfloatArray colorsArray, jlong colorSpacePtr, jfloatArray posArray, jint tileModeInt, jboolean premul, jint colorSpaceInt, jint hueMethodInt, jfloatArray matrixArray) {
    float* colors = env->GetFloatArrayElements(colorsArray, nullptr);
    jsize count = env->GetArrayLength(colorsArray) / 4;
    sk_sp<SkColorSpace> colorSpace = sk_ref_sp<SkColorSpace>(reinterpret_cast<SkColorSpace*>(static_cast<uintptr_t>(colorSpacePtr)));
    float* pos = posArray == nullptr ? nullptr : env->GetFloatArrayElements(posArray, nullptr);
    jsize posCount = posArray == nullptr ? 0 : env->GetArrayLength(posArray);
    std::unique_ptr<SkMatrix> localMatrix = skMatrix(env, matrixArray);
    SkShader* ptr = SkShaders::RadialGradient(SkPoint::Make(x, y), r, skGradient(reinterpret_cast<SkColor4f*>(colors), count, pos, posCount, tileModeInt, premul, colorSpaceInt, hueMethodInt, colorSpace), localMatrix.get()).release();
    env->ReleaseFloatArrayElements(colorsArray, colors, JNI_ABORT);
    if (posArray != nullptr)
        env->ReleaseFloatArrayElements(posArray, pos, JNI_ABORT);
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeTwoPointConicalGradient
  (JNIEnv* env, jclass jclass, jfloat x0, jfloat y0, jfloat r0, jfloat x1, jfloat y1, jfloat r1, jintArray colorsArray, jfloatArray posArray, jint tileModeInt, jboolean premul, jint colorSpaceInt, jint hueMethodInt, jfloatArray matrixArray) {
    jint* colors = env->GetIntArrayElements(colorsArray, nullptr);
    jsize count = env->GetArrayLength(colorsArray);
    std::vector<SkColor4f> colors4f = skColor4fVector(colors, count);
    float* pos = posArray == nullptr ? nullptr : env->GetFloatArrayElements(posArray, nullptr);
    jsize posCount = posArray == nullptr ? 0 : env->GetArrayLength(posArray);
    std::unique_ptr<SkMatrix> localMatrix = skMatrix(env, matrixArray);
    SkShader* ptr = SkShaders::TwoPointConicalGradient(SkPoint::Make(x0, y0), r0, SkPoint::Make(x1, y1), r1, skGradient(colors4f.data(), count, pos, posCount, tileModeInt, premul, colorSpaceInt, hueMethodInt), localMatrix.get()).release();
    env->ReleaseIntArrayElements(colorsArray, colors, JNI_ABORT);
    if (posArray != nullptr)
        env->ReleaseFloatArrayElements(posArray, pos, JNI_ABORT);
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeTwoPointConicalGradientCS
  (JNIEnv* env, jclass jclass, jfloat x0, jfloat y0, jfloat r0, jfloat x1, jfloat y1, jfloat r1, jfloatArray colorsArray, jlong colorSpacePtr, jfloatArray posArray, jint tileModeInt, jboolean premul, jint colorSpaceInt, jint hueMethodInt, jfloatArray matrixArray) {
    float* colors = env->GetFloatArrayElements(colorsArray, nullptr);
    jsize count = env->GetArrayLength(colorsArray) / 4;
    sk_sp<SkColorSpace> colorSpace = sk_ref_sp<SkColorSpace>(reinterpret_cast<SkColorSpace*>(static_cast<uintptr_t>(colorSpacePtr)));
    float* pos = posArray == nullptr ? nullptr : env->GetFloatArrayElements(posArray, nullptr);
    jsize posCount = posArray == nullptr ? 0 : env->GetArrayLength(posArray);
    std::unique_ptr<SkMatrix> localMatrix = skMatrix(env, matrixArray);
    SkShader* ptr = SkShaders::TwoPointConicalGradient(SkPoint::Make(x0, y0), r0, SkPoint::Make(x1, y1), r1, skGradient(reinterpret_cast<SkColor4f*>(colors), count, pos, posCount, tileModeInt, premul, colorSpaceInt, hueMethodInt, colorSpace), localMatrix.get()).release();
    env->ReleaseFloatArrayElements(colorsArray, colors, JNI_ABORT);
    if (posArray != nullptr)
        env->ReleaseFloatArrayElements(posArray, pos, JNI_ABORT);
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeSweepGradient
  (JNIEnv* env, jclass jclass, jfloat x, jfloat y, jfloat start, jfloat end, jintArray colorsArray, jfloatArray posArray, jint tileModeInt, jboolean premul, jint colorSpaceInt, jint hueMethodInt, jfloatArray matrixArray) {
    jint* colors = env->GetIntArrayElements(colorsArray, nullptr);
    jsize count = env->GetArrayLength(colorsArray);
    std::vector<SkColor4f> colors4f = skColor4fVector(colors, count);
    float* pos = posArray == nullptr ? nullptr : env->GetFloatArrayElements(posArray, nullptr);
    jsize posCount = posArray == nullptr ? 0 : env->GetArrayLength(posArray);
    std::unique_ptr<SkMatrix> localMatrix = skMatrix(env, matrixArray);
    SkShader* ptr = SkShaders::SweepGradient(SkPoint::Make(x, y), start, end, skGradient(colors4f.data(), count, pos, posCount, tileModeInt, premul, colorSpaceInt, hueMethodInt), localMatrix.get()).release();
    env->ReleaseIntArrayElements(colorsArray, colors, JNI_ABORT);
    if (posArray != nullptr)
        env->ReleaseFloatArrayElements(posArray, pos, JNI_ABORT);
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeSweepGradientCS
  (JNIEnv* env, jclass jclass, jfloat x, jfloat y, jfloat start, jfloat end, jfloatArray colorsArray, jlong colorSpacePtr, jfloatArray posArray, jint tileModeInt, jboolean premul, jint colorSpaceInt, jint hueMethodInt, jfloatArray matrixArray) {
    float* colors = env->GetFloatArrayElements(colorsArray, nullptr);
    jsize count = env->GetArrayLength(colorsArray) / 4;
    sk_sp<SkColorSpace> colorSpace = sk_ref_sp<SkColorSpace>(reinterpret_cast<SkColorSpace*>(static_cast<uintptr_t>(colorSpacePtr)));
    float* pos = posArray == nullptr ? nullptr : env->GetFloatArrayElements(posArray, nullptr);
    jsize posCount = posArray == nullptr ? 0 : env->GetArrayLength(posArray);
    std::unique_ptr<SkMatrix> localMatrix = skMatrix(env, matrixArray);
    SkShader* ptr = SkShaders::SweepGradient(SkPoint::Make(x, y), start, end, skGradient(reinterpret_cast<SkColor4f*>(colors), count, pos, posCount, tileModeInt, premul, colorSpaceInt, hueMethodInt, colorSpace), localMatrix.get()).release();
    env->ReleaseFloatArrayElements(colorsArray, colors, JNI_ABORT);
    if (posArray != nullptr)
        env->ReleaseFloatArrayElements(posArray, pos, JNI_ABORT);
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeFractalNoise
  (JNIEnv* env, jclass jclass, jfloat baseFrequencyX, jfloat baseFrequencyY, jint numOctaves, jfloat seed, jint tileSizeX, jint tileSizeY) {
    SkISize tileSize = SkISize{tileSizeX, tileSizeY};
    SkShader* ptr = SkShaders::MakeFractalNoise(baseFrequencyX, baseFrequencyY, numOctaves, seed, &tileSize).release();
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeTurbulence
  (JNIEnv* env, jclass jclass, jfloat baseFrequencyX, jfloat baseFrequencyY, jint numOctaves, jfloat seed, jint tileSizeX, jint tileSizeY) {
    SkISize tileSize = SkISize{tileSizeX, tileSizeY};
    SkShader* ptr = SkShaders::MakeTurbulence(baseFrequencyX, baseFrequencyY, numOctaves, seed, &tileSize).release();
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeEmpty(JNIEnv* env, jclass jclass) {
    SkShader* ptr = SkShaders::Empty().release();
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeColor(JNIEnv* env, jclass jclass, jint color) {
    SkShader* ptr = SkShaders::Color(color).release();
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeColorCS(JNIEnv* env, jclass jclass, jfloat r, jfloat g, jfloat b, jfloat a, jlong colorSpacePtr) {
    SkColorSpace* colorSpace = reinterpret_cast<SkColorSpace*>(static_cast<uintptr_t>(colorSpacePtr));
    SkShader* ptr = SkShaders::Color(SkColor4f{r, g, b, a}, sk_ref_sp<SkColorSpace>(colorSpace)).release();
    return reinterpret_cast<jlong>(ptr);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_Shader__1nMakeBlend(JNIEnv* env, jclass jclass, jint blendModeInt, jlong dstPtr, jlong srcPtr) {
    SkShader* dst = reinterpret_cast<SkShader*>(static_cast<uintptr_t>(dstPtr));
    SkShader* src = reinterpret_cast<SkShader*>(static_cast<uintptr_t>(srcPtr));
    SkBlendMode blendMode = static_cast<SkBlendMode>(blendModeInt);
    SkShader* ptr = SkShaders::Blend(blendMode, sk_ref_sp<SkShader>(dst), sk_ref_sp<SkShader>(src)).release();
    return reinterpret_cast<jlong>(ptr);
}