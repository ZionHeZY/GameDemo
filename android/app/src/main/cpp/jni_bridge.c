#include <jni.h>
#include <android/bitmap.h>
#include <stdint.h>
#include <stdlib.h>
#include <string.h>
#include "BBKCoreBridge.h"

JNIEXPORT jboolean JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeBoot(
        JNIEnv *env,
        jobject thiz,
        jstring biosParentDir,
        jbyteArray gamData) {
    (void)thiz;
    if (biosParentDir == NULL) return JNI_FALSE;

    const char *dir = (*env)->GetStringUTFChars(env, biosParentDir, NULL);
    if (dir == NULL) return JNI_FALSE;

    bool ok = false;
    if (gamData != NULL) {
        jsize len = (*env)->GetArrayLength(env, gamData);
        jbyte *bytes = (*env)->GetByteArrayElements(env, gamData, NULL);
        if (bytes != NULL) {
            ok = bbk_boot(dir, (const uint8_t *)bytes, (size_t)len);
            (*env)->ReleaseByteArrayElements(env, gamData, bytes, JNI_ABORT);
        }
    } else {
        ok = bbk_boot(dir, NULL, 0);
    }

    (*env)->ReleaseStringUTFChars(env, biosParentDir, dir);
    return ok ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT void JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeStepFrame(
        JNIEnv *env,
        jobject thiz,
        jobject bitmap) {
    (void)thiz;
    if (bitmap == NULL) return;

    AndroidBitmapInfo info;
    if (AndroidBitmap_getInfo(env, bitmap, &info) != ANDROID_BITMAP_RESULT_SUCCESS) {
        return;
    }
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888 ||
        info.width < BBK_LCD_WIDTH ||
        info.height < BBK_LCD_HEIGHT) {
        return;
    }

    void *pixels = NULL;
    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) != ANDROID_BITMAP_RESULT_SUCCESS || pixels == NULL) {
        return;
    }

    if (info.stride == BBK_LCD_WIDTH * 4) {
        bbk_step_frame((uint32_t *)pixels);
    } else {
        uint32_t tmp[BBK_LCD_WIDTH * BBK_LCD_HEIGHT];
        bbk_step_frame(tmp);
        uint8_t *dst = (uint8_t *)pixels;
        for (int y = 0; y < BBK_LCD_HEIGHT; y++) {
            memcpy(dst + y * info.stride, tmp + y * BBK_LCD_WIDTH, BBK_LCD_WIDTH * 4);
        }
    }

    AndroidBitmap_unlockPixels(env, bitmap);
}

JNIEXPORT void JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeSendKey(JNIEnv *env, jobject thiz, jint keyCode) {
    (void)env; (void)thiz;
    bbk_send_key((uint8_t)(keyCode & 0xff));
}

JNIEXPORT void JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeSetHoldKey(JNIEnv *env, jobject thiz, jint keyCode, jboolean down) {
    (void)env; (void)thiz;
    bbk_set_hold_key((uint8_t)(keyCode & 0xff), down == JNI_TRUE);
}

JNIEXPORT void JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeClearKeys(JNIEnv *env, jobject thiz) {
    (void)env; (void)thiz;
    bbk_clear_keys();
}

JNIEXPORT void JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeSetTheme(JNIEnv *env, jobject thiz, jint themeIndex) {
    (void)env; (void)thiz;
    bbk_set_theme((int)themeIndex);
}

JNIEXPORT void JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeSetSpeed(JNIEnv *env, jobject thiz, jfloat rate) {
    (void)env; (void)thiz;
    bbk_set_speed((float)rate);
}

JNIEXPORT jboolean JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeIsShutdown(JNIEnv *env, jobject thiz) {
    (void)env; (void)thiz;
    return bbk_is_shutdown() ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jbyteArray JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeSaveState(JNIEnv *env, jobject thiz) {
    (void)thiz;
    size_t size = bbk_state_size();
    if (size == 0) return NULL;
    uint8_t *buf = (uint8_t *)malloc(size);
    if (!buf) return NULL;

    jbyteArray out = NULL;
    if (bbk_save_state(buf, size)) {
        out = (*env)->NewByteArray(env, (jsize)size);
        if (out != NULL) {
            (*env)->SetByteArrayRegion(env, out, 0, (jsize)size, (const jbyte *)buf);
        }
    }
    free(buf);
    return out;
}

JNIEXPORT jboolean JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeLoadState(JNIEnv *env, jobject thiz, jbyteArray stateData) {
    (void)thiz;
    if (stateData == NULL) return JNI_FALSE;
    jsize len = (*env)->GetArrayLength(env, stateData);
    jbyte *bytes = (*env)->GetByteArrayElements(env, stateData, NULL);
    if (!bytes) return JNI_FALSE;

    bool ok = bbk_load_state((const uint8_t *)bytes, (size_t)len);
    (*env)->ReleaseByteArrayElements(env, stateData, bytes, JNI_ABORT);
    return ok ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jbyteArray JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeGetSram(JNIEnv *env, jobject thiz) {
    (void)thiz;
    size_t size = 0;
    const uint8_t *ptr = bbk_get_sram(&size);
    if (!ptr || size == 0) return NULL;
    jbyteArray out = (*env)->NewByteArray(env, (jsize)size);
    if (out != NULL) {
        (*env)->SetByteArrayRegion(env, out, 0, (jsize)size, (const jbyte *)ptr);
    }
    return out;
}

JNIEXPORT void JNICALL
Java_com_gamedemo_bbk4980_core_BBKCore_nativeSetSram(JNIEnv *env, jobject thiz, jbyteArray data) {
    (void)thiz;
    if (data == NULL) return;
    jsize len = (*env)->GetArrayLength(env, data);
    jbyte *bytes = (*env)->GetByteArrayElements(env, data, NULL);
    if (!bytes) return;
    bbk_set_sram((const uint8_t *)bytes, (size_t)len);
    (*env)->ReleaseByteArrayElements(env, data, bytes, JNI_ABORT);
}
