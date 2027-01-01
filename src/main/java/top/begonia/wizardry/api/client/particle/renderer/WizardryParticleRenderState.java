package top.begonia.wizardry.api.client.particle.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.joml.Quaternionf;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.extension.TextureConfig;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;

import java.util.ArrayList;
import java.util.List;

public class WizardryParticleRenderState implements ParticleGroupRenderState {

    private final List<BufferSegment> segments = new ArrayList<>();
    private int vertexCount = 0;

    @Override
    public void submit(@NonNull SubmitNodeCollector submitNodeCollector, @NonNull CameraRenderState cameraRenderState) {
        if (this.vertexCount > 0 && submitNodeCollector.order(0) instanceof SubmitNodeCollection submitNodeCollection) {
            submitNodeCollection.solid.submit(new WizardryParticleFeatureRenderer.Submit(this, false));
            submitNodeCollection.afterTerrain.submit(new WizardryParticleFeatureRenderer.Submit(this, true));
        }
    }

    @Override
    public void clear() {
        for (BufferSegment segment : this.segments) {
            segment.clear();
        }
        this.vertexCount = 0;
    }

    public List<BufferSegment> segments() {
        return this.segments;
    }

    public boolean isEmpty() {
        return this.vertexCount == 0;
    }

    public BufferSegment beginDefaultBufferSegment(@NonNull Layer layer) {
        for (BufferSegment segment : this.segments) {
            if (segment.layer().equals(layer)) {
                return segment;
            }
        }
        BufferSegment segment = new BufferSegment(layer, () -> this.vertexCount += 1, new TextureConfig(
                Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES),
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)
        ));
        this.segments.add(segment);
        return segment;
    }

    public void addQuad(
            @NonNull Layer layer,
            float x, float y, float z,
            float u0, float u1, float v0, float v1,
            float size, Quaternionf rotation,
            int color, int lightCoords
    ) {
        if (layer.primitiveTopology() != PrimitiveTopology.QUADS) {
            throw new IllegalArgumentException(
                    "Layer " + layer + " does not support QUADS primitive topology"
            );
        }
        BufferSegment segment = this.beginDefaultBufferSegment(layer);
        this.addQuadVertices(segment, rotation, x, y, z, u0, u1, v0, v1, size, color, lightCoords);
    }

    private void addQuadVertices(
            @NonNull BufferSegment segment,
            Quaternionf rotation,
            float x, float y, float z,
            float u0, float u1, float v0, float v1,
            float size,
            int color,
            int lightCoords
    ) {
        segment.addVertexTransformed(x, y, z, 1.0F, -1.0F, size, rotation, u1, v1, color, lightCoords);
        segment.addVertexTransformed(x, y, z, 1.0F, 1.0F, size, rotation, u1, v0, color, lightCoords);
        segment.addVertexTransformed(x, y, z, -1.0F, 1.0F, size, rotation, u0, v0, color, lightCoords);
        segment.addVertexTransformed(x, y, z, -1.0F, -1.0F, size, rotation, u0, v1, color, lightCoords);
    }
}