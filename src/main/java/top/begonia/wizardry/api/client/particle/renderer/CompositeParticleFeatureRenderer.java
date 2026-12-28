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
import top.begonia.wizardry.api.client.particle.extension.Layer;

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
            Map<SubDrawKey, StagedVertexBuffer.Draw> drawByKey = new LinkedHashMap<>();
            Map<Layer, TextureHandle> textures = new IdentityHashMap<>();

            for (CompositeParticleFeatureRenderer.Submit submit : submits) {
                CompositeParticleRenderState particles = submit.particles();
                if (!particles.isEmpty()) {
                    for (Map.Entry<Layer, List<CompositeParticleRenderState.Segment>> entry : particles.segmentsByLayer().entrySet()) {
                        Layer layer = entry.getKey();
                        if (layer.translucent() != submit.translucent()) {
                            continue;
                        }

                        Optional<Identifier> textureAtlasOptional = layer.textureAtlasLocation();
                        textureAtlasOptional.ifPresent(identifier -> textures.put(layer, context.textureManager().getTexture(identifier)));

                        for (CompositeParticleRenderState.Segment segment : entry.getValue()) {
                            SubDrawKey key = new SubDrawKey(layer, segment.id());
                            StagedVertexBuffer.Draw draw = drawByKey.computeIfAbsent(
                                    key,
                                    ignored -> stagedVertexBuffer.appendDraw(
                                            layer.vertexFormat(),
                                            layer.primitiveTopology(),
                                            null
                                    )
                            );
                            particles.buildSegment(layer, segment.id(), stagedVertexBuffer.getVertexBuilder(draw));
                            stagedVertexBuffer.requestIndexCount(draw);
                        }
                    }
                }
            }

            boolean translucent = submits.getFirst().translucent();
            this.groups.add(new CompositeParticleFeatureRenderer.PreparedGroup(drawByKey, textures, translucent));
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
        for (Map.Entry<SubDrawKey, StagedVertexBuffer.Draw> entry : group.layers.entrySet()) {
            SubDrawKey key = entry.getKey();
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
        }
    }

    @Override
    public void finishExecute(@NonNull FeatureFrameContext context) {
        this.groups.clear();
        this.dynamicTransforms = null;
    }

    private record SubDrawKey(Layer layer, int segmentId) {
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (!(obj instanceof SubDrawKey(Layer layer1, int id))) {
                return false;
            }
            return this.segmentId == id && this.layer == layer1;
        }

        @Override
        public int hashCode() {
            return 31 * System.identityHashCode(this.layer) + this.segmentId;
        }
    }

    private record PreparedGroup(
            Map<SubDrawKey, StagedVertexBuffer.Draw> layers,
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