package top.begonia.wizardry.api.client.particle.extension;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.jetbrains.annotations.NotNull;

public interface ITexturedParticle {
    void setCurrentRawIndex(int rawIndex);

    int getCurrentRawIndex();

    @NotNull
    TextureAtlasSprite getCurrentAtlasSprite();

    default float getU0() {
        return this.getCurrentAtlasSprite().getU0();
    }

    default float getU1() {
        return this.getCurrentAtlasSprite().getU1();
    }

    default float getV0() {
        return this.getCurrentAtlasSprite().getV0();
    }

    default float getV1() {
        return this.getCurrentAtlasSprite().getV1();
    }
}
