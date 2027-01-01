package top.begonia.wizardry.api.client.particle.extension;

import com.mojang.renderpearl.api.textures.GpuSampler;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureHandle;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

public record TextureEntry(
        @NotNull TextureConfig config,
        float u0, float v0,
        float u1, float v1
) {
    public static @NonNull TextureEntry standalone(
            @NonNull TextureHandle textureHandle,
            @NonNull GpuSampler gpuSampler
    ) {
        return new TextureEntry(
                new TextureConfig(textureHandle, gpuSampler),
                0.0F, 0.0F,
                1.0F, 1.0F
        );
    }

    public static @NonNull TextureEntry fromSprite(
            @NonNull TextureHandle textureHandle,
            @NotNull GpuSampler gpuSampler,
            @NonNull TextureAtlasSprite sprite
    ) {
        return new TextureEntry(
                new TextureConfig(textureHandle, gpuSampler),
                sprite.getU0(), sprite.getV0(),
                sprite.getU1(), sprite.getV1()
        );
    }
}
