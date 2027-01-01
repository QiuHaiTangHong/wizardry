package top.begonia.wizardry.client.data.definition.particle;

import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.core.data.IResultData;

import java.util.List;
import java.util.Locale;

public record ParticleDescriptionData(
        List<Identifier> textures,
        int rowCount,
        boolean standalone,
        Identifier atlas,
        AddressMode addressModeU,
        AddressMode addressModeV,
        FilterMode minFilter,
        FilterMode magFilter,
        boolean useMipmaps
) implements IResultData {
    public static final AddressMode DEFAULT_ADDRESS_MODE = AddressMode.CLAMP_TO_EDGE;
    public static final FilterMode DEFAULT_FILTER_MODE = FilterMode.NEAREST;
    public static final Identifier DEFAULT_ATLAS_ID = Identifier.withDefaultNamespace("particles");

    public static final Codec<FilterMode> FILTER_MODE_CODEC = Codec.STRING.comapFlatMap(
            name -> switch (name.trim().toUpperCase(Locale.ROOT)) {
                case "NEAREST" -> DataResult.success(FilterMode.NEAREST);
                case "LINEAR" -> DataResult.success(FilterMode.LINEAR);
                default -> DataResult.error(() -> "Unknown filter mode: " + name);
            },
            mode -> mode.name().toLowerCase(Locale.ROOT)
    );

    public static final Codec<AddressMode> ADDRESS_MODE_CODEC = Codec.STRING.comapFlatMap(
            name -> switch (name.trim().toUpperCase(Locale.ROOT)) {
                case "REPEAT" -> DataResult.success(AddressMode.REPEAT);
                case "CLAMP_TO_EDGE", "CLAMP" -> DataResult.success(AddressMode.CLAMP_TO_EDGE);
                default -> DataResult.error(() -> "Unknown address mode: " + name);
            },
            mode -> mode.name().toLowerCase(Locale.ROOT)
    );

    public ParticleDescriptionData {
        textures = textures != null ? List.copyOf(textures) : List.of();
        rowCount = Math.max(1, rowCount);
        atlas = atlas != null ? atlas : DEFAULT_ATLAS_ID;

        if (!standalone) {
            boolean hasCustomAddressMode = (addressModeU != null && addressModeU != DEFAULT_ADDRESS_MODE)
                    || (addressModeV != null && addressModeV != DEFAULT_ADDRESS_MODE);

            if (hasCustomAddressMode) {
                Wizardry.LOGGER.warn(
                        "Standalone-only address modes (addressModeU={}, addressModeV={}) "
                                + "are ignored when standalone=false; resetting to {}.",
                        addressModeU, addressModeV, DEFAULT_ADDRESS_MODE
                );
            }

            addressModeU = DEFAULT_ADDRESS_MODE;
            addressModeV = DEFAULT_ADDRESS_MODE;
        } else {
            addressModeU = addressModeU != null ? addressModeU : DEFAULT_ADDRESS_MODE;
            addressModeV = addressModeV != null ? addressModeV : DEFAULT_ADDRESS_MODE;
        }

        minFilter = minFilter != null ? minFilter : DEFAULT_FILTER_MODE;
        magFilter = magFilter != null ? magFilter : DEFAULT_FILTER_MODE;
    }

    public static final Codec<ParticleDescriptionData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.list(Identifier.CODEC)
                            .fieldOf("textures")
                            .forGetter(ParticleDescriptionData::textures),
                    Codec.INT.optionalFieldOf("rowCount", 1)
                            .forGetter(ParticleDescriptionData::rowCount),
                    Codec.BOOL.optionalFieldOf("standalone", false)
                            .forGetter(ParticleDescriptionData::standalone),
                    Identifier.CODEC.optionalFieldOf("atlas", DEFAULT_ATLAS_ID)
                            .forGetter(ParticleDescriptionData::atlas),
                    ADDRESS_MODE_CODEC.optionalFieldOf("addressModeU", DEFAULT_ADDRESS_MODE)
                            .forGetter(ParticleDescriptionData::addressModeU),
                    ADDRESS_MODE_CODEC.optionalFieldOf("addressModeV", DEFAULT_ADDRESS_MODE)
                            .forGetter(ParticleDescriptionData::addressModeV),
                    FILTER_MODE_CODEC.optionalFieldOf("minFilter", DEFAULT_FILTER_MODE)
                            .forGetter(ParticleDescriptionData::minFilter),
                    FILTER_MODE_CODEC.optionalFieldOf("magFilter", DEFAULT_FILTER_MODE)
                            .forGetter(ParticleDescriptionData::magFilter),
                    Codec.BOOL.optionalFieldOf("useMipmaps", false)
                            .forGetter(ParticleDescriptionData::useMipmaps)
            ).apply(instance, ParticleDescriptionData::new)
    );

    @Contract(pure = true)
    @Override
    public @NonNull Class<? extends IResultData> getDataClass() {
        return ParticleDescriptionData.class;
    }
}