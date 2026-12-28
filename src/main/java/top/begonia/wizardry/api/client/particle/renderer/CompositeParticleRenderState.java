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

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class CompositeParticleRenderState implements ParticleGroupRenderState {
    public static final int INITIAL_PARTICLE_CAPACITY = 1024;
    private final Map<Layer, AbstractVertexAttributeBuffer> buffers = new HashMap<>();
    private int primitiveCount;

    @Override
    public void submit(@NonNull SubmitNodeCollector submitNodeCollector, @NonNull CameraRenderState cameraRenderState) {
        if (this.primitiveCount > 0 && submitNodeCollector.order(0) instanceof SubmitNodeCollection submitNodeCollection) {
            submitNodeCollection.solid.submit(new CompositeParticleFeatureRenderer.Submit(this, false));
            submitNodeCollection.afterTerrain.submit(new CompositeParticleFeatureRenderer.Submit(this, true));
        }
    }

    @Override
    public void clear() {
        this.buffers.values().forEach(AbstractVertexAttributeBuffer::clear);
        this.primitiveCount = 0;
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

        AbstractVertexAttributeBuffer buffer = this.buffers.computeIfAbsent(
                layer,
                tempLayer -> new VertexAttributeBuffer(tempLayer.primitiveTopology(), INITIAL_PARTICLE_CAPACITY)
        );

        if (!(buffer instanceof VertexAttributeBuffer vertexAttributeBuffer)) {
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
        if (layer.primitiveTopology() != PrimitiveTopology.TRIANGLE_STRIP) {
            throw new IllegalArgumentException(
                    "Layer " + layer + " does not support TRIANGLE_STRIP primitive topology"
            );
        }
        AbstractVertexAttributeBuffer buffer = this.buffers.computeIfAbsent(
                layer,
                tempLayer -> new NoTexVertexAttributeBuffer(tempLayer.primitiveTopology(), INITIAL_PARTICLE_CAPACITY)
        );
        if (!(buffer instanceof NoTexVertexAttributeBuffer noTexVertexAttributeBuffer)) {
            throw new IllegalArgumentException(
                    "Layer " + layer + " does not use VertexAttributeBuffer"
            );
        }
        noTexVertexAttributeBuffer.addVertex(x0, y0, z0).setVertexColor(color).setLight(lightCoords);
        noTexVertexAttributeBuffer.addVertex(x1, y1, z1).setVertexColor(color).setLight(lightCoords);
        noTexVertexAttributeBuffer.addVertex(x2, y2, z2).setVertexColor(color).setLight(lightCoords);
        this.primitiveCount += 1;
        return new NoTexTriangleStripBuilder(noTexVertexAttributeBuffer, this);
    }

    public boolean isEmpty() {
        return this.primitiveCount == 0;
    }

    public void buildLayer(Layer layer, VertexConsumer bufferBuilder) {
        AbstractVertexAttributeBuffer data = this.buffers.get(layer);
        if (data != null) {
            data.forEachVertex(bufferBuilder);
        }
    }

    public Set<Layer> layers() {
        return this.buffers.keySet();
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
