package com.forddrive.browser

/**
 * Fail-closed playback policy shared by the phone and automotive editions.
 *
 * A phone app connected through Android Auto cannot read the vehicle gear or
 * speed from SYNC 4A. Therefore UNKNOWN must never be treated as PARKED.
 * Only a platform-provided, trusted parked signal may authorize video.
 */
enum class VehicleMotionState { PARKED_VERIFIED, MOVING, UNKNOWN }
enum class VideoPlatformSupport { SUPPORTED, UNSUPPORTED, UNKNOWN }
enum class PlaybackDecision { VIDEO_ALLOWED, AUDIO_ONLY, BLOCKED }

object VideoReadinessPolicy {
    fun decide(
        platformSupport: VideoPlatformSupport,
        motion: VehicleMotionState,
        audioOnlyAvailable: Boolean
    ): PlaybackDecision {
        if (motion == VehicleMotionState.MOVING) {
            return if (audioOnlyAvailable) PlaybackDecision.AUDIO_ONLY else PlaybackDecision.BLOCKED
        }
        if (motion != VehicleMotionState.PARKED_VERIFIED) return PlaybackDecision.BLOCKED
        return if (platformSupport == VideoPlatformSupport.SUPPORTED) {
            PlaybackDecision.VIDEO_ALLOWED
        } else {
            PlaybackDecision.BLOCKED
        }
    }
}
