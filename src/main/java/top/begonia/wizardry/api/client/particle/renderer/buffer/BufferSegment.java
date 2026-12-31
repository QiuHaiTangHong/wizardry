package top.begonia.wizardry.api.client.particle.renderer.buffer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.Layer;

public final class BufferSegment {
    private static final int INITIAL_PARTICLE_CAPACITY = 512;

    private final Layer layer;
    private final IVertexDataBuffer buffer;
    private final Runnable onVertexAdded;
    /**
     * 每条连续图元的 (firstIndex, indexCount)；非 connected 拓扑为空
     */
    private final IntList primitiveFirstIndices = new IntArrayList();
    private final IntList primitiveIndexCounts = new IntArrayList();
    private int currentPrimitiveStart = -1;

    public BufferSegment(
            @NonNull Layer layer,
            @NonNull Runnable onVertexAdded
    ) {
        this.layer = layer;
        if (layer.vertexFormat() == Layer.NO_TEX_PARTICLE) {
            this.buffer = new NoTexVertexAttributeBuffer(layer.primitiveTopology(), INITIAL_PARTICLE_CAPACITY);
        } else if (layer.vertexFormat() == DefaultVertexFormat.PARTICLE) {
            this.buffer = new VertexAttributeBuffer(layer.primitiveTopology(), INITIAL_PARTICLE_CAPACITY);
        } else {
            throw new IllegalArgumentException(
                    "Unsupported particle vertex format: " + layer.vertexFormat()
                            + " (layer=" + layer + ")"
            );
        }
        this.onVertexAdded = onVertexAdded;
    }

    public Layer layer() {
        return this.layer;
    }

    public IVertexDataBuffer buffer() {
        return this.buffer;
    }

    @ApiStatus.Internal
    public int vertexCount() {
        return this.buffer.vertexCount();
    }

    public void clear() {
        this.buffer.clear();
        this.primitiveFirstIndices.clear();
        this.primitiveIndexCounts.clear();
        this.currentPrimitiveStart = -1;
    }

    @Override
    public int hashCode() {
        return 31 * this.layer.hashCode() + System.identityHashCode(this.buffer);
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

    public void build(@NonNull VertexConsumer bufferBuilder) {
        this.buffer.forEachVertex(bufferBuilder);
    }

    public void beginPrimitive() {
        if (!this.layer.primitiveTopology().connectedPrimitives) {
            return;
        }
        this.currentPrimitiveStart = this.buffer.vertexCount();
    }

    public void endPrimitive() {
        if (!this.layer.primitiveTopology().connectedPrimitives) {
            return;
        }
        if (this.currentPrimitiveStart < 0) {
            throw new IllegalStateException("endPrimitive() called without beginPrimitive()");
        }
        int vertexCount = this.buffer.vertexCount();
        int primitiveVertexCount = vertexCount - this.currentPrimitiveStart;
        if (primitiveVertexCount > 0) {
            this.primitiveFirstIndices.add(this.currentPrimitiveStart);
            this.primitiveIndexCounts.add(primitiveVertexCount);
        }
        this.currentPrimitiveStart = -1;
    }

    public int primitiveCount() {
        return this.primitiveIndexCounts.size();
    }

    public boolean hasPrimitiveRanges() {
        return !this.primitiveIndexCounts.isEmpty();
    }

    public void forEachPrimitive(@NonNull PrimitiveConsumer consumer) {
        int count = this.primitiveIndexCounts.size();
        for (int i = 0; i < count; i++) {
            consumer.accept(this.primitiveFirstIndices.getInt(i), this.primitiveIndexCounts.getInt(i));
        }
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

    @FunctionalInterface
    public interface PrimitiveConsumer {
        void accept(int firstIndex, int indexCount);
    }
}