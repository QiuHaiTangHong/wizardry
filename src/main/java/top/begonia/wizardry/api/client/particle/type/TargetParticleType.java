package top.begonia.wizardry.api.client.particle.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.options.TargetParticleOptions;

public class TargetParticleType extends ParticleType<TargetParticleOptions> {
    private final MapCodec<TargetParticleOptions> codec = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.BOOL.fieldOf("overrideLimiter").forGetter(TargetParticleOptions::getOverrideLimiter)
            ).apply(instance, TargetParticleOptions::new));
    private final StreamCodec<RegistryFriendlyByteBuf, TargetParticleOptions> streamCodec = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            TargetParticleOptions::getOverrideLimiter,
            TargetParticleOptions::new
    );

    public TargetParticleType(boolean overrideLimiter) {
        super(overrideLimiter);
    }

    @Override
    public @NonNull MapCodec<TargetParticleOptions> codec() {
        return this.codec;
    }

    @Override
    public @NonNull StreamCodec<? super RegistryFriendlyByteBuf, TargetParticleOptions> streamCodec() {
        return this.streamCodec;
    }
}
