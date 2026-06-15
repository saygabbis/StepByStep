package mc.saygabbis.stepbystep.client;

import mc.saygabbis.stepbystep.StepbystepMod;
import mc.saygabbis.stepbystep.config.WakeUpConfig;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = StepbystepMod.MODID, value = Dist.CLIENT)
public final class WakeUpCinematicClient {
	private static String pendingWorldKey;

	private WakeUpCinematicClient() {
	}

	@SubscribeEvent
	public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
		if (!tryStartCinematic(event.getPlayer())) {
			WakeUpCinematic.queueStart();
		}
	}

	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event) {
		LocalPlayer player = Minecraft.getInstance().player;

		if (WakeUpCinematic.consumePendingStart()) {
			tryStartCinematic(player);
		}

		if (WakeUpCinematic.isActive() && player != null) {
			WakeUpCinematic.updateLookRecovery(player.getYRot(), player.getXRot());
		}

		boolean wasActive = WakeUpCinematic.isActive();
		WakeUpCinematic.tick();

		if (wasActive && !WakeUpCinematic.isActive() && WakeUpCinematic.justFinished()
				&& WakeUpCinematic.getLastCompletedMode() == WakeUpCinematic.Mode.FIRST_WAKE && pendingWorldKey != null) {
			WakeUpClientStorage.markFullWakeSeen(pendingWorldKey);
		}
	}

	@SubscribeEvent
	public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
		if (!WakeUpCinematic.isActive())
			return;
		float partialTick = (float) event.getPartialTick();
		event.setYaw(event.getYaw() + WakeUpCinematic.getYawOffset(partialTick));
		event.setPitch(event.getPitch() + WakeUpCinematic.getPitchOffset(partialTick));
		event.setRoll(event.getRoll() + WakeUpCinematic.getRoll(partialTick));
		float heightOffset = WakeUpCinematic.getHeightOffset(partialTick);
		if (Math.abs(heightOffset) > 0.001F) {
			var camera = event.getCamera();
			var position = camera.getPosition();
			camera.setPosition(position.x, position.y + heightOffset, position.z);
		}
	}

	@SubscribeEvent
	public static void onComputeFov(ViewportEvent.ComputeFov event) {
		if (!WakeUpCinematic.isActive())
			return;
		event.setFOV(event.getFOV() * WakeUpCinematic.getFovMultiplier((float) event.getPartialTick()));
	}

	@SubscribeEvent
	public static void onRenderFog(ViewportEvent.RenderFog event) {
		if (!WakeUpCinematic.isActive())
			return;
		float fogStrength = WakeUpCinematic.getFogStrength((float) event.getPartialTick());
		if (fogStrength <= 0.01F)
			return;
		event.scaleNearPlaneDistance(Mth.lerp(fogStrength, 1.0F, 0.35F));
		event.scaleFarPlaneDistance(Mth.lerp(fogStrength, 1.0F, 0.45F));
		event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onRenderGui(RenderGuiEvent.Post event) {
		if (!WakeUpCinematic.isActive())
			return;
		renderWakeOverlay(event.getGuiGraphics(), event.getPartialTick());
	}

	private static boolean tryStartCinematic(LocalPlayer player) {
		if (!WakeUpConfig.isEnabled())
			return false;
		if (WakeUpCinematic.isActive())
			return true;
		Minecraft minecraft = Minecraft.getInstance();
		if (player == null)
			player = minecraft.player;
		if (player == null || player.connection == null)
			return false;
		if (WakeUpConfig.onlyOverworld() && player.level().dimension() != Level.OVERWORLD)
			return false;
		pendingWorldKey = getWorldKey(minecraft);
		boolean returning = WakeUpClientStorage.hasSeenFullWake(pendingWorldKey);
		if (returning && !WakeUpConfig.playOnReturn())
			return false;
		WakeUpCinematic.Mode mode = returning ? WakeUpCinematic.Mode.RETURN : WakeUpCinematic.Mode.FIRST_WAKE;
		WakeUpCinematic.begin(mode, player.getYRot(), player.getXRot());
		return true;
	}

	private static String getWorldKey(Minecraft minecraft) {
		if (minecraft.hasSingleplayerServer() && minecraft.getSingleplayerServer() != null) {
			return "sp:" + minecraft.getSingleplayerServer().getWorldData().getLevelName();
		}
		if (minecraft.getCurrentServer() != null) {
			return "mp:" + minecraft.getCurrentServer().ip;
		}
		return "unknown";
	}

	private static void renderWakeOverlay(GuiGraphics graphics, DeltaTracker partialTick) {
		Minecraft minecraft = Minecraft.getInstance();
		int width = minecraft.getWindow().getGuiScaledWidth();
		int height = minecraft.getWindow().getGuiScaledHeight();
		float tickDelta = partialTick.getGameTimeDeltaPartialTick(false);
		float envelope = WakeUpCinematic.getMasterEnvelope(tickDelta);
		float eyeOpen = WakeUpCinematic.getEyeOpen(tickDelta);

		drawDarkenOverlay(graphics, width, height, WakeUpCinematic.getDarkenStrength(tickDelta));
		drawCornerVignette(graphics, width, height, WakeUpCinematic.getCornerVignetteStrength(tickDelta));
		drawEyelidsFast(graphics, width, height, eyeOpen, envelope);
	}

	private static void drawDarkenOverlay(GuiGraphics graphics, int width, int height, float strength) {
		if (strength <= 0.01F)
			return;
		int alpha = Mth.clamp((int) (strength * 255.0F), 0, 220);
		graphics.fill(0, 0, width, height, (alpha << 24));
	}

	private static void drawCornerVignette(GuiGraphics graphics, int width, int height, float strength) {
		if (strength <= 0.01F)
			return;
		int vignetteDepth = WakeUpConfig.overlayVignetteDepth();
		for (int i = 0; i < vignetteDepth; i++) {
			float t = 1.0F - (i / (float) vignetteDepth);
			float fade = t * t * (3.0F - 2.0F * t);
			int alpha = Mth.clamp((int) (fade * strength * 200.0F), 0, 220);
			if (alpha <= 0)
				continue;
			int color = alpha << 24;
			graphics.fill(0, i, width, i + 1, color);
			graphics.fill(0, height - i - 1, width, height - i, color);
			graphics.fill(i, 0, i + 1, height, color);
			graphics.fill(width - i - 1, 0, width - i, height, color);
		}
	}

	private static void drawEyelidsFast(GuiGraphics graphics, int width, int height, float eyeOpen, float envelope) {
		if (envelope <= 0.01F)
			return;

		int centerY = height / 2;
		int gapHalf = (int) ((height * 0.5F) * eyeOpen);
		int topSlit = centerY - gapHalf;
		int bottomSlit = centerY + gapHalf;
		int minFeather = Math.max(32, WakeUpConfig.overlayMaxFeatherPx() / 2);
		int featherPx = Mth.clamp((int) (height * WakeUpConfig.overlayFeatherScreenRatio()), minFeather, WakeUpConfig.overlayMaxFeatherPx());

		drawTopLid(graphics, width, topSlit, featherPx, envelope, eyeOpen);
		drawBottomLid(graphics, width, height, bottomSlit, featherPx, envelope, eyeOpen);
	}

	private static void drawTopLid(GuiGraphics graphics, int width, int topSlit, int featherPx, float envelope, float eyeOpen) {
		int solidEnd = Math.max(0, topSlit - featherPx);
		if (solidEnd > 0) {
			graphics.fill(0, 0, width, solidEnd, 0xFF000000);
		}

		int featherBands = WakeUpConfig.overlayFeatherBands();
		int bandHeight = Math.max(1, featherPx / featherBands);
		for (int band = 0; band < featherBands; band++) {
			int y = solidEnd + band * bandHeight;
			if (y >= topSlit + featherPx / 2)
				break;
			float t = band / (float) Math.max(1, featherBands - 1);
			float rowAlpha = aeFeather(1.0F - t) * envelope;
			if (rowAlpha <= 0.01F)
				continue;
			drawLidStrip(graphics, width, y, y + bandHeight, rowAlpha, eyeOpen);
		}
	}

	private static void drawBottomLid(GuiGraphics graphics, int width, int height, int bottomSlit, int featherPx, float envelope, float eyeOpen) {
		int solidStart = Math.min(height, bottomSlit + featherPx);
		if (solidStart < height) {
			graphics.fill(0, solidStart, width, height, 0xFF000000);
		}

		int featherBands = WakeUpConfig.overlayFeatherBands();
		int bandHeight = Math.max(1, featherPx / featherBands);
		for (int band = 0; band < featherBands; band++) {
			int yEnd = bottomSlit + featherPx - band * bandHeight;
			int y = Math.max(bottomSlit, yEnd - bandHeight);
			if (y >= solidStart)
				break;
			float t = band / (float) Math.max(1, featherBands - 1);
			float rowAlpha = aeFeather(1.0F - t) * envelope;
			if (rowAlpha <= 0.01F)
				continue;
			drawLidStrip(graphics, width, y, y + bandHeight, rowAlpha, eyeOpen);
		}
	}

	private static void drawLidStrip(GuiGraphics graphics, int width, int y1, int y2, float rowAlpha, float eyeOpen) {
		int hSegments = WakeUpConfig.overlayHorizontalSegments();
		float segmentWidth = width / (float) hSegments;
		int halfWidth = width / 2;
		for (int segment = 0; segment < hSegments; segment++) {
			int x1 = (int) (segment * segmentWidth);
			int x2 = (int) ((segment + 1) * segmentWidth);
			int centerX = (int) (x1 + segmentWidth * 0.5F);
			float edgeDist = Math.abs(centerX - halfWidth) / (float) halfWidth;
			float cornerHold = (float) Math.pow(Mth.clamp(edgeDist, 0.0F, 1.0F), 0.35F);
			float slitFade = rowAlpha * (1.0F - edgeDist * edgeDist * (0.3F + eyeOpen * 0.15F));
			float alpha = Mth.lerp(cornerHold, slitFade, rowAlpha);
			int colorAlpha = Mth.clamp((int) (alpha * 255.0F), 0, 255);
			if (colorAlpha <= 0)
				continue;
			graphics.fill(x1, y1, Math.min(x2 + 1, width), y2, (colorAlpha << 24));
		}
	}

	private static float aeFeather(float t) {
		float clamped = Mth.clamp(t, 0.0F, 1.0F);
		float smooth = clamped * clamped * (3.0F - 2.0F * clamped);
		float softness = WakeUpConfig.overlayFeatherSoftness();
		float gaussian = (float) Math.exp(-Math.pow(1.0F - clamped, 2.0D) * softness);
		return Mth.clamp(smooth * gaussian, 0.0F, 1.0F);
	}
}
