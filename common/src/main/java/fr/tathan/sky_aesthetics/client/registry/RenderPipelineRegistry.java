package fr.tathan.sky_aesthetics.client.registry;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import fr.tathan.SkyAesthetics;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;

import java.util.List;

public class RenderPipelineRegistry {

    public static final RenderPipeline CELESTIAL_NO_BLEND;
    public static final RenderPipeline CELESTIAL_BLEND;
    public static final RenderPipeline COLORED_STARS;

    public static final RenderPipeline SKYBOX_OPAQUE;
    public static final RenderPipeline SKYBOX_ALPHA;
    public static final RenderPipeline SKYBOX_ADD;
    public static final RenderPipeline SKYBOX_MULTIPLY;
    public static final RenderPipeline SKYBOX_SCREEN;
    public static final RenderPipeline SKY_DISC_BLEND;

    public static void init() {
    }

    public static List<RenderPipeline> skyboxPipelines() {
        return List.of(SKYBOX_OPAQUE, SKYBOX_ALPHA, SKYBOX_ADD, SKYBOX_MULTIPLY, SKYBOX_SCREEN);
    }

    static {
        CELESTIAL_NO_BLEND = RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.GLOBALS)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withLocation("pipeline/skyaesthetics_celestial")
                .withVertexShader("core/position_tex")
                .withFragmentShader("core/position_tex")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withColorTargetState(ColorTargetState.DEFAULT)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
                .build();

        CELESTIAL_BLEND = RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.GLOBALS)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withLocation("pipeline/skyaesthetics_celestial_blend")
                .withVertexShader("core/position_tex")
                .withFragmentShader("core/position_tex")
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
                .build();

        COLORED_STARS = RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.GLOBALS)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withLocation("pipeline/skyaesthetics_colored_stars")
                .withVertexShader("core/position_color")
                .withFragmentShader("core/position_color")
                .withColorTargetState(new ColorTargetState(BlendFunction.OVERLAY))
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
                .build();

        // Multiply and screen are mixed with the alpha in the shader
        SKYBOX_OPAQUE = skybox("opaque", ColorTargetState.DEFAULT);
        SKYBOX_ALPHA = skybox("alpha", new ColorTargetState(BlendFunction.TRANSLUCENT));
        SKYBOX_ADD = skybox("add", new ColorTargetState(new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE, BlendFactor.ZERO, BlendFactor.ONE)));
        SKYBOX_MULTIPLY = skybox("multiply", new ColorTargetState(new BlendFunction(BlendFactor.DST_COLOR, BlendFactor.ZERO, BlendFactor.ZERO, BlendFactor.ONE)));
        SKYBOX_SCREEN = skybox("screen", new ColorTargetState(new BlendFunction(BlendFactor.ONE, BlendFactor.ONE_MINUS_SRC_COLOR, BlendFactor.ZERO, BlendFactor.ONE)));

        SKY_DISC_BLEND = RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.GLOBALS)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.FOG)
                .withLocation("pipeline/skyaesthetics_sky_disc_blend")
                .withVertexShader("core/sky")
                .withFragmentShader("core/sky")
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_FAN)
                .withVertexBinding(0, DefaultVertexFormat.POSITION)
                .build();
    }

    private static RenderPipeline skybox(String name, ColorTargetState colorTargetState) {
        Identifier shader = Identifier.fromNamespaceAndPath(SkyAesthetics.MODID, "core/skybox");
        return RenderPipeline.builder()
                .withBindGroupLayout(BindGroupLayouts.GLOBALS)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.FOG)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withLocation(Identifier.fromNamespaceAndPath(SkyAesthetics.MODID, "pipeline/skybox_" + name))
                .withVertexShader(shader)
                .withFragmentShader(shader)
                .withCull(false)
                .withColorTargetState(colorTargetState)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
                .build();
    }
}
