package top.begonia.wizardry.api.client.particle.extension;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import top.begonia.wizardry.Wizardry;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 表示粒子的渲染层配置。
 * <p>
 * 该记录封装了提交粒子几何体所需的参数：是否为半透明层、纹理图集位置、
 * 图元拓扑、顶点格式、混合函数、深度比较操作、是否写深度、是否剔除背面。
 * {@link #getRenderPipeline(OitStage)} 会据此构建并缓存对应的 {@link RenderPipeline}。
 * </p>
 * <p>
 * 由于组合数量庞大（translucent × 纹理 × 拓扑 × 格式 × 混合函数 × 深度比较 × 2 × 2），
 * 不再提供预定义常量，统一通过 {@link #builder()} 链式构建。Builder 实例可复用，
 * 但每次 {@link Builder#build()} 都会产出一个不可变的 {@link Layer}；对同一组参数重复
 * build 得到的 Layer 在 {@code equals} 下相等，可安全作为 {@code Map} 的 key。
 * </p>
 *
 * @param translucent          该层是否按半透明处理；同时参与管线缓存键与相等性判断。
 * @param textureAtlasLocation 可选的纹理图集位置；为空表示该层不进行纹理采样。
 * @param primitiveTopology    顶点如何分组的 {@link PrimitiveTopology}。
 * @param vertexFormat         顶点属性布局 {@link VertexFormat}。
 * @param blendFunction        混合函数；{@code null} 表示不透明（使用默认颜色目标状态）。
 * @param depthCompareOp       深度比较操作。
 * @param depthWrite           是否写入深度。
 * @param cull                 是否开启背面剔除。
 */
public record Layer(
        boolean translucent,
        Optional<Identifier> textureAtlasLocation,
        PrimitiveTopology primitiveTopology,
        VertexFormat vertexFormat,
        @Nullable BlendFunction blendFunction,
        CompareOp depthCompareOp,
        boolean depthWrite,
        boolean cull
) {
    /**
     * 粒子图集位置标识。
     */
    public static final Identifier LOCATION_PARTICLES = Identifier.withDefaultNamespace("textures/atlas/particles.png");
    /**
     * 半透明粒子管线位置标识。
     */
    public static final Identifier TRANSLUCENT_ID = Identifier.fromNamespaceAndPath(Wizardry.MODID, "pipeline/translucent_particle");
    /**
     * 不透明粒子管线位置标识。
     */
    public static final Identifier OPAQUE_ID = Identifier.fromNamespaceAndPath(Wizardry.MODID, "pipeline/opaque_particle");
    /**
     * 带纹理粒子顶点着色器路径。
     */
    public static final Identifier VSH_PATH = Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/particle");
    /**
     * 带纹理粒子片元着色器路径。
     */
    public static final Identifier FSH_PATH = Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/particle");
    /**
     * 无纹理粒子顶点着色器路径。
     */
    public static final Identifier NO_TEXT_VSH_PATH = Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/no_tex_particle");
    /**
     * 无纹理粒子片元着色器路径。
     */
    public static final Identifier NO_TEXT_FSH_PATH = Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/no_tex_particle");
    /**
     * 管线缓存：按当前层配置与 OitStage 复用已构建的管线。
     */
    private static final Map<PipelineKey, RenderPipeline> PIPELINE_CACHE = new ConcurrentHashMap<>();
    public static final VertexFormat NO_TEX_PARTICLE = VertexFormat.builder(0)
            .addAttribute("Position", GpuFormat.RGB32_FLOAT)
            .addAttribute("Color", GpuFormat.RGBA8_UNORM)
            .addAttribute("UV2", GpuFormat.RG16_SINT)
            .build();

    public static final Layer TRANSLUCENT_QUAD_NO_DEPTH_WRITE = Layer.builder()
            .blend(BlendFunction.TRANSLUCENT)
            .depthWrite(false)
            .cull(true)
            .build();
    public static final Layer TRANSLUCENT_QUAD_DEPTH_WRITE = Layer.builder()
            .blend(BlendFunction.TRANSLUCENT)
            .particleAtlas()
            .topology(PrimitiveTopology.QUADS)
            .depthCompare(CompareOp.GREATER_THAN_OR_EQUAL)
            .depthWrite(true)
            .cull(true)
            .build();

    /**
     * 获取（或构建并缓存）当前层在指定 OIT 阶段下使用的渲染管线。
     *
     * @param oitStage 当前 OIT 阶段；可为 {@code null}。
     * @return 与该层配置对应的 {@link RenderPipeline}。
     */
    public @NonNull RenderPipeline getRenderPipeline(@Nullable OitStage oitStage) {
        PipelineKey key = new PipelineKey(this, oitStage);
        return PIPELINE_CACHE.computeIfAbsent(key, ignored -> this.buildPipeline());
    }

    /**
     * 根据当前层配置构建新的 {@link RenderPipeline}。
     * <p>
     * 该方法不做缓存，通常由 {@link #getRenderPipeline(OitStage)} 通过
     * {@link #PIPELINE_CACHE} 调用。
     * </p>
     *
     * @return 新构建的渲染管线。
     */
    private @NonNull RenderPipeline buildPipeline() {
        RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withPrimitiveTopology(this.primitiveTopology)
                .withVertexBinding(0, this.vertexFormat)
                .withCull(this.cull)
                .withDepthStencilState(new DepthStencilState(this.depthCompareOp, this.depthWrite));

        if (this.blendFunction == null) {
            builder.withColorTargetState(ColorTargetState.DEFAULT)
                    .withLocation(OPAQUE_ID);
        } else {
            builder.withColorTargetState(new ColorTargetState(this.blendFunction))
                    .withLocation(TRANSLUCENT_ID);
        }

        if (this.vertexFormat != NO_TEX_PARTICLE) {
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Layer(
                boolean translucent1,
                Optional<Identifier> atlasLocation,
                PrimitiveTopology topology,
                VertexFormat format,
                BlendFunction blendFunction1,
                CompareOp depthCompareOp1,
                boolean depthWrite1,
                boolean cull1
        ))) {
            return false;
        }
        return this.translucent == translucent1
                && this.textureAtlasLocation.equals(atlasLocation)
                && this.primitiveTopology == topology
                && this.vertexFormat.equals(format)
                && Objects.equals(this.blendFunction, blendFunction1)
                && this.depthCompareOp == depthCompareOp1
                && this.depthWrite == depthWrite1
                && this.cull == cull1;
    }

    @Override
    public int hashCode() {
        int result = Boolean.hashCode(this.translucent);
        result = 31 * result + this.textureAtlasLocation.hashCode();
        result = 31 * result + this.primitiveTopology.hashCode();
        result = 31 * result + this.vertexFormat.hashCode();
        result = 31 * result + Objects.hashCode(this.blendFunction);
        result = 31 * result + this.depthCompareOp.hashCode();
        result = 31 * result + Boolean.hashCode(this.depthWrite);
        result = 31 * result + Boolean.hashCode(this.cull);
        return result;
    }

    public static @NonNull Builder builder() {
        return new Builder();
    }

    /**
     * 从已有 Layer 复制一份 Builder，便于微调个别字段。
     */
    public @NonNull Builder toBuilder() {
        Builder builder = new Builder();
        builder.textureAtlasLocation = this.textureAtlasLocation;
        builder.primitiveTopology = this.primitiveTopology;
        builder.vertexFormat = this.vertexFormat;
        builder.blendFunction = this.blendFunction;
        builder.depthCompareOp = this.depthCompareOp;
        builder.depthWrite = this.depthWrite;
        builder.cull = this.cull;
        return builder;
    }

    public static final class Builder {
        private Optional<Identifier> textureAtlasLocation = Optional.of(LOCATION_PARTICLES);
        private PrimitiveTopology primitiveTopology = PrimitiveTopology.QUADS;
        private VertexFormat vertexFormat = DefaultVertexFormat.PARTICLE;
        private @Nullable BlendFunction blendFunction = null;
        private CompareOp depthCompareOp = CompareOp.GREATER_THAN;
        private boolean depthWrite = true;
        private boolean cull = true;

        private Builder() {
        }

        /**
         * 设置混合函数。{@code null} 表示不透明；非空表示启用混合（半透明）。
         * 是否半透明由该值直接决定，不再单独设置。
         */
        public Builder blend(@Nullable BlendFunction blendFunction) {
            this.blendFunction = blendFunction;
            return this;
        }

        public Builder textureAtlas(@Nullable Identifier location) {
            this.textureAtlasLocation = Optional.ofNullable(location);
            if (location == null) {
                this.vertexFormat = NO_TEX_PARTICLE;
            } else if (this.vertexFormat == NO_TEX_PARTICLE) {
                this.vertexFormat = DefaultVertexFormat.PARTICLE;
            }
            return this;
        }

        public Builder noTexture() {
            return this.textureAtlas(null);
        }

        public Builder particleAtlas() {
            return this.textureAtlas(LOCATION_PARTICLES);
        }

        public Builder topology(@NonNull PrimitiveTopology topology) {
            this.primitiveTopology = topology;
            return this;
        }

        public Builder depthCompare(@NonNull CompareOp depthCompareOp) {
            this.depthCompareOp = depthCompareOp;
            return this;
        }

        public Builder depthWrite(boolean depthWrite) {
            this.depthWrite = depthWrite;
            return this;
        }

        public Builder cull(boolean cull) {
            this.cull = cull;
            return this;
        }

        public @NonNull Layer build() {
            return new Layer(
                    this.blendFunction != null,
                    this.textureAtlasLocation,
                    this.primitiveTopology,
                    this.vertexFormat,
                    this.blendFunction,
                    this.depthCompareOp,
                    this.depthWrite,
                    this.cull
            );
        }
    }

    /**
     * 管线缓存键：由整个 Layer 配置与 OIT 阶段共同决定。
     * <p>
     * Layer 是 record，equals/hashCode 基于全部字段，直接作为缓存键即可。
     * 即使两个 Layer 的 blend/depth 相同，只要 translucent、纹理、拓扑、格式、
     * 剔除等任一字段不同，就视为不同管线，避免复用错误的管线配置。
     * </p>
     *
     * @param layer    层配置。
     * @param oitStage 当前 OIT 阶段，可为 {@code null}。
     */
    private record PipelineKey(@NonNull Layer layer, @Nullable OitStage oitStage) {
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof PipelineKey(Layer layer1, OitStage oitStage1))) {
                return false;
            }
            return this.layer.equals(layer1) && Objects.equals(this.oitStage, oitStage1);
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.layer, this.oitStage);
        }
    }
}