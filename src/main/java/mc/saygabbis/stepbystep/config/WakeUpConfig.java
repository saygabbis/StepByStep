package mc.saygabbis.stepbystep.config;

import mc.saygabbis.stepbystep.client.WakeUpCinematic;
import mc.saygabbis.stepbystep.client.WakeUpCinematicProfile;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class WakeUpConfig {
	private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

	public static final ModConfigSpec.BooleanValue ENABLED;
	public static final ModConfigSpec.BooleanValue PLAY_ON_RETURN;
	public static final ModConfigSpec.BooleanValue ONLY_OVERWORLD;

	public static final ModConfigSpec.IntValue FIRST_WAKE_DURATION;
	public static final ModConfigSpec.DoubleValue FIRST_WAKE_HEIGHT;
	public static final ModConfigSpec.DoubleValue FIRST_WAKE_PITCH;
	public static final ModConfigSpec.DoubleValue FIRST_WAKE_SHAKE;
	public static final ModConfigSpec.DoubleValue FIRST_WAKE_ROLL;
	public static final ModConfigSpec.DoubleValue FIRST_WAKE_INTENSITY;
	public static final ModConfigSpec.DoubleValue FIRST_WAKE_DARKEN;
	public static final ModConfigSpec.DoubleValue FIRST_WAKE_FOG;
	public static final ModConfigSpec.DoubleValue FIRST_WAKE_FOV;
	public static final ModConfigSpec.DoubleValue FIRST_WAKE_EYE_OPEN_RATIO;
	public static final ModConfigSpec.DoubleValue FIRST_WAKE_LOOK_GAIN;

	public static final ModConfigSpec.IntValue RETURN_DURATION;
	public static final ModConfigSpec.DoubleValue RETURN_HEIGHT;
	public static final ModConfigSpec.DoubleValue RETURN_PITCH;
	public static final ModConfigSpec.DoubleValue RETURN_SHAKE;
	public static final ModConfigSpec.DoubleValue RETURN_ROLL;
	public static final ModConfigSpec.DoubleValue RETURN_INTENSITY;
	public static final ModConfigSpec.DoubleValue RETURN_DARKEN;
	public static final ModConfigSpec.DoubleValue RETURN_FOG;
	public static final ModConfigSpec.DoubleValue RETURN_FOV;
	public static final ModConfigSpec.DoubleValue RETURN_EYE_OPEN_RATIO;
	public static final ModConfigSpec.DoubleValue RETURN_LOOK_GAIN;

	public static final ModConfigSpec.IntValue OVERLAY_FEATHER_BANDS;
	public static final ModConfigSpec.IntValue OVERLAY_H_SEGMENTS;
	public static final ModConfigSpec.IntValue OVERLAY_VIGNETTE_DEPTH;
	public static final ModConfigSpec.DoubleValue OVERLAY_FEATHER_RATIO;
	public static final ModConfigSpec.IntValue OVERLAY_MAX_FEATHER_PX;
	public static final ModConfigSpec.DoubleValue OVERLAY_FEATHER_SOFTNESS;

	public static final ModConfigSpec SPEC;

	static {
		BUILDER.push("general");
		ENABLED = BUILDER.comment("Enable the wake-up cinematic when entering a world.").define("enabled", true);
		PLAY_ON_RETURN = BUILDER.comment("Play a shorter cinematic when rejoining a world you already woke up in.").define("playOnReturn", true);
		ONLY_OVERWORLD = BUILDER.comment("Only play the cinematic in the Overworld.").define("onlyOverworld", true);
		BUILDER.pop();

		BUILDER.push("first_wake");
		FIRST_WAKE_DURATION = BUILDER.comment("Duration in ticks (20 ticks = 1 second).").defineInRange("durationTicks", 150, 20, 600);
		FIRST_WAKE_HEIGHT = BUILDER.comment("How far below eye level the camera starts (blocks).").defineInRange("heightOffset", 1.55D, 0.0D, 4.0D);
		FIRST_WAKE_PITCH = BUILDER.comment("Extra downward pitch at the start (degrees).").defineInRange("pitchOffset", 34.0D, 0.0D, 60.0D);
		FIRST_WAKE_SHAKE = BUILDER.comment("Camera shake strength.").defineInRange("shakeAmplitude", 3.6D, 0.0D, 8.0D);
		FIRST_WAKE_ROLL = BUILDER.comment("Camera roll / tilt strength.").defineInRange("rollAmplitude", 2.2D, 0.0D, 6.0D);
		FIRST_WAKE_INTENSITY = BUILDER.comment("Overall overlay intensity multiplier.").defineInRange("effectIntensity", 1.0D, 0.1D, 2.0D);
		FIRST_WAKE_DARKEN = BUILDER.comment("Screen darkening multiplier.").defineInRange("darkenMultiplier", 0.65D, 0.0D, 1.5D);
		FIRST_WAKE_FOG = BUILDER.comment("Fog / blur feel multiplier.").defineInRange("fogMultiplier", 0.85D, 0.0D, 1.5D);
		FIRST_WAKE_FOV = BUILDER.comment("Fisheye FOV boost multiplier.").defineInRange("fovMultiplier", 0.15D, 0.0D, 0.5D);
		FIRST_WAKE_EYE_OPEN_RATIO = BUILDER.comment("How much of the timeline is used before the eyes fully open (0.1-1.0).").defineInRange("eyeOpenRatio", 0.88D, 0.3D, 1.0D);
		FIRST_WAKE_LOOK_GAIN = BUILDER.comment("How quickly mouse movement reduces camera shake.").defineInRange("lookRecoveryGain", 0.012D, 0.0D, 0.1D);
		BUILDER.pop();

		BUILDER.push("return_wake");
		RETURN_DURATION = BUILDER.comment("Duration in ticks for return visits.").defineInRange("durationTicks", 70, 10, 300);
		RETURN_HEIGHT = BUILDER.defineInRange("heightOffset", 0.65D, 0.0D, 4.0D);
		RETURN_PITCH = BUILDER.defineInRange("pitchOffset", 14.0D, 0.0D, 60.0D);
		RETURN_SHAKE = BUILDER.defineInRange("shakeAmplitude", 1.4D, 0.0D, 8.0D);
		RETURN_ROLL = BUILDER.defineInRange("rollAmplitude", 0.85D, 0.0D, 6.0D);
		RETURN_INTENSITY = BUILDER.defineInRange("effectIntensity", 0.55D, 0.1D, 2.0D);
		RETURN_DARKEN = BUILDER.defineInRange("darkenMultiplier", 0.65D, 0.0D, 1.5D);
		RETURN_FOG = BUILDER.defineInRange("fogMultiplier", 0.85D, 0.0D, 1.5D);
		RETURN_FOV = BUILDER.defineInRange("fovMultiplier", 0.15D, 0.0D, 0.5D);
		RETURN_EYE_OPEN_RATIO = BUILDER.defineInRange("eyeOpenRatio", 0.88D, 0.3D, 1.0D);
		RETURN_LOOK_GAIN = BUILDER.defineInRange("lookRecoveryGain", 0.02D, 0.0D, 0.1D);
		BUILDER.pop();

		BUILDER.push("overlay");
		OVERLAY_FEATHER_BANDS = BUILDER.comment("Eyelid feather quality (higher = smoother, more GPU work).").defineInRange("featherBands", 28, 8, 48);
		OVERLAY_H_SEGMENTS = BUILDER.comment("Horizontal segments for curved eyelids.").defineInRange("horizontalSegments", 12, 4, 24);
		OVERLAY_VIGNETTE_DEPTH = BUILDER.comment("Corner vignette depth in pixels.").defineInRange("vignetteDepth", 72, 16, 180);
		OVERLAY_FEATHER_RATIO = BUILDER.comment("Eyelid feather size as a fraction of screen height.").defineInRange("featherScreenRatio", 0.18D, 0.05D, 0.35D);
		OVERLAY_MAX_FEATHER_PX = BUILDER.comment("Maximum eyelid feather size in pixels.").defineInRange("maxFeatherPx", 120, 32, 240);
		OVERLAY_FEATHER_SOFTNESS = BUILDER.comment("Eyelid edge softness (higher = softer, less sharp spikes).").defineInRange("featherSoftness", 2.6D, 1.0D, 5.0D);
		BUILDER.pop();

		SPEC = BUILDER.build();
	}

	private WakeUpConfig() {
	}

	public static boolean isEnabled() {
		return ENABLED.get();
	}

	public static boolean playOnReturn() {
		return PLAY_ON_RETURN.get();
	}

	public static boolean onlyOverworld() {
		return ONLY_OVERWORLD.get();
	}

	public static WakeUpCinematicProfile profileFor(WakeUpCinematic.Mode mode) {
		if (mode == WakeUpCinematic.Mode.FIRST_WAKE) {
			return new WakeUpCinematicProfile(
					FIRST_WAKE_DURATION.get(),
					FIRST_WAKE_HEIGHT.get().floatValue(),
					FIRST_WAKE_PITCH.get().floatValue(),
					FIRST_WAKE_SHAKE.get().floatValue(),
					FIRST_WAKE_ROLL.get().floatValue(),
					FIRST_WAKE_INTENSITY.get().floatValue(),
					FIRST_WAKE_DARKEN.get().floatValue(),
					FIRST_WAKE_FOG.get().floatValue(),
					FIRST_WAKE_FOV.get().floatValue(),
					FIRST_WAKE_EYE_OPEN_RATIO.get().floatValue(),
					FIRST_WAKE_LOOK_GAIN.get().floatValue()
			);
		}
		return new WakeUpCinematicProfile(
				RETURN_DURATION.get(),
				RETURN_HEIGHT.get().floatValue(),
				RETURN_PITCH.get().floatValue(),
				RETURN_SHAKE.get().floatValue(),
				RETURN_ROLL.get().floatValue(),
				RETURN_INTENSITY.get().floatValue(),
				RETURN_DARKEN.get().floatValue(),
				RETURN_FOG.get().floatValue(),
				RETURN_FOV.get().floatValue(),
				RETURN_EYE_OPEN_RATIO.get().floatValue(),
				RETURN_LOOK_GAIN.get().floatValue()
		);
	}

	public static int overlayFeatherBands() {
		return OVERLAY_FEATHER_BANDS.get();
	}

	public static int overlayHorizontalSegments() {
		return OVERLAY_H_SEGMENTS.get();
	}

	public static int overlayVignetteDepth() {
		return OVERLAY_VIGNETTE_DEPTH.get();
	}

	public static float overlayFeatherScreenRatio() {
		return OVERLAY_FEATHER_RATIO.get().floatValue();
	}

	public static int overlayMaxFeatherPx() {
		return OVERLAY_MAX_FEATHER_PX.get();
	}

	public static float overlayFeatherSoftness() {
		return OVERLAY_FEATHER_SOFTNESS.get().floatValue();
	}
}
