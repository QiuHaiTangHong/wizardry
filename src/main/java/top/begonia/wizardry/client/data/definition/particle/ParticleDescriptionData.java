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
        int rowCount
) implements IResultData {
    public static final Codec<ParticleDescriptionData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.list(Identifier.CODEC).fieldOf("textures").forGetter(ParticleDescriptionData::textures),
                    Codec.INT.optionalFieldOf("rowCount", 1).forGetter(ParticleDescriptionData::rowCount)
            ).apply(instance, ParticleDescriptionData::new)
    );

    @Contract(pure = true)
    @Override
    public @NonNull Class<? extends IResultData> getDataClass() {
        return ParticleDescriptionData.class;
    }
}
