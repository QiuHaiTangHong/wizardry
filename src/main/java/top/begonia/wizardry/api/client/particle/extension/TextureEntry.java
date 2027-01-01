package top.begonia.wizardry.api.client.particle.extension;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;

public record TextureEntry(
        @NonNull TextureHandle handle,
        float u0,
        float v0,
        float u1,
        float v1
) {
    @Contract("_ -> new")
    public static @NonNull TextureEntry standalone(@NonNull TextureHandle handle) {
        return new TextureEntry(handle, 0.0F, 0.0F, 1.0F, 1.0F);
    }

    @Contract("_, _ -> new")
    public static @NonNull TextureEntry fromSprite(@NonNull TextureHandle atlasHandle, @NonNull TextureAtlasSprite sprite) {
        return new TextureEntry(
                atlasHandle,
                sprite.getU0(),
                sprite.getV0(),
                sprite.getU1(),
                sprite.getV1()
        );
    }

    public float mapU(float localU) {
        return Mth.lerp(localU, this.u0, this.u1);
    }

    public float mapV(float localV) {
        return Mth.lerp(localV, this.v0, this.v1);
    }
}
