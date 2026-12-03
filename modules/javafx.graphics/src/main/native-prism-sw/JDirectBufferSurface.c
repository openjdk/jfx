/*
 * Copyright (c) 2026, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

#include <JAbstractSurface.h>

#include <PiscesUtil.h>
#include <PiscesSysutils.h>
#include <JNIUtil.h>
#include <com_sun_pisces_DirectBufferSurface.h>

#define SURFACE_NATIVE_PTR 0
#define SURFACE_DATA_BUFFER 1
#define SURFACE_LAST SURFACE_DATA_BUFFER

static jfieldID fieldIds[SURFACE_LAST + 1];
static jboolean fieldIdsInitialized = JNI_FALSE;

static jboolean initializeSurfaceFieldIds(JNIEnv *env, jobject objectHandle);

static void surface_acquire(AbstractSurface* surface, JNIEnv* env, jobject surfaceHandle);
static void surface_release(AbstractSurface* surface, JNIEnv* env,  jobject surfaceHandle);
static void surface_cleanup(AbstractSurface* surface);

typedef struct _DirectBufferSurface {
    AbstractSurface super;
    void* address;
} DirectBufferSurface;

/*
 * Class:     com_sun_pisces_DirectBufferSurface
 * Method:    initialize
 * Signature: (III)V
 */
JNIEXPORT void JNICALL
Java_com_sun_pisces_DirectBufferSurface_initialize
  (JNIEnv *env, jobject objectHandle, jint dataType, jint width, jint height)
{
    if (surface_initialize(env, objectHandle)
            && initializeSurfaceFieldIds(env, objectHandle)) {
        DirectBufferSurface* jSurface = my_malloc(DirectBufferSurface, 1);
        if (jSurface != NULL) {
            AbstractSurface* surface = &jSurface->super;
            surface->super.width = width;
            surface->super.height = height;
            surface->super.scanlineStride = width;
            surface->super.pixelStride = 1;
            surface->super.imageType = dataType;

            surface->acquire = surface_acquire;
            surface->release = surface_release;
            surface->cleanup = surface_cleanup;

            jobject dataBuffer = (*env)->GetObjectField(env, objectHandle,
                                                        fieldIds[SURFACE_DATA_BUFFER]);
            void* address = dataBuffer == NULL ? NULL
                    : (*env)->GetDirectBufferAddress(env, dataBuffer);

            if (address == NULL) {
                my_free(jSurface);
                JNI_ThrowNew(env, "java/lang/IllegalArgumentException",
                             "Surface is not backed by a direct buffer");
                return;
            }

            if ((*env)->GetDirectBufferCapacity(env, dataBuffer) < 0) {  // -1 if unaligned access is unsupported
                my_free(jSurface);
                JNI_ThrowNew(env, "java/lang/IllegalArgumentException",
                             "Surface is not backed by a direct buffer with supported alignment");
                return;
            }

            jSurface->address = address;

            (*env)->SetLongField(env, objectHandle, fieldIds[SURFACE_NATIVE_PTR],
                                 PointerToJLong(jSurface));
        } else {
            JNI_ThrowNew(env, "java/lang/OutOfMemoryError",
                         "Allocation of internal renderer buffer failed.");
        }
    } else {
        JNI_ThrowNew(env, "java/lang/IllegalStateException", "");
    }
}

static jboolean
initializeSurfaceFieldIds(JNIEnv* env, jobject objectHandle) {
    static const FieldDesc surfaceFieldDesc[] = {
                { "nativePtr", "J" },
                { "dataBuffer", "Ljava/nio/IntBuffer;" },
                { NULL, NULL }
            };

    jboolean retVal;
    jclass classHandle;

    if (fieldIdsInitialized) {
        return JNI_TRUE;
    }

    retVal = JNI_FALSE;

    classHandle = (*env)->GetObjectClass(env, objectHandle);

    if (initializeFieldIds(fieldIds, env, classHandle, surfaceFieldDesc)) {
        retVal = JNI_TRUE;
        fieldIdsInitialized = JNI_TRUE;
    }

    return retVal;
}

static void
surface_acquire(AbstractSurface* abstractSurface, JNIEnv* env, jobject surfaceHandle) {
    DirectBufferSurface* surface = (DirectBufferSurface*)abstractSurface;

    abstractSurface->super.data = surface->address;
}

static void
surface_release(AbstractSurface* abstractSurface, JNIEnv* env, jobject surfaceHandle) {
    abstractSurface->super.data = NULL;
}

static void
surface_cleanup(AbstractSurface* surface) {
    // do nothing
}
