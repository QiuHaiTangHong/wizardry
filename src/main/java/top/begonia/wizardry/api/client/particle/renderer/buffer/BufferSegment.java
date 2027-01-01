package top.begonia.wizardry.api.client.particle.renderer.buffer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import top.begonia.wizardry.api.client.particle.extension.Layer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BufferSegment {
    private static final int INITIAL_PARTICLE_CAPACITY = 512;

    /**
     * 粒子图集位置标识（默认纹理）。
     */
    public static final Identifier LOCATION_PARTICLES = Identifier.withDefaultNamespace("textures/atlas/particles.png");

    private final Layer layer;
    private final IVertexDataBuffer buffer;
    private final Runnable onVertexAdded;

    /**
     * 是否为有纹理 buffer（VertexAttributeBuffer）。
     * 有纹理 buffer 时，addVertex 传 null 纹理会用 LOCATION_PARTICLES 作为默认纹理。
     */
    private final boolean textured;

    /**
     * 纹理去重表
     */
    private final List<Identifier> textures = new ArrayList<>();
    private final Map<Identifier, Integer> textureIndexByLocation = new HashMap<>();

    /**
     * 纹理区间：textureIndex / startVertex / endVertex / firstPrimitiveIndex / primitiveCount
     */
    private final IntList textureIntervalIndices = new IntArrayList();
    private final IntList textureIntervalStarts = new IntArrayList();
    private final IntList textureIntervalEnds = new IntArrayList();
    private final IntList textureIntervalFirstPrimitives = new IntArrayList();
    private final IntList textureIntervalPrimitiveCounts = new IntArrayList();

    /**
     * 图元索引区间：firstIndex / indexCount（位于某个纹理区间内部）
     */
    private final IntList primitiveFirstIndices = new IntArrayList();
    private final IntList primitiveIndexCounts = new IntArrayList();

    private int currentPrimitiveStart = -1;
    private int currentTextureInterval = -1;
    private int currentTextureIntervalPrimitiveCount = 0;

    public BufferSegment(
            @NonNull Layer layer,
            @NonNull Runnable onVertexAdded
    ) {
        this.layer = layer;
        if (layer.vertexFormat() == Layer.NO_TEX_PARTICLE) {
            this.buffer = new NoTexVertexAttributeBuffer(layer.primitiveTopology(), INITIAL_PARTICLE_CAPACITY);
            this.textured = false;
        } else if (layer.vertexFormat() == DefaultVertexFormat.PARTICLE) {
            this.buffer = new VertexAttributeBuffer(layer.primitiveTopology(), INITIAL_PARTICLE_CAPACITY);
            this.textured = true;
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
        this.textures.clear();
        this.textureIndexByLocation.clear();
        this.textureIntervalIndices.clear();
        this.textureIntervalStarts.clear();
        this.textureIntervalEnds.clear();
        this.textureIntervalFirstPrimitives.clear();
        this.textureIntervalPrimitiveCounts.clear();
        this.primitiveFirstIndices.clear();
        this.primitiveIndexCounts.clear();
        this.currentPrimitiveStart = -1;
        this.currentTextureInterval = -1;
        this.currentTextureIntervalPrimitiveCount = 0;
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

    // ------------------------------------------------------------------
    // 图元索引区间（connectedPrimitives）
    // ------------------------------------------------------------------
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
            int primIndex = this.primitiveFirstIndices.size();
            this.primitiveFirstIndices.add(this.currentPrimitiveStart);
            this.primitiveIndexCounts.add(primitiveVertexCount);

            if (this.currentTextureInterval >= 0) {
                if (this.currentTextureIntervalPrimitiveCount == 0) {
                    this.textureIntervalFirstPrimitives.set(this.currentTextureInterval, primIndex);
                }
                this.currentTextureIntervalPrimitiveCount++;
                this.textureIntervalPrimitiveCounts.set(
                        this.currentTextureInterval, this.currentTextureIntervalPrimitiveCount);
            }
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

    public void forEachPrimitiveInTextureInterval(int textureIntervalIndex, @NonNull PrimitiveConsumer consumer) {
        int first = this.textureIntervalFirstPrimitives.getInt(textureIntervalIndex);
        int count = this.textureIntervalPrimitiveCounts.getInt(textureIntervalIndex);
        for (int i = 0; i < count; i++) {
            int idx = first + i;
            consumer.accept(this.primitiveFirstIndices.getInt(idx), this.primitiveIndexCounts.getInt(idx));
        }
    }

    // ------------------------------------------------------------------
    // 纹理去重 + 纹理区间
    // ------------------------------------------------------------------

    private int getOrCreateTextureIndex(@Nullable Identifier texture) {
        if (texture == null) {
            return -1;
        }
        Integer existing = this.textureIndexByLocation.get(texture);
        if (existing != null) {
            return existing;
        }
        int index = this.textures.size();
        this.textures.add(texture);
        this.textureIndexByLocation.put(texture, index);
        return index;
    }

    private void recordTextureInterval(int textureIndex, int vertexIndex) {
        if (textureIndex < 0) {
            return;
        }
        int count = this.textureIntervalIndices.size();
        if (count > 0) {
            int lastIndex = this.textureIntervalIndices.getInt(count - 1);
            int lastEnd = this.textureIntervalEnds.getInt(count - 1);
            if (lastIndex == textureIndex && lastEnd == vertexIndex) {
                this.textureIntervalEnds.set(count - 1, vertexIndex + 1);
                this.currentTextureInterval = count - 1;
                return;
            }
        }
        int newInterval = this.textureIntervalIndices.size();
        this.textureIntervalIndices.add(textureIndex);
        this.textureIntervalStarts.add(vertexIndex);
        this.textureIntervalEnds.add(vertexIndex + 1);
        this.textureIntervalFirstPrimitives.add(this.primitiveFirstIndices.size());
        this.textureIntervalPrimitiveCounts.add(0);
        this.currentTextureInterval = newInterval;
        this.currentTextureIntervalPrimitiveCount = 0;
    }

    public int textureCount() {
        return this.textures.size();
    }

    public Identifier textureAt(int i) {
        return this.textures.get(i);
    }

    public int textureIntervalCount() {
        return this.textureIntervalIndices.size();
    }

    public int textureIntervalTextureIndex(int i) {
        return this.textureIntervalIndices.getInt(i);
    }

    public int textureIntervalStart(int i) {
        return this.textureIntervalStarts.getInt(i);
    }

    public int textureIntervalEnd(int i) {
        return this.textureIntervalEnds.getInt(i);
    }

    public int textureIntervalFirstPrimitive(int i) {
        return this.textureIntervalFirstPrimitives.getInt(i);
    }

    public int textureIntervalPrimitiveCount(int i) {
        return this.textureIntervalPrimitiveCounts.getInt(i);
    }

    public void forEachTextureInterval(@NonNull TextureIntervalConsumer consumer) {
        int count = this.textureIntervalIndices.size();
        for (int i = 0; i < count; i++) {
            consumer.accept(
                    this.textureIntervalIndices.getInt(i),
                    this.textureIntervalStarts.getInt(i),
                    this.textureIntervalEnds.getInt(i),
                    i
            );
        }
    }

    // ------------------------------------------------------------------
    // 顶点写入
    // ------------------------------------------------------------------

    public void addVertex(
            float x, float y, float z,
            float u, float v,
            int color,
            int lightCoords
    ) {
        this.addVertex(null, x, y, z, u, v, color, lightCoords);
    }

    public void addVertex(
            @Nullable Identifier texture,
            float x, float y, float z,
            float u, float v,
            int color,
            int lightCoords
    ) {
        int vertexIndex = this.buffer.vertexCount();
        if (this.buffer instanceof VertexAttributeBuffer texBuffer) {
            texBuffer.add(b -> b.vertex(x, y, z).uv(u, v).color(color).light(lightCoords));
        } else if (this.buffer instanceof NoTexVertexAttributeBuffer noTexBuffer) {
            noTexBuffer.add(b -> b.vertex(x, y, z).color(color).light(lightCoords));
        } else {
            throw new IllegalArgumentException(
                    "Layer " + this.layer + " does not use a known buffer type"
            );
        }
        // 有纹理 buffer 时，null 纹理默认用 LOCATION_PARTICLES
        Identifier resolvedTexture = texture;
        if (resolvedTexture == null && this.textured) {
            resolvedTexture = LOCATION_PARTICLES;
        }
        int textureIndex = this.getOrCreateTextureIndex(resolvedTexture);
        this.recordTextureInterval(textureIndex, vertexIndex);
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
        this.addVertexTransformed(null, x, y, z, nx, ny, scale, rotation, u, v, color, lightCoords);
    }

    public void addVertexTransformed(
            @Nullable Identifier texture,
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
        this.addVertex(texture, p.x(), p.y(), p.z(), u, v, color, lightCoords);
    }

    @FunctionalInterface
    public interface PrimitiveConsumer {
        void accept(int firstIndex, int indexCount);
    }

    @FunctionalInterface
    public interface TextureIntervalConsumer {
        void accept(int textureIndex, int startVertex, int endVertex, int textureIntervalIndex);
    }
}