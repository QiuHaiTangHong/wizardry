package top.begonia.wizardry.api.client.particle.renderer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;
import top.begonia.wizardry.api.client.particle.renderer.buffer.AbstractVertexAttributeBuffer;
import top.begonia.wizardry.api.client.particle.renderer.buffer.NoTexVertexAttributeBuffer;
import top.begonia.wizardry.api.client.particle.renderer.buffer.VertexAttributeBuffer;

import java.util.*;

public class CompositeParticleRenderState implements ParticleGroupRenderState {
    public static final int INITIAL_PARTICLE_CAPACITY = 1024;
    private static final int DEFAULT_SEGMENT = 0;

    private final Map<Layer, List<Segment>> buffers = new LinkedHashMap<>();
    private int primitiveCount;
    private int nextSegmentId = 1;

    public static final class Segment {
        private final int id;
        private final AbstractVertexAttributeBuffer buffer;

        Segment(int id, AbstractVertexAttributeBuffer buffer) {
            this.id = id;
            this.buffer = buffer;
        }

        public int id() {
            return this.id;
        }

        public AbstractVertexAttributeBuffer buffer() {
            return this.buffer;
        }
    }

    @Override
    public void submit(@NonNull SubmitNodeCollector submitNodeCollector, @NonNull CameraRenderState cameraRenderState) {
        if (this.primitiveCount > 0 && submitNodeCollector.order(0) instanceof SubmitNodeCollection submitNodeCollection) {
            submitNodeCollection.solid.submit(new CompositeParticleFeatureRenderer.Submit(this, false));
            submitNodeCollection.afterTerrain.submit(new CompositeParticleFeatureRenderer.Submit(this, true));
        }
    }

    @Override
    public void clear() {
        for (List<Segment> segments : this.buffers.values()) {
            for (Segment segment : segments) {
                segment.buffer.clear();
            }
        }
        this.primitiveCount = 0;
        this.nextSegmentId = 1;
    }

    public int beginSegment(@NonNull Layer layer) {
        int id = this.nextSegmentId++;
        this.getOrCreateSegment(layer, id);
        return id;
    }

    private Segment getOrCreateSegment(@NonNull Layer layer, int segmentId) {
        List<Segment> segments = this.buffers.computeIfAbsent(layer, ignored -> new ArrayList<>());
        for (Segment segment : segments) {
            if (segment.id == segmentId) {
                return segment;
            }
        }

        AbstractVertexAttributeBuffer buffer = this.createBuffer(layer);
        Segment segment = new Segment(segmentId, buffer);
        segments.add(segment);
        return segment;
    }

    private AbstractVertexAttributeBuffer createBuffer(@NonNull Layer layer) {
        if (layer.vertexFormat() == top.begonia.wizardry.api.client.renderer.WizardryVertexFormat.NO_TEX_PARTICLE) {
            return new NoTexVertexAttributeBuffer(layer.primitiveTopology(), INITIAL_PARTICLE_CAPACITY);
        }
        return new VertexAttributeBuffer(layer.primitiveTopology(), INITIAL_PARTICLE_CAPACITY);
    }

    public void addQuad(
            @NonNull Layer layer,
            float x, float y, float z,
            float u0, float u1, float v0, float v1,
            float size, Quaternionf rotation,
            int color, int lightCoords
    ) {
        this.addQuad(layer, DEFAULT_SEGMENT, x, y, z, u0, u1, v0, v1, size, rotation, color, lightCoords);
    }

    public void addQuad(
            @NonNull Layer layer,
            int segmentId,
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

        Segment segment = this.getOrCreateSegment(layer, segmentId);
        if (!(segment.buffer instanceof VertexAttributeBuffer vertexAttributeBuffer)) {
            throw new IllegalArgumentException(
                    "Layer " + layer + " does not use VertexAttributeBuffer"
            );
        }

        CompositeParticleRenderState.addQuadVertex(vertexAttributeBuffer, rotation, x, y, z, 1.0F, -1.0F, size, u1, v1, color, lightCoords);
        CompositeParticleRenderState.addQuadVertex(vertexAttributeBuffer, rotation, x, y, z, 1.0F, 1.0F, size, u1, v0, color, lightCoords);
        CompositeParticleRenderState.addQuadVertex(vertexAttributeBuffer, rotation, x, y, z, -1.0F, 1.0F, size, u0, v0, color, lightCoords);
        CompositeParticleRenderState.addQuadVertex(vertexAttributeBuffer, rotation, x, y, z, -1.0F, -1.0F, size, u0, v1, color, lightCoords);

        this.primitiveCount += 1;
    }

