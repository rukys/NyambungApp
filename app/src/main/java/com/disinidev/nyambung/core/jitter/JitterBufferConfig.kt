package com.disinidev.nyambung.core.jitter

data class JitterBufferConfig(
    val frameDurationMillis: Int = DEFAULT_FRAME_DURATION_MILLIS,
    val initialTargetDelayMillis: Int = DEFAULT_INITIAL_TARGET_DELAY_MILLIS,
    val minimumTargetDelayMillis: Int = DEFAULT_MINIMUM_TARGET_DELAY_MILLIS,
    val maximumTargetDelayMillis: Int = DEFAULT_MAXIMUM_TARGET_DELAY_MILLIS,
    val capacityFrameCount: Int = DEFAULT_CAPACITY_FRAME_COUNT,
    val idleAfterEmptyFrameCount: Int = DEFAULT_IDLE_AFTER_EMPTY_FRAME_COUNT,
    val stableWindowFrameCount: Int = DEFAULT_STABLE_WINDOW_FRAME_COUNT,
) {
    init {
        require(capacityFrameCount > 0 && capacityFrameCount and (capacityFrameCount - 1) == 0) {
            "Capacity must be a power of two so slots stay aligned when sequence numbers wrap."
        }
        require(minimumTargetDelayMillis in frameDurationMillis..maximumTargetDelayMillis) {
            "Minimum target delay must be between one frame and the maximum target delay."
        }
        require(initialTargetDelayMillis in minimumTargetDelayMillis..maximumTargetDelayMillis) {
            "Initial target delay must be within the minimum and maximum target delay."
        }
        require(maximumTargetDelayFrameCount < capacityFrameCount) {
            "Capacity must hold more frames than the maximum target delay."
        }
    }

    val initialTargetDelayFrameCount: Int
        get() = initialTargetDelayMillis / frameDurationMillis

    val minimumTargetDelayFrameCount: Int
        get() = minimumTargetDelayMillis / frameDurationMillis

    val maximumTargetDelayFrameCount: Int
        get() = maximumTargetDelayMillis / frameDurationMillis

    companion object {
        const val DEFAULT_FRAME_DURATION_MILLIS = 20
        const val DEFAULT_INITIAL_TARGET_DELAY_MILLIS = 60
        const val DEFAULT_MINIMUM_TARGET_DELAY_MILLIS = 40
        const val DEFAULT_MAXIMUM_TARGET_DELAY_MILLIS = 120
        const val DEFAULT_CAPACITY_FRAME_COUNT = 16
        const val DEFAULT_IDLE_AFTER_EMPTY_FRAME_COUNT = 5
        const val DEFAULT_STABLE_WINDOW_FRAME_COUNT = 250
    }
}
