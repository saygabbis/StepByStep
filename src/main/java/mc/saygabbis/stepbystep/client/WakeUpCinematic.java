package mc.saygabbis.stepbystep.client;

import mc.saygabbis.stepbystep.config.WakeUpConfig;

import net.minecraft.util.Mth;

public final class WakeUpCinematic {
	public enum Mode {
		FIRST_WAKE,
		RETURN
	}

	private static boolean pendingStart;
	private static boolean active;
	private static Mode mode = Mode.FIRST_WAKE;
	private static Mode lastCompletedMode = Mode.FIRST_WAKE;
	private static WakeUpCinematicProfile profile = WakeUpConfig.profileFor(Mode.FIRST_WAKE);
	private static int tick;
	private static float lookRecovery;
	private static float lastPlayerYaw;
	private static float lastPlayerPitch;

	private WakeUpCinematic() {
	}

	public static void queueStart() {
		pendingStart = true;
	}

	public static boolean consumePendingStart() {
		if (!pendingStart)
			return false;
		pendingStart = false;
		return true;
	}

	public static void begin(Mode selectedMode, float yaw, float pitch) {
		mode = selectedMode;
		profile = WakeUpConfig.profileFor(selectedMode);
		tick = 0;
		lookRecovery = 0.0F;
		lastPlayerYaw = yaw;
		lastPlayerPitch = pitch;
		active = true;
	}

	public static void updateLookRecovery(float yaw, float pitch) {
		if (!active)
			return;
		float yawDelta = Math.abs(Mth.wrapDegrees(yaw - lastPlayerYaw));
		float pitchDelta = Math.abs(pitch - lastPlayerPitch);
		float motion = yawDelta + pitchDelta;
		if (motion > 0.08F) {
			lookRecovery = Mth.clamp(lookRecovery + motion * profile.lookRecoveryGain(), 0.0F, 1.0F);
		}
		lastPlayerYaw = yaw;
		lastPlayerPitch = pitch;
	}

	public static void tick() {
		if (!active)
			return;
		tick++;
		if (tick >= profile.durationTicks()) {
			lastCompletedMode = mode;
			active = false;
		}
	}

	public static Mode getLastCompletedMode() {
		return lastCompletedMode;
	}

	public static boolean justFinished() {
		return !active && tick >= profile.durationTicks();
	}

	public static boolean isActive() {
		return active;
	}

	public static float getProgress(float partialTick) {
		if (!active)
			return 1.0F;
		return Mth.clamp((tick + partialTick) / profile.durationTicks(), 0.0F, 1.0F);
	}

	public static float getEyeOpen(float partialTick) {
		float progress = getProgress(partialTick);
		float openT = Mth.clamp(progress / profile.eyeOpenRatio(), 0.0F, 1.0F);
		return easeInOutSine(openT);
	}

	public static float getRiseAmount(float partialTick) {
		if (!active)
			return 0.0F;
		float eyeOpen = getEyeOpen(partialTick);
		float rise = easeOutCubic(Mth.clamp(eyeOpen * 1.05F, 0.0F, 1.0F));
		float lookBlend = 1.0F - easeOutCubic(lookRecovery) * 0.2F;
		return (1.0F - rise) * lookBlend;
	}

	public static float getMasterEnvelope(float partialTick) {
		float progress = getProgress(partialTick);
		float open = getEyeOpen(partialTick);
		float asleep = 1.0F - open;
		float body = smoothFade(asleep);
		float outro = progress > 0.7F ? easeOutCubic((progress - 0.7F) / 0.3F) : 0.0F;
		float tail = 1.0F - outro * 0.9F;
		return body * tail * profile.effectIntensity();
	}

	public static float getCameraEffectBlend(float partialTick) {
		if (!active)
			return 0.0F;
		float progress = getProgress(partialTick);
		float timeline = (float) Math.pow(1.0F - progress, 0.38F);
		float lookBlend = 1.0F - easeOutCubic(lookRecovery) * 0.3F;
		return timeline * lookBlend;
	}

	public static float getPitchOffset(float partialTick) {
		float riseAmount = getRiseAmount(partialTick);
		float blend = getCameraEffectBlend(partialTick);
		if (riseAmount <= 0.001F && blend <= 0.001F)
			return 0.0F;
		float pitchRise = profile.startPitchOffset() * riseAmount;
		float shake = getShakePitch(getProgress(partialTick)) * blend;
		return pitchRise + shake;
	}

	public static float getYawOffset(float partialTick) {
		float blend = getCameraEffectBlend(partialTick);
		if (blend <= 0.001F)
			return 0.0F;
		return getShakeYaw(getProgress(partialTick)) * blend;
	}

	public static float getRoll(float partialTick) {
		float blend = getCameraEffectBlend(partialTick);
		if (blend <= 0.001F)
			return 0.0F;
		float progress = getProgress(partialTick);
		float decay = (float) Math.pow(1.0F - progress, 0.45F);
		float primary = (float) Math.sin(progress * Math.PI * 6.5D + 0.8D);
		float secondary = (float) Math.sin(progress * Math.PI * 11.0D + 2.1D) * 0.45F;
		return (primary + secondary) * decay * profile.rollAmplitude() * blend;
	}

	public static float getHeightOffset(float partialTick) {
		float riseAmount = getRiseAmount(partialTick);
		if (riseAmount <= 0.001F)
			return 0.0F;
		return -profile.startHeightOffset() * riseAmount;
	}

	public static float getCornerVignetteStrength(float partialTick) {
		return getMasterEnvelope(partialTick);
	}

	public static float getDarkenStrength(float partialTick) {
		return getMasterEnvelope(partialTick) * profile.darkenMultiplier();
	}

	public static float getFogStrength(float partialTick) {
		return getMasterEnvelope(partialTick) * profile.fogMultiplier();
	}

	public static float getFovMultiplier(float partialTick) {
		return 1.0F + getMasterEnvelope(partialTick) * profile.fovMultiplier();
	}

	private static float getShakePitch(float progress) {
		float decay = (float) Math.pow(1.0F - progress, 0.5F);
		float wave = (float) (Math.sin(progress * Math.PI * 9.0D) * 0.75D + Math.sin(progress * Math.PI * 15.0D + 0.6D) * 0.4D);
		return wave * decay * profile.shakeAmplitude() * 0.55F;
	}

	private static float getShakeYaw(float progress) {
		float decay = (float) Math.pow(1.0F - progress, 0.5F);
		float wave = (float) (Math.sin(progress * Math.PI * 8.0D + 1.1D) * 0.8D + Math.sin(progress * Math.PI * 13.5D + 2.4D) * 0.35D);
		return wave * decay * profile.shakeAmplitude() * 0.32F;
	}

	private static float smoothFade(float value) {
		float t = Mth.clamp(value, 0.0F, 1.0F);
		return t * t * (3.0F - 2.0F * t);
	}

	private static float easeInOutSine(float t) {
		return -(float) Math.cos(t * Math.PI) * 0.5F + 0.5F;
	}

	private static float easeOutCubic(float t) {
		float inv = 1.0F - t;
		return 1.0F - inv * inv * inv;
	}
}
