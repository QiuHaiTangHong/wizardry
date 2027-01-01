package top.begonia.wizardry.api.client.particle.extension;

import org.jetbrains.annotations.NotNull;

public interface ITexturedParticle {
    void setCurrentRawIndex(int rawIndex);

    int getCurrentRawIndex();

    @NotNull
    TextureEntry getCurrentTextureEntry();

    default float getU0() {
        return this.getCurrentTextureEntry().u0();
    }

    default float getU1() {
        return this.getCurrentTextureEntry().u1();
    }

    default float getV0() {
        return this.getCurrentTextureEntry().v0();
    }

    default float getV1() {
        return this.getCurrentTextureEntry().v1();
    }
}
