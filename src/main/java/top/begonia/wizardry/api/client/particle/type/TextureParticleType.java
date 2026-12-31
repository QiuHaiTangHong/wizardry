package top.begonia.wizardry.api.client.particle.type;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.particle.extension.MutableDoubleSpriteSet;

public class TextureParticleType extends ParticleType<TextureParticleType> implements ParticleOptions {
    private final MapCodec<TextureParticleType> codec = MapCodec.unit(this::getType);
    private final StreamCodec<RegistryFriendlyByteBuf, TextureParticleType> streamCodec = StreamCodec.unit(this);
    private MutableDoubleSpriteSet spriteSet;

    public TextureParticleType(
            boolean overrideLimiter
    ) {
        super(overrideLimiter);
    }

    public MutableDoubleSpriteSet getSpriteSet() {
        return this.spriteSet;
    }

    public void setSpriteSet(MutableDoubleSpriteSet spriteSet) {
        this.spriteSet = spriteSet;
    }

    @Override
    public @NonNull MapCodec<TextureParticleType> codec() {
        return this.codec;
    }

    @Override
    public @NonNull StreamCodec<? super RegistryFriendlyByteBuf, TextureParticleType> streamCodec() {
        return this.streamCodec;
    }

    @Override
    public @NonNull TextureParticleType getType() {
        return this;
    }
}
