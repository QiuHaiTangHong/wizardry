package top.begonia.wizardry.api.client.particle.extension;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.renderer.WizardryVertexFormat;

import java.util.Objects;
import java.util.Optional;

/**
 * 表示粒子的渲染层配置。
 * <p>
 * 该记录封装了渲染粒子几何体所需的所有必要参数，
 * 包括是否将其视为半透明或不透明、使用哪个纹理图集、顶点格式结构、
 * 图元拓扑结构以及应用的具体 {@link RenderPipeline}（渲染管线）。
 * </p>
 *
 * @param translucent          该层是否需要处理半透明效果（例如混合模式）。
 * @param textureAtlasLocation 可选的纹理图集位置。如果为空，则该层不需要纹理采样。
 * @param primitiveTopology    指示顶点如何分组的 {@link PrimitiveTopology}。
 */
public record Layer(
        boolean translucent,
        Optional<Identifier> textureAtlasLocation,
        PrimitiveTopology primitiveTopology,
        VertexFormat vertexFormat
) {
    public static final Layer OPAQUE_QUAD = new Layer(
            false,
            Optional.of(TextureAtlas.LOCATION_PARTICLES),
            PrimitiveTopology.QUADS,
            DefaultVertexFormat.PARTICLE
    );
    public static final Layer OPAQUE_TRIANGLE = new Layer(
            false,
            Optional.of(TextureAtlas.LOCATION_PARTICLES),
            PrimitiveTopology.TRIANGLE_STRIP,
            DefaultVertexFormat.PARTICLE
    );
    public static final Layer TRANSLUCENT_QUAD = new Layer(
            true,
            Optional.of(TextureAtlas.LOCATION_PARTICLES),
            PrimitiveTopology.QUADS,
            DefaultVertexFormat.PARTICLE
    );
    public static final Layer TRANSLUCENT_TRIANGLE = new Layer(
            true,
            Optional.of(TextureAtlas.LOCATION_PARTICLES),
            PrimitiveTopology.TRIANGLE_STRIP,
            DefaultVertexFormat.PARTICLE
    );
    public static final Layer NO_TEX_TRANSLUCENT_TRIANGLE = new Layer(
            true,
            Optional.empty(),
            PrimitiveTopology.TRIANGLE_STRIP,
            WizardryVertexFormat.NO_TEX_PARTICLE
    );
    /**
     * 默认的半透明四边形渲染层, 使用位置颜色顶点格式, 不包含纹理图集
     */
    public static final Layer NO_TEX_QUAD = new Layer(
            true,
            Optional.empty(),
            PrimitiveTopology.QUADS,
            WizardryVertexFormat.NO_TEX_PARTICLE
    );
    public static final Layer NO_TEX_TRIANGLE = new Layer(
            true,
            Optional.empty(),
            PrimitiveTopology.TRIANGLE_STRIP,
            WizardryVertexFormat.NO_TEX_PARTICLE
    );

    public static final Identifier TRANSLUCENT_ID = Identifier.fromNamespaceAndPath(Wizardry.MODID, "pipeline/translucent_particle");
    public static final Identifier OPAQUE_ID = Identifier.fromNamespaceAndPath(Wizardry.MODID, "pipeline/opaque_particle");
    public static final Identifier VSH_PATH = Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/particle");
    public static final Identifier FSH_PATH = Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/particle");
    public static final Identifier NO_TEXT_VSH_PATH = Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/no_tex_particle");
    public static final Identifier NO_TEXT_FSH_PATH = Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/no_tex_particle");


    public @NonNull RenderPipeline getRenderPipeline(OitStage oitStage) {
        RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withPrimitiveTopology(this.primitiveTopology)
                .withVertexBinding(0, this.vertexFormat)
                .withCull(true);
        if (this.translucent) {
            builder.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                    .withLocation(TRANSLUCENT_ID)
                    .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
        } else {
            builder.withColorTargetState(ColorTargetState.DEFAULT)
                    .withLocation(OPAQUE_ID)
                    .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true));
        }
        if (this.vertexFormat != WizardryVertexFormat.NO_TEX_PARTICLE) {
            builder.withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
                    .withVertexShader(VSH_PATH)
                    .withFragmentShader(FSH_PATH);
        } else {
            builder.withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                    .withVertexShader(NO_TEXT_VSH_PATH)
                    .withFragmentShader(NO_TEXT_FSH_PATH);
        }
        return builder.build();
    }

    public static Layer bySprite(@NonNull TextureAtlasSprite sprite) {
        boolean translucent = sprite.transparency().hasTransparent();
        return translucent ? TRANSLUCENT_QUAD : OPAQUE_QUAD;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Layer(
                boolean translucent1,
                Optional<Identifier> atlasLocation,
                PrimitiveTopology topology,
                VertexFormat format
        ))) {
            return false;
        }

        return this.translucent == translucent1
                && this.textureAtlasLocation.equals(atlasLocation)
                && this.primitiveTopology == topology
                && this.vertexFormat.equals(format);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                this.translucent,
                this.textureAtlasLocation,
                this.primitiveTopology,
                this.vertexFormat
        );
    }
}
