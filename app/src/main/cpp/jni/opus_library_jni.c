#include <jni.h>
#include <opus.h>

JNIEXPORT jstring JNICALL Java_com_disinidev_nyambung_core_codec_OpusNative_versionName(JNIEnv *env, jclass type) {
    (void)type;
    return (*env)->NewStringUTF(env, opus_get_version_string());
}
