#include <jni.h>
#include "../interop.hh"
#include "modules/skshaper/include/SkShaper_factory.h"
#include "modules/skshaper/utils/FactoryHelpers.h"

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_shaper_ShaperFactory__1nMakeBestAvailable
  (JNIEnv* env, jclass jclass) {
    return reinterpret_cast<jlong>(SkShapers::BestAvailable().release());
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_shaper_ShaperFactory__1nMakeHarfbuzz
  (JNIEnv* env, jclass jclass) {
    return reinterpret_cast<jlong>(sk_make_sp<SkShapers::HarfbuzzFactory>().release());
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_shaper_ShaperFactory__1nMakeCoreText
  (JNIEnv* env, jclass jclass) {
#ifdef SK_SHAPER_CORETEXT_AVAILABLE
    return reinterpret_cast<jlong>(sk_make_sp<SkShapers::CoreTextFactory>().release());
#else
    return 0;
#endif
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_shaper_ShaperFactory__1nMakePrimitive
  (JNIEnv* env, jclass jclass) {
    return reinterpret_cast<jlong>(SkShapers::Primitive::Factory().release());
}
