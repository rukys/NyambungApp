#include <jni.h>
#include <opus.h>

JNIEXPORT jstring JNICALL Java_com_disinidev_nyambung_core_codec_OpusLibrary_nativeVersionName(JNIEnv *env,
                                                                                               jobject receiver) {
    (void)receiver;
    return (*env)->NewStringUTF(env, opus_get_version_string());
}
