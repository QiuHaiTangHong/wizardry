package top.begonia.wizardry.api.client.particle.options;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.MutableDoubleSpriteSet;
import top.begonia.wizardry.api.client.particle.type.QuadParticleType;

public class QuadParticleOptions extends QuadParticleType implements ParticleOptions {
    private MutableDoubleSpriteSet spriteSet;

    public QuadParticleOptions(
            boolean overrideLimiter
    ) {
        super(overrideLimiter);
    }

    public void setSpriteSet(MutableDoubleSpriteSet spriteSet) {
        this.spriteSet = spriteSet;
    }

    public MutableDoubleSpriteSet getSpriteSet() {
        return this.spriteSet;
    }

    @Override
    public @NonNull ParticleType<?> getType() {
        return this;
    }
}
