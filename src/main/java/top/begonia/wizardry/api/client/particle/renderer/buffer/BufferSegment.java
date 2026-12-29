package top.begonia.wizardry.api.client.particle.renderer.buffer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;

public final class BufferSegment {

    private final Layer layer;
    private final IVertexDataBuffer buffer;
    private final Runnable onVertexAdded;
    private final boolean reusable;

    public BufferSegment(
            @NonNull Layer layer,
            @NonNull IVertexDataBuffer buffer,
            @NonNull Runnable onVertexAdded,
            boolean reusable
    ) {
        this.layer = layer;
        this.buffer = buffer;
        this.onVertexAdded = onVertexAdded;
        this.reusable = reusable;
    }

    public Layer layer() {
        return this.layer;
    }

    public IVertexDataBuffer buffer() {
        return this.buffer;
    }

    public int vertexCount() {
        return this.buffer.vertexCount();
    }

    public void clear() {
        this.buffer.clear();
    }

    public boolean reusable() {
        return this.reusable;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BufferSegment other)) {
            return false;
        }
        return this.layer.equals(other.layer) && this.buffer == other.buffer;
    }

    @Override
    public int hashCode() {
        return 31 * this.layer.hashCode() + System.identityHashCode(this.buffer);
    }

    public void build(@NonNull VertexConsumer bufferBuilder) {
        this.buffer.forEachVertex(bufferBuilder);
    }

    public void addVertex(
            float x, float y, float z,
            float u, float v,
            int color,
            int lightCoords
    ) {
        if (this.buffer instanceof VertexAttributeBuffer texBuffer) {
            texBuffer.add(b -> b.vertex(x, y, z).uv(u, v).color(color).light(lightCoords));
        } else if (this.buffer instanceof NoTexVertexAttributeBuffer noTexBuffer) {
            noTexBuffer.add(b -> b.vertex(x, y, z).color(color).light(lightCoords));
        } else {
            throw new IllegalArgumentException(
                    "Layer " + this.layer + " does not use a known buffer type"
            );
        }
        this.onVertexAdded.run();
    }

    public void addVertexTransformed(
            float x, float y, float z,
            float nx, float ny,
            float scale,
            Quaternionf rotation,
            float u, float v,
            int color,
            int lightCoords
    ) {
        Vector3f p = new Vector3f(nx, ny, 0.0F)
                .rotate(rotation)
                .mul(scale)
                .add(x, y, z);
        this.addVertex(p.x(), p.y(), p.z(), u, v, color, lightCoords);
    }
}
