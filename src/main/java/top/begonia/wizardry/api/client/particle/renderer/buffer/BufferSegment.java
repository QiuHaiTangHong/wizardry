package top.begonia.wizardry.api.client.particle.renderer.buffer;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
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
import top.begonia.wizardry.api.client.particle.extension.TextureConfig;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BufferSegment {
    private static final int INITIAL_PARTICLE_CAPACITY = 512;

    public static final Identifier DEFAULT_ATLAS = Identifier.withDefaultNamespace("particles");

    private final Layer layer;
    private final IVertexDataBuffer buffer;
    private final Runnable onVertexAdded;
    private final boolean textured;
    private final @Nullable TextureConfig defaultTextureConfig;

    private final BiMap<TextureConfig, Integer> textureBiMap = HashBiMap.create();
    private int textureCount = 0;

    /**
     * 按纹理配置分组的顶点区间：
     * key = TextureConfig
     * value = 区间列表，每 2 个 int 一组 [startVertex, endVertex)
     */
    private final Map<TextureConfig, IntList> textureGroups = new LinkedHashMap<>();

    /**
     * 纹理区间内共享图元（按纹理配置分组）：
     * key = TextureConfig
     * value = 图元列表，每 2 个 int 一组 [firstIndex, indexCount]
     */
    private final Map<TextureConfig, IntList> texturePrimitiveGroups = new LinkedHashMap<>();

    /**
     * 无纹理共享图元（2 个 int 一组 [firstIndex, indexCount]）
     */
    private final IntList primitiveIntervals = new IntArrayList();

    private @Nullable TextureConfig currentTexture = null;
    /**
     * -1: 未进入纹理区间；-2: 当前是无纹理区间；>=0: 已进入纹理区间
     */
    private int currentTextureIntervalState = -1;
    private int currentPrimitiveStart = -1;

    public BufferSegment(
            @NonNull Layer layer,
            @NonNull Runnable onVertexAdded,
            @Nullable TextureConfig defaultTextureConfig
    ) {
        this.layer = layer;
        if (layer.vertexFormat() == Layer.NO_TEX_PARTICLE) {
            this.buffer = new NoTexVertexAttributeBuffer(layer.primitiveTopology(), INITIAL_PARTICLE_CAPACITY);
            this.textured = false;
            this.defaultTextureConfig = null;
        } else if (layer.vertexFormat() == DefaultVertexFormat.PARTICLE) {
            this.buffer = new VertexAttributeBuffer(layer.primitiveTopology(), INITIAL_PARTICLE_CAPACITY);
            this.textured = true;
            this.defaultTextureConfig = defaultTextureConfig;
            if (defaultTextureConfig != null) {
                this.textureBiMap.put(defaultTextureConfig, 0);
                this.textureCount = 1;
            }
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

    public boolean isTextured() {
        return this.textured;
    }

    public @Nullable TextureConfig defaultTextureConfig() {
        return this.defaultTextureConfig;
    }

    @ApiStatus.Internal
    public int vertexCount() {
        return this.buffer.vertexCount();
    }

    public void clear() {
        this.buffer.clear();
        this.textureBiMap.clear();
        this.textureGroups.clear();
        this.texturePrimitiveGroups.clear();
        this.primitiveIntervals.clear();
        this.currentTexture = null;
        this.currentTextureIntervalState = -1;
        this.currentPrimitiveStart = -1;

        if (this.textured && this.defaultTextureConfig != null) {
            this.textureBiMap.put(this.defaultTextureConfig, 0);
            this.textureCount = 1;
        } else {
            this.textureCount = 0;
        }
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
    // 纹理区间
    // ------------------------------------------------------------------

    public void beginTexture(@Nullable TextureConfig textureConfig) {
        if (this.currentTextureIntervalState != -1) {
            throw new IllegalStateException("beginTexture() called while already in a texture interval");
        }
        if (!this.textured) {
            this.currentTextureIntervalState = -2;
            this.currentTexture = null;
            return;
        }
        TextureConfig resolved = textureConfig != null ? textureConfig : this.defaultTextureConfig;
        if (resolved == null) {
            throw new IllegalStateException("beginTexture(null) called without a default TextureConfig");
        }
        this.getOrCreateTextureIndex(resolved);
        this.currentTexture = resolved;
        this.currentTextureIntervalState = 0;
    }

    public void endTexture() {
        if (this.currentTextureIntervalState == -1) {
            throw new IllegalStateException("endTexture() called without beginTexture()");
        }
        this.currentTexture = null;
        this.currentTextureIntervalState = -1;
    }

    private void appendTextureRange(int vertexIndex) {
        if (this.currentTexture == null) {
            return;
        }
        IntList ranges = this.textureGroups.computeIfAbsent(
                this.currentTexture, _ -> new IntArrayList()
        );
        int size = ranges.size();
        if (size >= 2 && ranges.getInt(size - 1) == vertexIndex) {
            ranges.set(size - 1, vertexIndex + 1);
        } else {
            ranges.add(vertexIndex);
            ranges.add(vertexIndex + 1);
        }
    }

    public int textureGroupCount() {
        return this.textureGroups.size();
    }

    /**
     * 遍历按纹理配置分组的顶点区间。
     * 相同 TextureConfig 但断开的区间会在同一个 IntList 里以多组 [start, end) 呈现。
     */
    public void forEachTextureGroup(@NonNull TextureGroupConsumer consumer) {
        for (Map.Entry<TextureConfig, IntList> entry : this.textureGroups.entrySet()) {
            consumer.accept(entry.getKey(), entry.getValue());
        }
    }

    /**
     * 遍历按纹理配置分组的共享图元区间。
     */
    public void forEachTexturePrimitiveGroup(@NonNull TextureGroupConsumer consumer) {
        for (Map.Entry<TextureConfig, IntList> entry : this.texturePrimitiveGroups.entrySet()) {
            consumer.accept(entry.getKey(), entry.getValue());
        }
    }

    // ------------------------------------------------------------------
    // 图元区间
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
            if (this.currentTextureIntervalState >= 0 && this.currentTexture != null) {
                IntList primitives = this.texturePrimitiveGroups.computeIfAbsent(
                        this.currentTexture, _ -> new IntArrayList()
                );
                primitives.add(this.currentPrimitiveStart);
                primitives.add(primitiveVertexCount);
            } else {
                this.primitiveIntervals.add(this.currentPrimitiveStart);
                this.primitiveIntervals.add(primitiveVertexCount);
            }
        }
        this.currentPrimitiveStart = -1;
    }

    public int primitiveCount() {
        return this.primitiveIntervals.size() / 2;
    }

    public boolean hasPrimitiveRanges() {
        return !this.primitiveIntervals.isEmpty();
    }

    public void forEachPrimitive(@NonNull PrimitiveConsumer consumer) {
        int count = this.primitiveIntervals.size() / 2;
        for (int i = 0; i < count; i++) {
            int base = i * 2;
            consumer.accept(
                    this.primitiveIntervals.getInt(base),
                    this.primitiveIntervals.getInt(base + 1)
            );
        }
    }

    // ------------------------------------------------------------------
    // 纹理去重
    // ------------------------------------------------------------------

    private int getOrCreateTextureIndex(@Nullable TextureConfig textureConfig) {
        if (textureConfig == null) {
            return -1;
        }
        Integer existing = this.textureBiMap.get(textureConfig);
        if (existing != null) {
            return existing;
        }
        int index = this.textureCount++;
        this.textureBiMap.put(textureConfig, index);
        return index;
    }

    public @Nullable TextureConfig textureAt(int index) {
        return this.textureBiMap.inverse().get(index);
    }

    public int textureCount() {
        return this.textureCount;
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
        if (this.currentTextureIntervalState >= 0) {
            this.appendTextureRange(vertexIndex);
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

    @FunctionalInterface
    public interface TextureGroupConsumer {
        void accept(@NonNull TextureConfig textureConfig, @NonNull IntList ranges);
    }
}