package fr.tathan.sky_aesthetics.client;

import fr.tathan.sky_aesthetics.client.data.SkiesRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector3fc;

public record SkyClock(float sunAngle, float moonAngle, float starAngle, float starBrightness, double dayTime, double gameTime, float rainLevel, float thunderLevel, int moonPhase, Vector3fc skyColor, double playerY) {

    public static final double DAY_LENGTH = 24000.0;

    public static SkyClock capture(SkyRenderState skyRenderState) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);

        double gameTime = 0.0;
        double dayTime = 0.0;
        float rainLevel = 0.0f;
        float thunderLevel = 0.0f;
        if (level != null) {
            gameTime = level.getGameTime() + partialTick;
            dayTime = Math.floorMod(level.getDefaultClockTime(), (long) DAY_LENGTH) + partialTick;
            rainLevel = level.getRainLevel(partialTick);
            thunderLevel = level.getThunderLevel(partialTick);
        }

        SkiesRegistry.PreviewOverrides overrides = SkiesRegistry.getPreviewOverrides();
        if (overrides.dayTime() >= 0) {
            dayTime = overrides.dayTime();
        }
        if (overrides.weather() != SkiesRegistry.PreviewWeather.REAL) {
            rainLevel = overrides.weather() == SkiesRegistry.PreviewWeather.CLEAR ? 0.0f : 1.0f;
            thunderLevel = overrides.weather() == SkiesRegistry.PreviewWeather.THUNDER ? 1.0f : 0.0f;
        }

        int moonPhase = skyRenderState.moonPhase != null ? skyRenderState.moonPhase.index() : 0;
        double playerY = player != null ? player.getY() : 0.0;

        return new SkyClock(skyRenderState.sunAngle, skyRenderState.moonAngle, skyRenderState.starAngle, skyRenderState.starBrightness, dayTime % DAY_LENGTH, gameTime, rainLevel, thunderLevel, moonPhase, skyRenderState.skyColor, playerY);
    }
}
