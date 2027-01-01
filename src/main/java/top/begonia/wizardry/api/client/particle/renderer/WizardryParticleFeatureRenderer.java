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
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryUtil;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;

import java.nio.IntBuffer;
import java.util.*;

public class WizardryParticleFeatureRenderer implements FeatureRenderer<WizardryParticleFeatureRenderer.Submit> {
    public static final FeatureRendererType<WizardryParticleFeatureRenderer.Submit> TYPE = FeatureRendererType.create("MultipleQuadParticle");
    private final List<WizardryParticleFeatureRenderer.PreparedGroup> groups = new ArrayList<>();
    private @Nullable GpuBufferSlice dynamicTransforms;

    @Override
    public void prepareGroup(
            @NonNull FeatureFrameContext context,
            @NonNull List<WizardryParticleFeatureRenderer.Submit> submits,
            boolean strictlyOrdered
    ) {
        if (!submits.isEmpty()) {
            StagedVertexBuffer stagedVertexBuffer = context.stagedVertexBuffer();
            Map<BufferSegment, StagedVertexBuffer.Draw> drawBySegment = new LinkedHashMap<>();
            Map<Identifier, TextureHandle> textures = new HashMap<>();
            for (WizardryParticleFeatureRenderer.Submit submit : submits) {
                WizardryParticleRenderState particles = submit.particles();
                if (!particles.isEmpty()) {
                    for (BufferSegment segment : particles.segments()) {
                        Layer layer = segment.layer();
                        if (layer.translucent() != submit.translucent()) {
                            continue;
                        }
                        for (int i = 0; i < segment.textureCount(); i++) {
                            Identifier textureId = segment.textureAt(i);
                            textures.computeIfAbsent(textureId, id -> context.textureManager().getTexture(id));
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
            this.groups.add(new PreparedGroup(drawBySegment, textures, translucent));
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
        WizardryParticleFeatureRenderer.PreparedGroup group = this.groups.get(groupIndex);
        renderPass.pushDebugGroup(() -> "Particles - " + (group.translucent ? "Translucent" : "Solid"));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", Objects.requireNonNull(this.dynamicTransforms));
        renderPass.setUniform("Sampler2", featureFrameContext.lightmap(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        drawLayers(featureFrameContext.stagedVertexBuffer(), group, renderPass, oitStage);
        renderPass.popDebugGroup();
    }

    private static void drawLayers(
            StagedVertexBuffer stagedBuffer,
            WizardryParticleFeatureRenderer.@NonNull PreparedGroup group,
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

            if (segment.textureIntervalCount() == 0) {
                drawSegmentRange(renderPass, segment, executeInfo, 0, executeInfo.indexCount(), globalFirstIndex, globalBaseVertex);
            } else {
                for (int intervalIdx = 0; intervalIdx < segment.textureIntervalCount(); intervalIdx++) {
                    int textureIndex = segment.textureIntervalTextureIndex(intervalIdx);
                    Identifier textureId = segment.textureAt(textureIndex);
                    TextureHandle texture = group.textures.get(textureId);
                    if (texture == null) {
                        continue;
                    }
                    renderPass.setUniform("Sampler0", texture.textureView(), texture.sampler());
                    int startVertex = segment.textureIntervalStart(intervalIdx);
                    int endVertex = segment.textureIntervalEnd(intervalIdx);

                    if (segment.hasPrimitiveRanges()) {
                        int primitiveCount = segment.textureIntervalPrimitiveCount(intervalIdx);
                        if (primitiveCount == 0) {
                            continue;
                        }
                        IntBuffer params = MemoryUtil.memAllocInt(primitiveCount * 3);
                        try {
                            segment.forEachPrimitiveInTextureInterval(intervalIdx, (firstIndex, indexCount) -> {
                                params.put(globalFirstIndex + firstIndex);
                                params.put(indexCount);
                                params.put(globalBaseVertex);
                            });
                            params.flip();
                            renderPass.multiDrawIndexed(params, 1, 0, primitiveCount);
                        } finally {
                            MemoryUtil.memFree(params);
                        }
                    } else {
                        renderPass.drawIndexed(
                                endVertex - startVertex,
                                1,
                                globalFirstIndex + startVertex,
                                globalBaseVertex,
                                0
                        );
                    }
                }
            }
        }
    }

    private static void drawSegmentRange(
            RenderPass renderPass,
            @NonNull BufferSegment segment,
            StagedVertexBuffer.ExecuteInfo executeInfo,
            int startVertex,
            int endVertex,
            int globalFirstIndex,
            int globalBaseVertex
    ) {
        if (segment.hasPrimitiveRanges()) {
            int primitiveCount = segment.primitiveCount();
            if (primitiveCount == 0) {
                return;
            }
            IntBuffer params = MemoryUtil.memAllocInt(primitiveCount * 3);
            try {
                segment.forEachPrimitive((firstIndex, indexCount) -> {
                    params.put(globalFirstIndex + firstIndex);
                    params.put(indexCount);
                    params.put(globalBaseVertex);
                });
                params.flip();
                renderPass.multiDrawIndexed(params, 1, 0, primitiveCount);
            } finally {
                MemoryUtil.memFree(params);
            }
        } else {
            renderPass.drawIndexed(
                    endVertex - startVertex,
                    1,
                    globalFirstIndex + startVertex,
                    globalBaseVertex,
                    0
            );
        }
    }

    @Override
    public void finishExecute(@NonNull FeatureFrameContext context) {
        this.groups.clear();
        this.dynamicTransforms = null;
    }

    private record PreparedGroup(
            Map<BufferSegment, StagedVertexBuffer.Draw> layers,
            Map<Identifier, TextureHandle> textures,
            boolean translucent
    ) {
    }

    public record Submit(
            WizardryParticleRenderState particles,
            boolean translucent
    ) implements SubmitNode {
        @Override
        public @NonNull FeatureRendererType<WizardryParticleFeatureRenderer.Submit> featureType() {
            return WizardryParticleFeatureRenderer.TYPE;
        }
    }
}