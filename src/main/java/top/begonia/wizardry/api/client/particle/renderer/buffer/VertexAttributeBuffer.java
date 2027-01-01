package top.begonia.wizardry.api.client.particle.renderer.buffer;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

import java.util.Arrays;
import java.util.function.Function;

/**
 * 带纹理坐标（UV）的粒子顶点属性缓冲区。
 * <p>
 * 使用扁平的基本类型数组（{@code floatData} 与 {@code intData}）按顶点顺序存储属性，
 * 并通过可复用的分步构建器（Step Builder）链式写入，以减少高频粒子写入时的对象分配。
 * 每个顶点占用的布局为：
 * <ul>
 *     <li>{@code floatData}（5 个 {@code float}）：{@code x, y, z, u, v}</li>
 *     <li>{@code intData}（2 个 {@code int}）：{@code color, light}</li>
 * </ul>
 * </p>
 */
public class VertexAttributeBuffer implements IVertexDataBuffer {
    protected static final int FLOAT_SIZE = 5;
    protected static final int INT_SIZE = 2;
    protected int capacity;
    protected float[] floatData;
    protected int[] intData;
    protected int vertexCount;
    protected final PrimitiveTopology primitiveTopology;
    private final Builder reusableBuilder = new Builder(this);

    @Contract(pure = true)
    public VertexAttributeBuffer(@NonNull PrimitiveTopology primitiveTopology, int capacity) {
        this.primitiveTopology = primitiveTopology;
        this.capacity = capacity;
        this.floatData = new float[this.capacity * FLOAT_SIZE * primitiveTopology.primitiveLength];
        this.intData = new int[this.capacity * INT_SIZE * primitiveTopology.primitiveLength];
    }

    @Override
    public void grow() {
        this.capacity *= 2;
        this.floatData = Arrays.copyOf(this.floatData, this.capacity * FLOAT_SIZE * primitiveTopology.primitiveLength);
        this.intData = Arrays.copyOf(this.intData, this.capacity * INT_SIZE * primitiveTopology.primitiveLength);
    }

    @Override
    public void clear() {
        this.vertexCount = 0;
    }

    @Override
    public int vertexCount() {
        return this.vertexCount;
    }

    @FunctionalInterface
    public interface IVertex {
        IUv vertex(float x, float y, float z);
    }

    @FunctionalInterface
    public interface IUv {
        IColor uv(float u, float v);
    }

    @FunctionalInterface
    public interface IColor {
        ILight color(int color);
    }

    @FunctionalInterface
    public interface ILight {
        IEnd light(int light);
    }

    public interface IEnd {

    }

    public void add(@NonNull Function<IVertex, IEnd> builder) {
        builder.apply(this.reusableBuilder);
    }

    private record Builder(VertexAttributeBuffer buffer) implements IVertex, IUv, IColor, ILight, IEnd {
        @Override
        public IUv vertex(float x, float y, float z) {
            this.buffer.vertex(x, y, z);
            return this;
        }

        @Override
        public IColor uv(float u, float v) {
            this.buffer.uv(u, v);
            return this;
        }

        @Override
        public ILight color(int color) {
            this.buffer.color(color);
            return this;
        }

        @Override
        public IEnd light(int light) {
            this.buffer.light(light);
            return this;
        }
    }

    private void vertex(
            float x,
            float y,
            float z
    ) {
        if (this.vertexCount >= this.capacity * this.primitiveTopology.primitiveLength) {
            this.grow();
        }
        int floatIndex = this.vertexCount * FLOAT_SIZE;
        float[] floatData = this.floatData;

        floatData[floatIndex] = x;
        floatData[floatIndex + 1] = y;
        floatData[floatIndex + 2] = z;
    }

    public void uv(float u, float v) {
        int floatIndex = this.vertexCount * FLOAT_SIZE;
        float[] floatData = this.floatData;
        floatData[floatIndex + 3] = u;
        floatData[floatIndex + 4] = v;
    }

    public void color(int color) {
        int[] intData = this.intData;
        int intIndex = this.vertexCount * INT_SIZE;
        intData[intIndex] = color;
    }

    public void light(int light) {
        int intIndex = this.vertexCount * INT_SIZE;
        intData[intIndex + 1] = light;
        this.vertexCount++;
    }

    @Override
    public void forEachVertex(VertexConsumer builder) {
        int vertexCount = this.vertexCount;
        float[] floatData = this.floatData;
        int[] intData = this.intData;
        for (int i = 0; i < vertexCount; i++) {
            int floatIndex = i * FLOAT_SIZE;
            int intIndex = i * INT_SIZE;

            float x = floatData[floatIndex];
            float y = floatData[floatIndex + 1];
            float z = floatData[floatIndex + 2];
            float u = floatData[floatIndex + 3];
            float v = floatData[floatIndex + 4];

            int color = intData[intIndex];
            int light = intData[intIndex + 1];

            builder.addVertex(x, y, z).setUv(u, v).setColor(color).setLight(light);
        }
    }
}
