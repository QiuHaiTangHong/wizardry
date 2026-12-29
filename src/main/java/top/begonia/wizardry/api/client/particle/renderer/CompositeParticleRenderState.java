package top.begonia.wizardry.api.client.particle.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import org.joml.Quaternionf;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.renderer.buffer.BufferSegment;
import top.begonia.wizardry.api.client.particle.renderer.buffer.IVertexDataBuffer;
import top.begonia.wizardry.api.client.particle.renderer.buffer.NoTexVertexAttributeBuffer;
import top.begonia.wizardry.api.client.particle.renderer.buffer.VertexAttributeBuffer;
import top.begonia.wizardry.api.client.renderer.WizardryVertexFormat;

import java.util.*;

public class CompositeParticleRenderState implements ParticleGroupRenderState {
    public static final int INITIAL_PARTICLE_CAPACITY = 512;

    private final Map<Layer, List<BufferSegment>> buffers = new HashMap<>();
    private int vertexCount = 0;

    @Override
    public void submit(@NonNull SubmitNodeCollector submitNodeCollector, @NonNull CameraRenderState cameraRenderState) {
        if (this.vertexCount > 0 && submitNodeCollector.order(0) instanceof SubmitNodeCollection submitNodeCollection) {
            submitNodeCollection.solid.submit(new CompositeParticleFeatureRenderer.Submit(this, false));
            submitNodeCollection.afterTerrain.submit(new CompositeParticleFeatureRenderer.Submit(this, true));
        }
    }

    @Override
    public void clear() {
        for (List<BufferSegment> segments : this.buffers.values()) {
            segments.removeIf(segment -> {
                if (segment.reusable()) {
                    segment.clear();
                    return false;
                }
                return true;
            });
        }
        this.vertexCount = 0;
    }

    public Set<Layer> layers() {
        return this.buffers.keySet();
    }

    public Map<Layer, List<BufferSegment>> segmentsByLayer() {
        return this.buffers;
    }

    public boolean isEmpty() {
        return this.vertexCount == 0;
    }

    private @NonNull BufferSegment newBufferSegment(@NonNull Layer layer, int capacity, boolean reusable) {
        return new BufferSegment(layer, this.createBuffer(layer, capacity), () -> this.vertexCount += 1, reusable);
    }

    private @NonNull IVertexDataBuffer createBuffer(@NonNull Layer layer, int capacity) {
        if (layer.vertexFormat() == WizardryVertexFormat.NO_TEX_PARTICLE) {
            return new NoTexVertexAttributeBuffer(layer.primitiveTopology(), capacity);
        } else if (layer.vertexFormat() == DefaultVertexFormat.PARTICLE) {
            return new VertexAttributeBuffer(layer.primitiveTopology(), capacity);
        } else {
            throw new IllegalArgumentException(
                    "Unsupported particle vertex format: " + layer.vertexFormat()
                            + " (layer=" + layer + ")"
            );
        }
    }

    public BufferSegment beginDefaultBufferSegment(@NonNull Layer layer) {
        List<BufferSegment> bufferSegments = this.buffers.computeIfAbsent(layer, ignored -> new ArrayList<>());
        BufferSegment segment;
        if (bufferSegments.isEmpty()) {
            segment = this.newBufferSegment(layer, INITIAL_PARTICLE_CAPACITY, true);
            bufferSegments.add(segment);
        } else {
            segment = bufferSegments.getFirst();
        }
        return segment;
    }

    public BufferSegment beginSmallBufferSegment(@NonNull Layer layer, int capacity) {
        List<BufferSegment> bufferSegments = this.buffers.computeIfAbsent(layer, ignored -> new ArrayList<>());
        BufferSegment segment = this.newBufferSegment(layer, capacity, false);
        bufferSegments.add(segment);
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