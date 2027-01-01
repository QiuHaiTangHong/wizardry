package top.begonia.wizardry.api.client.particle.extension;

import com.mojang.renderpearl.api.textures.GpuSampler;
import net.minecraft.client.renderer.texture.TextureHandle;
import org.jetbrains.annotations.NotNull;

public record TextureConfig(
        @NotNull TextureHandle handle,
        @NotNull GpuSampler gpuSampler
) {
}
