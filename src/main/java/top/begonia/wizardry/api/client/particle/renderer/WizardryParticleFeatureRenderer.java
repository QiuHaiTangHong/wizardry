package top.begonia.wizardry.api.client.particle.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.feature.FeatureFrameContext;
import net.minecraft.client.renderer.feature.FeatureRenderer;
import net.minecraft.client.renderer.feature.FeatureRendererType;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.client.renderer.oit.OitStage;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.extension.TextureConfig;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;

import java.nio.IntBuffer;
import java.util.*;

public class WizardryParticleFeatureRenderer implements FeatureRenderer<WizardryParticleFeatureRenderer.Submit> {
    public static final FeatureRendererType<WizardryParticleFeatureRenderer.Submit> TYPE =
            FeatureRendererType.create("MultipleQuadParticle");
    private final List<PreparedGroup> groups = new ArrayList<>();
    private @Nullable GpuBufferSlice dynamicTransforms;

    @Override
    public void prepareGroup(
            @NonNull FeatureFrameContext context,
            @NonNull List<Submit> submits,
            boolean strictlyOrdered
    ) {
        if (!submits.isEmpty()) {
            StagedVertexBuffer stagedVertexBuffer = context.stagedVertexBuffer();
            Map<BufferSegment, StagedVertexBuffer.Draw> drawBySegment = new LinkedHashMap<>();
            for (Submit submit : submits) {
                WizardryParticleRenderState particles = submit.particles();
                if (!particles.isEmpty()) {
                    for (BufferSegment segment : particles.segments()) {
                        Layer layer = segment.layer();
                        if (layer.translucent() != submit.translucent()) {
                            continue;
                        }
                        StagedVertexBuffer.Draw draw = drawBySegment.computeIfAbsent(
                                segment,
                                ignored -> stagedVertexBuffer.appendDraw(
                                        layer.vertexFormat(),
                                        layer.primitiveTopology()
                                )
                        );
                        segment.build(stagedVertexBuffer.getVertexBuilder(draw));
                        stagedVertexBuffer.requestIndexCount(draw);
                    }
                }
            }
            boolean translucent = submits.getFirst().translucent();
            this.groups.add(new PreparedGroup(drawBySegment, translucent));
        }
    }

    @Override
    public void finishPrepare(@NonNull FeatureFrameContext context) {
        this.dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy());
    }

    @Override
    public void executeGroup(
            @NonNull FeatureFrameContext featureFrameContext,
            @Nullable OitStage oitStage,
            @NonNull RenderPass renderPass,
            int groupIndex,
            @NonNull List<Submit> submits,
            boolean strictlyOrdered
    ) {
        PreparedGroup group = this.groups.get(groupIndex);
        renderPass.pushDebugGroup(() -> "Particles - " + (group.translucent ? "Translucent" : "Solid"));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", Objects.requireNonNull(this.dynamicTransforms));
        renderPass.setUniform("Sampler2", featureFrameContext.lightmap(),
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        drawLayers(featureFrameContext.stagedVertexBuffer(), group, renderPass, oitStage);
        renderPass.popDebugGroup();
    }

    private static void drawLayers(
            StagedVertexBuffer stagedBuffer,
            @NonNull PreparedGroup group,
            RenderPass renderPass,
            @Nullable OitStage oitStage
    ) {
        for (Map.Entry<BufferSegment, StagedVertexBuffer.Draw> entry : group.layers.entrySet()) {
            BufferSegment segment = entry.getKey();
            Layer layer = segment.layer();
            StagedVertexBuffer.ExecuteInfo executeInfo = stagedBuffer.getExecuteInfo(entry.getValue());
            if (executeInfo == null) {
                continue;
            }
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(
                    layer.getRenderPipeline(oitStage),
                    renderPass.activeSubpass()
            ));
            renderPass.setVertexBuffer(0, executeInfo.vertexBuffer().slice());
            renderPass.setIndexBuffer(executeInfo.indexBuffer(), executeInfo.indexType());

            int globalFirstIndex = executeInfo.firstIndex();
            int globalBaseVertex = executeInfo.baseVertex();

            if (segment.textureGroupCount() == 0) {
                // 没有任何纹理区间
                if (segment.isTextured()) {
                    TextureConfig defaultConfig = segment.defaultTextureConfig();
                    if (defaultConfig != null) {
                        renderPass.setUniform(
                                "Sampler0",
                                defaultConfig.handle().textureView(),
                                defaultConfig.gpuSampler()
                        );
                    }
                }

                if (segment.hasPrimitiveRanges()) {
                    drawMultiPrimitive(renderPass, segment.primitiveCount(),
                            globalFirstIndex, globalBaseVertex, segment::forEachPrimitive);
                } else {
                    renderPass.drawIndexed(
                            executeInfo.indexCount(),
                            1,
                            globalFirstIndex,
                            globalBaseVertex,
                            0
                    );
                }
                continue;
            }

            segment.forEachTextureGroup((textureConfig, ranges) -> {
                renderPass.setUniform(
                        "Sampler0",
                        textureConfig.handle().textureView(),
                        textureConfig.gpuSampler()
                );

                int rangeCount = ranges.size() / 2;
                if (rangeCount == 1) {
                    int start = ranges.getInt(0);
                    int end = ranges.getInt(1);
                    renderPass.drawIndexed(end - start, 1, globalFirstIndex + start, globalBaseVertex, 0);
                } else if (rangeCount > 1) {
                    IntBuffer params = MemoryUtil.memAllocInt(rangeCount * 3);
                    try {
                        for (int i = 0; i < rangeCount; i++) {
                            int start = ranges.getInt(i * 2);
                            int end = ranges.getInt(i * 2 + 1);
                            params.put(globalFirstIndex + start);
                            params.put(end - start);
                            params.put(globalBaseVertex);
                        }
                        params.flip();
                        renderPass.multiDrawIndexed(params, 1, 0, rangeCount);
                    } finally {
                        MemoryUtil.memFree(params);
                    }
                }
            });
        }
    }

    private static void drawMultiPrimitive(
            RenderPass renderPass,
            int primitiveCount,
            int globalFirstIndex,
            int globalBaseVertex,
            @NonNull PrimitiveFeed feed
    ) {
        if (primitiveCount <= 0) {
            return;
        }
        IntBuffer params = MemoryUtil.memAllocInt(primitiveCount * 3);
        try {
            feed.feed((firstIndex, indexCount) -> {
                params.put(globalFirstIndex + firstIndex);
                params.put(indexCount);
                params.put(globalBaseVertex);
            });
            params.flip();
            renderPass.multiDrawIndexed(params, 1, 0, primitiveCount);
        } finally {
            MemoryUtil.memFree(params);
        }
    }

    @FunctionalInterface
    private interface PrimitiveFeed {
        void feed(BufferSegment.PrimitiveConsumer consumer);
    }

    @Override
    public void finishExecute(@NonNull FeatureFrameContext context) {
        this.groups.clear();
        this.dynamicTransforms = null;
    }

    private record PreparedGroup(
            Map<BufferSegment, StagedVertexBuffer.Draw> layers,
            boolean translucent
    ) {
    }

    public record Submit(
            WizardryParticleRenderState particles,
            boolean translucent
    ) implements SubmitNode {
        @Override
        public @NonNull FeatureRendererType<Submit> featureType() {
            return WizardryParticleFeatureRenderer.TYPE;
        }
    }
}