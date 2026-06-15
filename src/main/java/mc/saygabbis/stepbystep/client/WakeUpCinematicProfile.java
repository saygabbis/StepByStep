package mc.saygabbis.stepbystep.client;

public record WakeUpCinematicProfile(
		int durationTicks,
		float startHeightOffset,
		float startPitchOffset,
		float shakeAmplitude,
		float rollAmplitude,
		float effectIntensity,
		float darkenMultiplier,
		float fogMultiplier,
		float fovMultiplier,
		float eyeOpenRatio,
		float lookRecoveryGain
) {
}