    private static void addQuadVertex(
            @NonNull VertexAttributeBuffer buffer,
            Quaternionf rotation,
            float x, float y, float z,
            float nx, float ny,
            float scale,
            float u, float v,
            int color,
            int lightCoords
    ) {
        Vector3f scratch = new Vector3f(nx, ny, 0.0F)
                .rotate(rotation)
                .mul(scale)
                .add(x, y, z);
        buffer.addVertex(scratch.x(), scratch.y(), scratch.z())
                .setUv(u, v)
                .setVertexColor(color)
                .setLight(lightCoords);
    }

    public NoTexTriangleStripBuilder addNoTexTriangleStrip(
            @NonNull Layer layer,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            int color,
            int lightCoords
    ) {
        return this.addNoTexTriangleStrip(layer, DEFAULT_SEGMENT, x0, y0, z0, x1, y1, z1, x2, y2, z2, color, lightCoords);
    }

    public NoTexTriangleStripBuilder addNoTexTriangleStrip(
            @NonNull Layer layer,
            int segmentId,
            float x0, float y0, float z0,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            int color,
            int lightCoords
    ) {
        if (layer.primitiveTopology() != PrimitiveTopology.TRIANGLE_STRIP) {
            throw new IllegalArgumentException(
                    "Layer " + layer + " does not support TRIANGLE_STRIP primitive topology"
            );
        }

        Segment segment = this.getOrCreateSegment(layer, segmentId);
        if (!(segment.buffer instanceof NoTexVertexAttributeBuffer noTexVertexAttributeBuffer)) {
            throw new IllegalArgumentException(
                    "Layer " + layer + " does not use NoTexVertexAttributeBuffer"
            );
        }

        noTexVertexAttributeBuffer.addVertex(x0, y0, z0).setVertexColor(color).setLight(lightCoords);
        noTexVertexAttributeBuffer.addVertex(x1, y1, z1).setVertexColor(color).setLight(lightCoords);
        noTexVertexAttributeBuffer.addVertex(x2, y2, z2).setVertexColor(color).setLight(lightCoords);
        this.primitiveCount += 1;
        return new NoTexTriangleStripBuilder(noTexVertexAttributeBuffer, this);
    }

    public NoTexTriangleStripBuilder addNoTexTriangleStrip(
            @NonNull Layer layer,
            @NonNull Vec3 vertex0,
            @NonNull Vec3 vertex1,
            @NonNull Vec3 vertex2,
            int color,
            int lightCoords
    ) {
        return this.addNoTexTriangleStrip(
                layer,
                (float) vertex0.x, (float) vertex0.y, (float) vertex0.z,
                (float) vertex1.x, (float) vertex1.y, (float) vertex1.z,
                (float) vertex2.x, (float) vertex2.y, (float) vertex2.z,
                color, lightCoords
        );
    }

    public boolean isEmpty() {
        return this.primitiveCount == 0;
    }

    public void buildLayer(Layer layer, VertexConsumer bufferBuilder) {
        List<Segment> segments = this.buffers.get(layer);
        if (segments != null) {
            for (Segment segment : segments) {
                segment.buffer.forEachVertex(bufferBuilder);
            }
        }
    }

    public void buildSegment(Layer layer, int segmentId, VertexConsumer bufferBuilder) {
        List<Segment> segments = this.buffers.get(layer);
        if (segments != null) {
            for (Segment segment : segments) {
                if (segment.id == segmentId) {
                    segment.buffer.forEachVertex(bufferBuilder);
                    return;
                }
            }
        }
    }

    public Set<Layer> layers() {
        return this.buffers.keySet();
    }

    public Map<Layer, List<Segment>> segmentsByLayer() {
        return this.buffers;
    }

    public static class NoTexTriangleStripBuilder {
        private final NoTexVertexAttributeBuffer vertexAttributeBuffer;
        private final CompositeParticleRenderState state;

        public NoTexTriangleStripBuilder(
                @NonNull NoTexVertexAttributeBuffer vertexAttributeBuffer,
                @NonNull CompositeParticleRenderState state
        ) {
            this.vertexAttributeBuffer = vertexAttributeBuffer;
            this.state = state;
        }

        public NoTexTriangleStripBuilder addNoTexVertexAttribute(
                float x, float y, float z,
                int color,
                int lightCoords
        ) {
            this.vertexAttributeBuffer.addVertex(x, y, z)
                    .setVertexColor(color)
                    .setLight(lightCoords);
            this.state.primitiveCount += 1;
            return this;
        }

        public NoTexTriangleStripBuilder addNoTexVertexAttribute(
                @NonNull Vec3 vertex,
                int color,
                int lightCoords
        ) {
            return this.addNoTexVertexAttribute(
                    (float) vertex.x,
                    (float) vertex.y,
                    (float) vertex.z,
                    color,
                    lightCoords
            );
        }
    }
}