package top.begonia.wizardry.api.client.particle.extension;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.renderer.WizardryVertexFormat;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 表示粒子的渲染层配置。
 * <p>
 * 该记录封装了提交粒子几何体所需的参数：是否为半透明层、纹理图集位置、
 * 图元拓扑、顶点格式，以及由 {@link #state} 位域编码的混合模式、深度比较、
 * 深度写入和剔除状态。{@link #getRenderPipeline(OitStage)} 会据此构建并缓存
 * 对应的 {@link RenderPipeline}。
 * </p>
 *
 * @param translucent          该层是否按半透明处理；同时参与管线缓存键与相等性判断。
 * @param textureAtlasLocation 可选的纹理图集位置；为空表示该层不进行纹理采样。
 * @param primitiveTopology    顶点如何分组的 {@link PrimitiveTopology}。
 * @param vertexFormat         顶点属性布局 {@link VertexFormat}。
 * @param state                由 {@link #encodeState(int, int, boolean, boolean)} 编码的渲染状态位域：
 *                             混合模式、深度比较函数、深度写入、剔除。
 */
public record Layer(
        boolean translucent,
        Optional<Identifier> textureAtlasLocation,
        PrimitiveTopology primitiveTopology,
        VertexFormat vertexFormat,
        int state
) {
    /**
     * 混合模式位域起始偏移（bits 0..3）。
     */
    public static final int BLEND_SHIFT = 0;
    /**
     * 混合模式位域掩码。
     */
    public static final int BLEND_MASK = 0xF;
    /**
     * 深度比较函数位域起始偏移（bits 4..7）。
     */
    public static final int DEPTH_COMPARE_SHIFT = 4;
    /**
     * 深度比较函数位域掩码。
     */
    public static final int DEPTH_COMPARE_MASK = 0xF;
    /**
     * 深度写入开关位（bit 8）：置位表示写深度。
     */
    public static final int DEPTH_WRITE_BIT = 1 << 8;
    /**
     * 背面剔除开关位（bit 9）：置位表示开启剔除。
     */
    public static final int CULL_BIT = 1 << 9;
    /**
     * 不透明混合（使用默认颜色目标状态）。
     */
    public static final int BLEND_OPAQUE = 0;
    /**
     * 标准半透明混合（{@link BlendFunction#TRANSLUCENT}）。
     */
    public static final int BLEND_TRANSLUCENT = 1;
    /**
     * 加法混合（{@link BlendFunction#ADDITIVE}）。
     */
    public static final int BLEND_ADDITIVE = 2;
    /**
     * 闪电/叠加混合（{@link BlendFunction#LIGHTNING}）。
     */
    public static final int BLEND_LIGHTNING = 3;
    /**
     * 深度比较：小于。
     */
    public static final int DEPTH_LESS_THAN = 0;
    /**
     * 深度比较：小于等于。
     */
    public static final int DEPTH_LESS_THAN_OR_EQUAL = 1;
    /**
     * 深度比较：大于。
     */
    public static final int DEPTH_GREATER_THAN = 2;
    /**
     * 深度比较：大于等于。
     */
    public static final int DEPTH_GREATER_THAN_OR_EQUAL = 3;
    /**
     * 深度比较：永远通过。
     */
    public static final int DEPTH_ALWAYS_PASS = 4;
    /**
     * 深度比较：等于。
     */
    public static final int DEPTH_EQUAL = 5;
    /**
     * 粒子图集位置标识。
     */
    public static final Identifier LOCATION_PARTICLES = Identifier.withDefaultNamespace("textures/atlas/particles.png");

    /**
     * 将混合模式、深度比较、深度写入和剔除状态编码为位域。
     *
     * @param blend        混合模式，取值见 {@code BLEND_*} 常量。
     * @param depthCompare 深度比较函数，取值见 {@code DEPTH_*} 常量。
     * @param depthWrite   是否写深度。
     * @param cull         是否开启背面剔除。
     * @return 编码后的 state 位域。
     */
    public static int encodeState(int blend, int depthCompare, boolean depthWrite, boolean cull) {
        return (blend & BLEND_MASK)
                | ((depthCompare & DEPTH_COMPARE_MASK) << DEPTH_COMPARE_SHIFT)
                | (depthWrite ? DEPTH_WRITE_BIT : 0)
                | (cull ? CULL_BIT : 0);
    }

    /**
     * 不透明 + 深度 Greater + 不写深度 + 剔除开启。
     */
    public static final int O_DGT_NDW_C_STATE = encodeState(BLEND_OPAQUE, DEPTH_GREATER_THAN, false, true);
    /**
     * 半透明 + 深度 Greater + 不写深度 + 剔除开启。
     */
    public static final int T_DGT_NDW_C_STATE = encodeState(BLEND_TRANSLUCENT, DEPTH_GREATER_THAN, false, true);
    /**
     * 半透明 + 深度 Greater + 不写深度 + 剔除关闭。
     */
    public static final int T_DGT_NDW_NC_STATE = encodeState(BLEND_TRANSLUCENT, DEPTH_GREATER_THAN, false, false);
    /**
     * 不透明 + 深度 Greater + 写深度 + 剔除开启。
     */
    public static final int O_DGT_DW_C_STATE = encodeState(BLEND_OPAQUE, DEPTH_GREATER_THAN, true, true);
    /**
     * 半透明 + 深度 Greater + 写深度 + 剔除开启。
     */
    public static final int T_DGT_DW_C_STATE = encodeState(BLEND_TRANSLUCENT, DEPTH_GREATER_THAN, true, true);

    /**
     * 不透明混合<br>
     * 深度测试 Greater<br>
     * 不写深度<br>
     * 剔除开启
     */
    public static final Layer OPAQUE_QUAD_NO_DEPTH_WRITE = new Layer(
            false,
            Optional.of(LOCATION_PARTICLES),
            PrimitiveTopology.QUADS,
            DefaultVertexFormat.PARTICLE,
            O_DGT_NDW_C_STATE
    );

    /**
     * 不透明混合<br>
     * 深度测试 Greater<br>
     * 写深度<br>
     * 剔除开启
     */
    public static final Layer OPAQUE_QUAD_DEPTH_WRITE = new Layer(
            false,
            Optional.of(LOCATION_PARTICLES),
            PrimitiveTopology.QUADS,
            DefaultVertexFormat.PARTICLE,
            O_DGT_DW_C_STATE
    );

    /**
     * 半透明混合<br>
     * 深度测试 Greater<br>
     * 不写深度<br>
     * 剔除开启
     */
    public static final Layer TRANSLUCENT_QUAD_NO_DEPTH_WRITE = new Layer(
            true,
            Optional.of(LOCATION_PARTICLES),
            PrimitiveTopology.QUADS,
            DefaultVertexFormat.PARTICLE,
            T_DGT_NDW_C_STATE
    );

    /**
     * 半透明混合<br>
     * 深度测试 Greater<br>
     * 写深度<br>
     * 剔除开启
     */
    public static final Layer TRANSLUCENT_QUAD_DEPTH_WRITE = new Layer(
            true,
            Optional.of(LOCATION_PARTICLES),
            PrimitiveTopology.QUADS,
            DefaultVertexFormat.PARTICLE,
            T_DGT_DW_C_STATE
    );

    /**
     * 不透明混合<br>
     * 深度测试 Greater<br>
     * 不写深度<br>
     * 剔除开启
     */
    public static final Layer OPAQUE_NO_TEX_QUAD_NO_DEPTH_WRITE = new Layer(
            false,
            Optional.empty(),
            PrimitiveTopology.QUADS,
            WizardryVertexFormat.NO_TEX_PARTICLE,
            O_DGT_NDW_C_STATE
    );

    /**
     * 不透明混合<br>
     * 深度测试 Greater<br>
     * 写深度<br>
     * 剔除开启
     */
    public static final Layer OPAQUE_NO_TEX_QUAD_DEPTH_WRITE = new Layer(
            false,
            Optional.empty(),
            PrimitiveTopology.QUADS,
            WizardryVertexFormat.NO_TEX_PARTICLE,
            O_DGT_DW_C_STATE
    );

    /**
     * 半透明混合<br>
     * 深度测试 Greater<br>
     * 不写深度<br>
     * 剔除开启
     */
    public static final Layer TRANSLUCENT_NO_TEX_QUAD_NO_DEPTH_WRITE = new Layer(
            true,
            Optional.empty(),
            PrimitiveTopology.QUADS,
            WizardryVertexFormat.NO_TEX_PARTICLE,
            T_DGT_NDW_C_STATE
    );

    /**
     * 半透明混合<br>
     * 深度测试 Greater<br>
     * 写深度<br>
     * 剔除开启
     */
    public static final Layer TRANSLUCENT_NO_TEX_QUAD_DEPTH_WRITE = new Layer(
            true,
            Optional.empty(),
            PrimitiveTopology.QUADS,
            WizardryVertexFormat.NO_TEX_PARTICLE,
            T_DGT_DW_C_STATE
    );

    /**
     * 不透明混合<br>
     * 深度测试 Greater<br>
     * 不写深度<br>
     * 剔除开启
     */
    public static final Layer OPAQUE_TRIANGLE_NO_DEPTH_WRITE = new Layer(
            false,
            Optional.of(LOCATION_PARTICLES),
            PrimitiveTopology.TRIANGLE_STRIP,
            DefaultVertexFormat.PARTICLE,
            O_DGT_NDW_C_STATE
    );

    /**
     * 不透明混合<br>
     * 深度测试 Greater<br>
     * 写深度<br>
     * 剔除开启
     */
    public static final Layer OPAQUE_TRIANGLE_DEPTH_WRITE = new Layer(
            false,
            Optional.of(LOCATION_PARTICLES),
            PrimitiveTopology.TRIANGLE_STRIP,
            DefaultVertexFormat.PARTICLE,
            O_DGT_DW_C_STATE
    );

    /**
     * 半透明混合<br>
     * 深度测试 Greater<br>
     * 不写深度<br>
     * 剔除开启
     */
    public static final Layer TRANSLUCENT_TRIANGLE_NO_DEPTH_WRITE = new Layer(
            true,
            Optional.of(LOCATION_PARTICLES),
            PrimitiveTopology.TRIANGLE_STRIP,
            DefaultVertexFormat.PARTICLE,
            T_DGT_NDW_C_STATE
    );

    /**
     * 半透明混合<br>
     * 深度测试 Greater<br>
     * 写深度<br>
     * 剔除开启
     */
    public static final Layer TRANSLUCENT_TRIANGLE_DEPTH_WRITE = new Layer(
            true,
            Optional.of(LOCATION_PARTICLES),
            PrimitiveTopology.TRIANGLE_STRIP,
            DefaultVertexFormat.PARTICLE,
            T_DGT_DW_C_STATE
    );

    /**
     * 不透明混合<br>
     * 深度测试 Greater<br>
     * 不写深度<br>
     * 剔除开启
     */
    public static final Layer OPAQUE_NO_TEX_TRIANGLE_NO_DEPTH_WRITE = new Layer(
            false,
            Optional.empty(),
            PrimitiveTopology.TRIANGLE_STRIP,
            WizardryVertexFormat.NO_TEX_PARTICLE,
            O_DGT_NDW_C_STATE
    );

    /**
     * 不透明混合<br>
     * 深度测试 Greater<br>
     * 写深度<br>
     * 剔除开启
     */
    public static final Layer OPAQUE_NO_TEX_TRIANGLE_DEPTH_WRITE = new Layer(
            false,
            Optional.empty(),
            PrimitiveTopology.TRIANGLE_STRIP,
            WizardryVertexFormat.NO_TEX_PARTICLE,
            O_DGT_DW_C_STATE
    );

    /**
     * 半透明混合<br>
     * 深度测试 Greater<br>
     * 不写深度<br>
     * 剔除开启
     */
    public static final Layer TRANSLUCENT_NO_TEX_TRIANGLE_NO_DEPTH_WRITE = new Layer(
            true,
            Optional.empty(),
            PrimitiveTopology.TRIANGLE_STRIP,
            WizardryVertexFormat.NO_TEX_PARTICLE,
            T_DGT_NDW_C_STATE
    );
    /**
     * 半透明混合<br>
     * 深度测试 Greater<br>
     * 不写深度<br>
     * 剔除关闭
     */
    public static final Layer TRANSLUCENT_NO_TEX_TRIANGLE_NC_NO_DEPTH_WRITE = new Layer(
            true,
            Optional.empty(),
            PrimitiveTopology.TRIANGLE_STRIP,
            WizardryVertexFormat.NO_TEX_PARTICLE,
            T_DGT_NDW_NC_STATE
    );

    /**
     * 半透明混合<br>
     * 深度测试 Greater<br>
     * 写深度<br>
     * 剔除开启
     */
    public static final Layer TRANSLUCENT_NO_TEX_TRIANGLE_DEPTH_WRITE = new Layer(
            true,
            Optional.empty(),
            PrimitiveTopology.TRIANGLE_STRIP,
            WizardryVertexFormat.NO_TEX_PARTICLE,
            T_DGT_DW_C_STATE
    );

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
     * 管线缓存：按 state、translucent、OitStage 复用已构建的管线。
     */
    private static final Map<PipelineKey, RenderPipeline> PIPELINE_CACHE = new ConcurrentHashMap<>();

    /**
     * @return 当前 state 中的混合模式。
     */
    public int blendMode() {
        return state & BLEND_MASK;
    }

    /**
     * @return 当前 state 中的深度比较函数编码。
     */
    public int depthCompare() {
        return (state >> DEPTH_COMPARE_SHIFT) & DEPTH_COMPARE_MASK;
    }

    /**
     * @return 当前 state 是否启用深度写入。
     */
    public boolean depthWrite() {
        return (state & DEPTH_WRITE_BIT) != 0;
    }

    /**
     * @return 当前 state 是否启用背面剔除。
     */
    public boolean cull() {
        return (state & CULL_BIT) != 0;
    }

    /**
     * 将 {@link #blendMode()} 解码为 {@link BlendFunction}。
     *
     * @return 对应的混合函数；不透明模式返回 {@code null}，表示使用默认颜色目标状态。
     * @throws IllegalStateException 若 state 中的混合模式编码未知。
     */
    private @Nullable BlendFunction blendFunction() {
        return switch (blendMode()) {
            case BLEND_OPAQUE -> null;
            case BLEND_TRANSLUCENT -> BlendFunction.TRANSLUCENT;
            case BLEND_ADDITIVE -> BlendFunction.ADDITIVE;
            case BLEND_LIGHTNING -> BlendFunction.LIGHTNING;
            default -> throw new IllegalStateException("Unknown blend mode: " + blendMode());
        };
    }

    /**
     * 将 {@link #depthCompare()} 解码为 {@link CompareOp}。
     *
     * @return 对应的深度比较操作。
     * @throws IllegalStateException 若 state 中的深度比较编码未知。
     */
    private CompareOp depthCompareOp() {
        return switch (depthCompare()) {
            case DEPTH_LESS_THAN -> CompareOp.LESS_THAN;
            case DEPTH_LESS_THAN_OR_EQUAL -> CompareOp.LESS_THAN_OR_EQUAL;
            case DEPTH_GREATER_THAN -> CompareOp.GREATER_THAN;
            case DEPTH_GREATER_THAN_OR_EQUAL -> CompareOp.GREATER_THAN_OR_EQUAL;
            case DEPTH_ALWAYS_PASS -> CompareOp.ALWAYS_PASS;
            case DEPTH_EQUAL -> CompareOp.EQUAL;
            default -> throw new IllegalStateException("Unknown depth compare: " + depthCompare());
        };
    }

    /**
     * 获取（或构建并缓存）当前层在指定 OIT 阶段下使用的渲染管线。
     *
     * @param oitStage 当前 OIT 阶段；可为 {@code null}。
     * @return 与该层配置对应的 {@link RenderPipeline}。
     */
    public @NonNull RenderPipeline getRenderPipeline(@Nullable OitStage oitStage) {
        PipelineKey key = new PipelineKey(this.state, this.translucent, oitStage);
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
                .withCull(this.cull())
                .withDepthStencilState(new DepthStencilState(depthCompareOp(), this.depthWrite()));
        BlendFunction blend = this.blendFunction();
        if (blend == null) {
            builder.withColorTargetState(ColorTargetState.DEFAULT)
                    .withLocation(OPAQUE_ID);
        } else {
            builder.withColorTargetState(new ColorTargetState(blend))
                    .withLocation(TRANSLUCENT_ID);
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Layer(
                boolean translucent1, Optional<Identifier> atlasLocation, PrimitiveTopology topology,
                VertexFormat format, int state1
        ))) {
            return false;
        }
        return this.translucent == translucent1
                && this.textureAtlasLocation.equals(atlasLocation)
                && this.primitiveTopology == topology
                && this.vertexFormat.equals(format)
                && this.state == state1;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                this.translucent,
                this.textureAtlasLocation,
                this.primitiveTopology,
                this.vertexFormat,
                this.state
        );
    }

    /**
     * 管线缓存键：由 state、translucent 与 OIT 阶段共同决定。
     * <p>
     * 即使 state 相同，半透明标记或 OIT 阶段不同也视为不同管线，
     * 避免复用错误的管线配置。
     * </p>
     *
     * @param state       state 位域。
     * @param translucent 是否半透明。
     * @param oitStage    当前 OIT 阶段，可为 {@code null}。
     */
    private record PipelineKey(int state, boolean translucent, @Nullable OitStage oitStage) {
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof PipelineKey(int state1, boolean translucent1, OitStage stage))) {
                return false;
            }
            return this.state == state1
                    && this.translucent == translucent1
                    && this.oitStage == stage;
        }

        @Override
        public int hashCode() {
            int result = Integer.hashCode(this.state);
            result = 31 * result + Boolean.hashCode(this.translucent);
            result = 31 * result + (this.oitStage != null ? this.oitStage.hashCode() : 0);
            return result;
        }
    }
}