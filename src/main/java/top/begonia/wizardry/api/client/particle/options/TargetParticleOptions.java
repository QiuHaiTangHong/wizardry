package top.begonia.wizardry.api.client.particle.options;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.type.TargetParticleType;

public class TargetParticleOptions extends TargetParticleType implements ParticleOptions {

    public TargetParticleOptions(boolean overrideLimiter) {
        super(overrideLimiter);
    }

    @Override
    public @NonNull ParticleType<TargetParticleOptions> getType() {
        return this;
    }
}
