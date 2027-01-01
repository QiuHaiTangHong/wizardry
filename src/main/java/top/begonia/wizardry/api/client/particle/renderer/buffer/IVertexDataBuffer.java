package top.begonia.wizardry.api.client.particle.renderer.buffer;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * 粒子顶点数据缓冲区的统一抽象接口。
 * <p>
 * 用于屏蔽不同顶点格式（例如带 UV 与无 UV）在底层数组布局和写入方式上的差异，
 * 为上层分段管理（{@link BufferSegment}）与渲染提交提供统一的数据遍历、扩容、清空与计数操作。
 * </p>
 */
public interface IVertexDataBuffer {

    /**
     * 遍历当前缓冲区中已写入的全部顶点，并将属性按顺序写出到目标 {@link VertexConsumer}。
     *
     * @param builder 接收顶点属性的目标消费者。
     */
    void forEachVertex(VertexConsumer builder);

    /**
     * 扩大底层缓冲区的存储容量，同时保留已写入的数据。
     */
    void grow();

    /**
     * 清空已写入的顶点数据，重置状态以便复用缓冲区。
     */
    void clear();

    /**
     * 返回当前缓冲区中已完整写入的顶点数量。
     *
     * @return 当前顶点数。
     */
    int vertexCount();
}
