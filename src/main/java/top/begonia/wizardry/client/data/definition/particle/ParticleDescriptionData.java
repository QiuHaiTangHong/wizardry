package top.begonia.wizardry.client.data.definition.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.core.data.IResultData;

import java.util.List;

public record ParticleDescriptionData(
        List<Identifier> textures,
        int rowCount,
        boolean standalone,
        Identifier atlas
) implements IResultData {
    public static final Identifier DEFAULT_ATLAS = Identifier.withDefaultNamespace("particles");

    public static final Codec<ParticleDescriptionData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.list(Identifier.CODEC).fieldOf("textures").forGetter(ParticleDescriptionData::textures),
                    Codec.INT.optionalFieldOf("rowCount", 1).forGetter(ParticleDescriptionData::rowCount),
                    Codec.BOOL.optionalFieldOf("standalone", false).forGetter(ParticleDescriptionData::standalone),
                    Identifier.CODEC.optionalFieldOf("atlas", DEFAULT_ATLAS).forGetter(ParticleDescriptionData::atlas)
            ).apply(instance, ParticleDescriptionData::new)
    );

    @Contract(pure = true)
    @Override
    public @NonNull Class<? extends IResultData> getDataClass() {
        return ParticleDescriptionData.class;
    }
}