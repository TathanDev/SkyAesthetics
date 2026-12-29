package fr.tathan.sky_aesthetics.mixin.client;

import com.mojang.renderpearl.api.commands.RenderPass;
import fr.tathan.sky_aesthetics.client.utils.SkyHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkyRenderer.class, priority = 900)
public abstract class SkyRendererMixin {

    @Inject(method = "prepare(Lnet/minecraft/client/renderer/state/level/SkyRenderState;)V", at = @At("HEAD"))
    private void prepareCustomSky(SkyRenderState skyRenderState, CallbackInfo ci) {
        ClientLevel level = Minecraft.getInstance().level;
        SkyHelper.canRenderSky(level, planetSky -> SkyHelper.prepareSky(level, planetSky, skyRenderState));
    }

    @Inject(
        method = "render(Lnet/minecraft/client/renderer/state/level/SkyRenderState;Lcom/mojang/renderpearl/api/commands/RenderPass;Lorg/joml/Vector4f;)V",
        at = @At("HEAD"),
        cancellable = true
    )
    private void renderCustomSky(SkyRenderState skyRenderState, RenderPass renderPass, Vector4f fogColor, CallbackInfo ci) {
        SkyRenderer skyRenderer = (SkyRenderer) (Object) this;
        ClientLevel level = Minecraft.getInstance().level;
        SkyHelper.canRenderSky(level, planetSky -> {
            SkyHelper.renderSky(level, planetSky, skyRenderState, skyRenderer, renderPass, fogColor);
            ci.cancel();
        });
    }
}
