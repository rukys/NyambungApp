#include <jni.h>
#include <opus.h>
#include <stddef.h>
#include <stdint.h>

static OpusDecoder *decoder_from_handle(jlong decoder_handle) {
    return (OpusDecoder *)(intptr_t)decoder_handle;
}

JNIEXPORT jlong JNICALL Java_com_disinidev_nyambung_core_codec_OpusNative_decoderCreate(JNIEnv *env, jclass type,
                                                                                        jint sample_rate_hz,
                                                                                        jint channel_count,
                                                                                        jintArray error_code_holder) {
    (void)type;
    int error_code = OPUS_OK;
    OpusDecoder *decoder = opus_decoder_create(sample_rate_hz, channel_count, &error_code);
    jint reported_error_code = error_code;
    (*env)->SetIntArrayRegion(env, error_code_holder, 0, 1, &reported_error_code);
    if (error_code != OPUS_OK) {
        if (decoder != NULL) {
            opus_decoder_destroy(decoder);
        }
        return 0;
    }
    return (jlong)(intptr_t)decoder;
}

JNIEXPORT jint JNICALL Java_com_disinidev_nyambung_core_codec_OpusNative_decoderDecode(
    JNIEnv *env, jclass type, jlong decoder_handle, jbyteArray packet, jint packet_size_bytes, jshortArray pcm_output,
    jint frame_sample_capacity) {
    (void)type;
    jbyte *packet_bytes = (*env)->GetPrimitiveArrayCritical(env, packet, NULL);
    if (packet_bytes == NULL) {
        return OPUS_ALLOC_FAIL;
    }
    jshort *pcm_samples = (*env)->GetPrimitiveArrayCritical(env, pcm_output, NULL);
    if (pcm_samples == NULL) {
        (*env)->ReleasePrimitiveArrayCritical(env, packet, packet_bytes, JNI_ABORT);
        return OPUS_ALLOC_FAIL;
    }
    int decoded_sample_count = opus_decode(decoder_from_handle(decoder_handle), (const unsigned char *)packet_bytes,
                                           packet_size_bytes, pcm_samples, frame_sample_capacity, 0);
    (*env)->ReleasePrimitiveArrayCritical(env, pcm_output, pcm_samples, 0);
    (*env)->ReleasePrimitiveArrayCritical(env, packet, packet_bytes, JNI_ABORT);
    return decoded_sample_count;
}

JNIEXPORT jint JNICALL Java_com_disinidev_nyambung_core_codec_OpusNative_decoderConceal(JNIEnv *env, jclass type,
                                                                                        jlong decoder_handle,
                                                                                        jshortArray pcm_output,
                                                                                        jint frame_sample_count) {
    (void)type;
    jshort *pcm_samples = (*env)->GetPrimitiveArrayCritical(env, pcm_output, NULL);
    if (pcm_samples == NULL) {
        return OPUS_ALLOC_FAIL;
    }
    int concealed_sample_count =
        opus_decode(decoder_from_handle(decoder_handle), NULL, 0, pcm_samples, frame_sample_count, 0);
    (*env)->ReleasePrimitiveArrayCritical(env, pcm_output, pcm_samples, 0);
    return concealed_sample_count;
}

JNIEXPORT void JNICALL Java_com_disinidev_nyambung_core_codec_OpusNative_decoderDestroy(JNIEnv *env, jclass type,
                                                                                        jlong decoder_handle) {
    (void)env;
    (void)type;
    opus_decoder_destroy(decoder_from_handle(decoder_handle));
}
