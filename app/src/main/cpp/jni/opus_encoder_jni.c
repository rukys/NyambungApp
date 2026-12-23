#include <jni.h>
#include <opus.h>
#include <stdint.h>

static OpusEncoder *encoder_from_handle(jlong encoder_handle) {
    return (OpusEncoder *)(intptr_t)encoder_handle;
}

static int configure_encoder(OpusEncoder *encoder, jint bitrate_bits_per_second, jint complexity,
                             jboolean is_dtx_enabled) {
    int error_code = opus_encoder_ctl(encoder, OPUS_SET_BITRATE(bitrate_bits_per_second));
    if (error_code == OPUS_OK) {
        error_code = opus_encoder_ctl(encoder, OPUS_SET_COMPLEXITY(complexity));
    }
    if (error_code == OPUS_OK) {
        error_code = opus_encoder_ctl(encoder, OPUS_SET_DTX(is_dtx_enabled ? 1 : 0));
    }
    if (error_code == OPUS_OK) {
        error_code = opus_encoder_ctl(encoder, OPUS_SET_INBAND_FEC(0));
    }
    return error_code;
}

JNIEXPORT jlong JNICALL Java_com_disinidev_nyambung_core_codec_OpusNative_encoderCreate(
    JNIEnv *env, jclass type, jint sample_rate_hz, jint channel_count, jint bitrate_bits_per_second, jint complexity,
    jboolean is_dtx_enabled, jintArray error_code_holder) {
    (void)type;
    int error_code = OPUS_OK;
    OpusEncoder *encoder = opus_encoder_create(sample_rate_hz, channel_count, OPUS_APPLICATION_VOIP, &error_code);
    if (error_code == OPUS_OK) {
        error_code = configure_encoder(encoder, bitrate_bits_per_second, complexity, is_dtx_enabled);
    }
    jint reported_error_code = error_code;
    (*env)->SetIntArrayRegion(env, error_code_holder, 0, 1, &reported_error_code);
    if (error_code != OPUS_OK) {
        if (encoder != NULL) {
            opus_encoder_destroy(encoder);
        }
        return 0;
    }
    return (jlong)(intptr_t)encoder;
}

JNIEXPORT jint JNICALL Java_com_disinidev_nyambung_core_codec_OpusNative_encoderEncode(
    JNIEnv *env, jclass type, jlong encoder_handle, jshortArray pcm_frame, jint frame_sample_count,
    jbyteArray packet_buffer, jint packet_buffer_size_bytes) {
    (void)type;
    jshort *pcm_samples = (*env)->GetPrimitiveArrayCritical(env, pcm_frame, NULL);
    if (pcm_samples == NULL) {
        return OPUS_ALLOC_FAIL;
    }
    jbyte *packet_bytes = (*env)->GetPrimitiveArrayCritical(env, packet_buffer, NULL);
    if (packet_bytes == NULL) {
        (*env)->ReleasePrimitiveArrayCritical(env, pcm_frame, pcm_samples, JNI_ABORT);
        return OPUS_ALLOC_FAIL;
    }
    opus_int32 encoded_size_bytes = opus_encode(encoder_from_handle(encoder_handle), pcm_samples, frame_sample_count,
                                                (unsigned char *)packet_bytes, packet_buffer_size_bytes);
    (*env)->ReleasePrimitiveArrayCritical(env, packet_buffer, packet_bytes, 0);
    (*env)->ReleasePrimitiveArrayCritical(env, pcm_frame, pcm_samples, JNI_ABORT);
    return encoded_size_bytes;
}

JNIEXPORT void JNICALL Java_com_disinidev_nyambung_core_codec_OpusNative_encoderDestroy(JNIEnv *env, jclass type,
                                                                                        jlong encoder_handle) {
    (void)env;
    (void)type;
    opus_encoder_destroy(encoder_from_handle(encoder_handle));
}
