package top.begonia.wizardry.api.client.particle.renderer.buffer;

import com.mojang.blaze3d.vertex.VertexConsumer;

public interface IVertexDataBuffer {
    void forEachVertex(VertexConsumer builder);

    void grow();

    void clear();

    int vertexCount();
}
