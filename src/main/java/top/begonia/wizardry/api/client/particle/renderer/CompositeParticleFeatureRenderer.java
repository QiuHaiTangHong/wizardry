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
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;

import java.util.*;

public class CompositeParticleFeatureRenderer implements FeatureRenderer<CompositeParticleFeatureRenderer.Submit> {
    public static final FeatureRendererType<CompositeParticleFeatureRenderer.Submit> TYPE = FeatureRendererType.create("MultipleQuadParticle");
    private final List<CompositeParticleFeatureRenderer.PreparedGroup> groups = new ArrayList<>();
    private @Nullable GpuBufferSlice dynamicTransforms;

    @Override
    public void prepareGroup(
            @NonNull FeatureFrameContext context,
            @NonNull List<CompositeParticleFeatureRenderer.Submit> submits,
            boolean strictlyOrdered) {
        if (!submits.isEmpty()) {
            StagedVertexBuffer stagedVertexBuffer = context.stagedVertexBuffer();
            Map<BufferSegment, StagedVertexBuffer.Draw> drawBySegment = new LinkedHashMap<>();
            Map<Layer, TextureHandle> textures = new IdentityHashMap<>();
            for (CompositeParticleFeatureRenderer.Submit submit : submits) {
                CompositeParticleRenderState particles = submit.particles();
                if (!particles.isEmpty()) {
                    for (Map.Entry<Layer, List<BufferSegment>> entry : particles.segmentsByLayer().entrySet()) {
                        Layer layer = entry.getKey();
                        if (layer.translucent() != submit.translucent()) {
                            continue;
                        }
                        Optional<Identifier> textureAtlasOptional = layer.textureAtlasLocation();
                        textureAtlasOptional.ifPresent(identifier -> textures.put(layer, context.textureManager().getTexture(identifier)));
                        for (BufferSegment bufferSegment : entry.getValue()) {
                            StagedVertexBuffer.Draw draw = drawBySegment.computeIfAbsent(
                                    bufferSegment,
                                    ignored -> stagedVertexBuffer.appendDraw(
                                            layer.vertexFormat(),
                                            layer.primitiveTopology(),
                                            null
                                    )
                            );
                            bufferSegment.build(stagedVertexBuffer.getVertexBuilder(draw));
                            stagedVertexBuffer.requestIndexCount(draw);
                        }
                    }
                }
            }
            boolean translucent = submits.getFirst().translucent();
            this.groups.add(new CompositeParticleFeatureRenderer.PreparedGroup(drawBySegment, textures, translucent));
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
        CompositeParticleFeatureRenderer.PreparedGroup group = this.groups.get(groupIndex);
        renderPass.pushDebugGroup(() -> "Particles - " + (group.translucent ? "Translucent" : "Solid"));
        RenderSystem.bindDefaultUniforms(renderPass);
        renderPass.setUniform("DynamicTransforms", Objects.requireNonNull(this.dynamicTransforms));
        renderPass.setUniform("Sampler2", featureFrameContext.lightmap(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
        drawLayers(featureFrameContext.stagedVertexBuffer(), group, renderPass, oitStage);
        renderPass.popDebugGroup();
    }

    private static void drawLayers(
            StagedVertexBuffer stagedBuffer,
            CompositeParticleFeatureRenderer.@NonNull PreparedGroup group,
            RenderPass renderPass,
            @Nullable OitStage oitStage
    ) {
        int drawCount = 0;
        for (Map.Entry<BufferSegment, StagedVertexBuffer.Draw> entry : group.layers.entrySet()) {
            BufferSegment key = entry.getKey();
            Layer layer = key.layer();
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
            if (layer.textureAtlasLocation().isPresent()) {
                TextureHandle texture = group.textures.get(layer);
                renderPass.setUniform("Sampler0", texture.textureView(), texture.sampler());
            }
            renderPass.drawIndexed(executeInfo.indexCount(), 1, executeInfo.firstIndex(), executeInfo.baseVertex(), 0);
            drawCount++;
        }
        if (drawCount > 0) {
            Wizardry.LOGGER.debug(
                    "CompositeParticleFeatureRenderer executed {} draws (translucent={})",
                    drawCount, group.translucent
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
            Map<Layer, TextureHandle> textures,
            boolean translucent
    ) {
    }

    public record Submit(
            CompositeParticleRenderState particles,
            boolean translucent
    ) implements SubmitNode {
        @Override
        public @NonNull FeatureRendererType<CompositeParticleFeatureRenderer.Submit> featureType() {
            return CompositeParticleFeatureRenderer.TYPE;
        }
    }
}