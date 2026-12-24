package top.begonia.wizardry.api.client.particle.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.options.QuadParticleOptions;

public class QuadParticleType extends ParticleType<QuadParticleOptions> {
    private final MapCodec<QuadParticleOptions> codec = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.BOOL.fieldOf("overrideLimiter").forGetter(QuadParticleOptions::getOverrideLimiter)
            ).apply(instance, QuadParticleOptions::new));
    private final StreamCodec<RegistryFriendlyByteBuf, QuadParticleOptions> streamCodec = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            QuadParticleOptions::getOverrideLimiter,
            QuadParticleOptions::new
    );

    public QuadParticleType(boolean overrideLimiter) {
        super(overrideLimiter);
    }

    @Override
    public @NonNull MapCodec<QuadParticleOptions> codec() {
        return this.codec;
    }

    @Override
    public @NonNull StreamCodec<? super RegistryFriendlyByteBuf, QuadParticleOptions> streamCodec() {
        return this.streamCodec;
    }
}
