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
import java.util.concurrent.ConcurrentHashMap;

public record Layer(
        boolean translucent,
        PrimitiveTopology primitiveTopology,
        VertexFormat vertexFormat,
        @Nullable BlendFunction blendFunction,
        CompareOp depthCompareOp,
        boolean depthWrite,
        boolean cull
) {
    public static final Identifier TRANSLUCENT_ID =
            Identifier.fromNamespaceAndPath(Wizardry.MODID, "pipeline/translucent_particle");
    public static final Identifier OPAQUE_ID =
            Identifier.fromNamespaceAndPath(Wizardry.MODID, "pipeline/opaque_particle");
    public static final Identifier VSH_PATH =
            Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/particle");
    public static final Identifier FSH_PATH =
            Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/particle");
    public static final Identifier NO_TEXT_VSH_PATH =
            Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/no_tex_particle");
    public static final Identifier NO_TEXT_FSH_PATH =
            Identifier.fromNamespaceAndPath(Wizardry.MODID, "core/no_tex_particle");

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
            .textured()
            .topology(PrimitiveTopology.QUADS)
            .depthCompare(CompareOp.GREATER_THAN_OR_EQUAL)
            .depthWrite(true)
            .cull(true)
            .build();

    public @NonNull RenderPipeline getRenderPipeline(@Nullable OitStage oitStage) {
        PipelineKey key = new PipelineKey(this, oitStage);
        return PIPELINE_CACHE.computeIfAbsent(key, ignored -> this.buildPipeline());
    }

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

    public @NonNull Builder toBuilder() {
        Builder builder = new Builder();
        builder.primitiveTopology = this.primitiveTopology;
        builder.vertexFormat = this.vertexFormat;
        builder.blendFunction = this.blendFunction;
        builder.depthCompareOp = this.depthCompareOp;
        builder.depthWrite = this.depthWrite;
        builder.cull = this.cull;
        return builder;
    }

    public static final class Builder {
        private PrimitiveTopology primitiveTopology = PrimitiveTopology.QUADS;
        private VertexFormat vertexFormat = DefaultVertexFormat.PARTICLE;
        private @Nullable BlendFunction blendFunction = null;
        private CompareOp depthCompareOp = CompareOp.GREATER_THAN;
        private boolean depthWrite = true;
        private boolean cull = true;

        private Builder() {
        }

        public Builder blend(@Nullable BlendFunction blendFunction) {
            this.blendFunction = blendFunction;
            return this;
        }

        public Builder textured() {
            this.vertexFormat = DefaultVertexFormat.PARTICLE;
            return this;
        }

        public Builder noTexture() {
            this.vertexFormat = NO_TEX_PARTICLE;
            return this;
        }

        public Builder particleAtlas() {
            return this.textured();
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
                    this.primitiveTopology,
                    this.vertexFormat,
                    this.blendFunction,
                    this.depthCompareOp,
                    this.depthWrite,
                    this.cull
            );
        }
    }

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