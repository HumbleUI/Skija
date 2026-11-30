#include <jni.h>
#include "SkPath.h"
#include "interop.hh"

namespace {
    struct PathSegmentIter {
        PathSegmentIter(const SkPath& path, bool forceClose): fPath(path), fIter(fPath, forceClose) {}
        PathSegmentIter(const PathSegmentIter&) = delete;
        PathSegmentIter& operator=(const PathSegmentIter&) = delete;

        SkPath::Verb next(SkPoint pts[4]) {
            SkPath::Verb verb = fIter.next(pts);
            if (verb == SkPath::kMove_Verb) {
                fMoveTo = pts[0];
                // SkPath::Iter::isClosedContour() scans to the end of the contour, so call it once per contour.
                // It is only accurate right after MOVE: at the end of a contour it reports the next one
                fClosedContour = fIter.isClosedContour();
            } else if (verb == SkPath::kClose_Verb) {
                pts[0] = fMoveTo; // after NaN, SkPath::Iter returns CLOSE without points
            }
            return verb;
        }

        SkPath       fPath; // copy keeps points alive if Path is closed during iteration; declared before fIter
        SkPath::Iter fIter;
        SkPoint      fMoveTo = {0, 0};
        bool         fClosedContour = false;
    };

    void deletePathSegmentIter(PathSegmentIter* instance) {
        delete instance;
    }
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_PathSegmentIterator__1nMake
  (JNIEnv* env, jclass jclass, jlong pathPtr, jboolean forceClose) {
    SkPath* path = reinterpret_cast<SkPath*>(static_cast<uintptr_t>(pathPtr));
    PathSegmentIter* instance = new PathSegmentIter(*path, forceClose);
    return reinterpret_cast<jlong>(instance);
}

extern "C" JNIEXPORT jlong JNICALL Java_io_github_humbleui_skija_PathSegmentIterator__1nGetFinalizer
  (JNIEnv* env, jclass jclass) {
    return static_cast<jlong>(reinterpret_cast<uintptr_t>(&deletePathSegmentIter));
}

extern "C" JNIEXPORT jobject JNICALL Java_io_github_humbleui_skija_PathSegmentIterator__1nNext
  (JNIEnv* env, jclass jclass, jlong ptr) {
    PathSegmentIter* instance = reinterpret_cast<PathSegmentIter*>(static_cast<uintptr_t>(ptr));
    SkPoint pts[4];
    SkPath::Verb verb = instance->next(pts);
    jobject segment;
    switch (verb) {
        case SkPath::Verb::kDone_Verb:
            segment = env->NewObject(skija::PathSegment::cls, skija::PathSegment::ctorDone);
            break;
        case SkPath::Verb::kMove_Verb:
        case SkPath::Verb::kClose_Verb:
            segment = env->NewObject(skija::PathSegment::cls, skija::PathSegment::ctorMoveClose, static_cast<jint>(verb), pts[0].fX, pts[0].fY, instance->fClosedContour);
            break;
        case SkPath::Verb::kLine_Verb:
            segment = env->NewObject(skija::PathSegment::cls, skija::PathSegment::ctorLine, pts[0].fX, pts[0].fY, pts[1].fX, pts[1].fY, instance->fIter.isCloseLine(), instance->fClosedContour);
            break;
        case SkPath::Verb::kQuad_Verb:
            segment = env->NewObject(skija::PathSegment::cls, skija::PathSegment::ctorQuad, pts[0].fX, pts[0].fY, pts[1].fX, pts[1].fY, pts[2].fX, pts[2].fY, instance->fClosedContour);
            break;
        case SkPath::Verb::kConic_Verb:
            segment = env->NewObject(skija::PathSegment::cls, skija::PathSegment::ctorConic, pts[0].fX, pts[0].fY, pts[1].fX, pts[1].fY, pts[2].fX, pts[2].fY, instance->fIter.conicWeight(), instance->fClosedContour);
            break;
        case SkPath::Verb::kCubic_Verb:
            segment = env->NewObject(skija::PathSegment::cls, skija::PathSegment::ctorCubic, pts[0].fX, pts[0].fY, pts[1].fX, pts[1].fY, pts[2].fX, pts[2].fY, pts[3].fX, pts[3].fY, instance->fClosedContour);
            break;
    }
    return segment;
}
