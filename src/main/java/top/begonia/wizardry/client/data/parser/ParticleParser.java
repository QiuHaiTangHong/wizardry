package top.begonia.wizardry.client.data.parser;

import com.google.gson.JsonElement;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureHandle;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.particle.extension.MutableDoubleSpriteSet;
import top.begonia.wizardry.api.client.particle.extension.TextureEntry;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;
import top.begonia.wizardry.api.core.data.IDataParser;
import top.begonia.wizardry.api.core.data.IParserContext;
import top.begonia.wizardry.client.data.definition.particle.ParticleDescriptionData;

import java.util.ArrayList;
import java.util.List;

public class ParticleParser implements IDataParser<ParticleDescriptionData, IParserContext, MutableDoubleSpriteSet> {
    public static final Identifier PARSER_NAME = Identifier.fromNamespaceAndPath(Wizardry.MODID, "particle");

    @Override
    public Identifier getIdentifier() {
        return PARSER_NAME;
    }

    @Override
    public ParticleDescriptionData parserItem(JsonElement json) {
        return ParticleDescriptionData.CODEC
                .parse(JsonOps.INSTANCE, json)
                .getOrThrow(error -> new IllegalArgumentException("粒子 JSON 资产格式非法: " + error));
    }

    @Override
    public MutableDoubleSpriteSet transformItemToResult(
            Identifier id,
            @NonNull ParticleDescriptionData data,
            IParserContext context,
            PreparableReloadListener.SharedState currentReload,
            @NonNull ResourceManager resourceManager
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        TextureManager textureManager = minecraft.getTextureManager();
        List<TextureEntry> entries = new ArrayList<>(data.textures().size());

        if (data.standalone()) {
            GpuSampler sampler = RenderSystem.getSamplerCache().getSampler(
                    data.addressModeU(),
                    data.addressModeV(),
                    data.minFilter(),
                    data.magFilter(),
                    data.useMipmaps()
            );
            for (Identifier texture : data.textures()) {
                TextureHandle handle = textureManager.getTexture(texture);
                entries.add(TextureEntry.standalone(handle, sampler));
            }
        } else {
            Identifier atlasId = data.atlas();
            Identifier atlasTextureId = Identifier.fromNamespaceAndPath(
                    atlasId.getNamespace(),
                    "textures/atlas/" + atlasId.getPath() + ".png"
            );
            AtlasManager atlasManager = Minecraft.getInstance().getAtlasManager();
            TextureAtlas textureAtlas = atlasManager.getAtlasOrThrow(atlasId);
            TextureHandle atlasHandle = textureManager.getTexture(atlasTextureId);
            GpuSampler sampler = RenderSystem.getSamplerCache().getSampler(
                    data.addressModeU(),
                    data.addressModeV(),
                    data.minFilter(),
                    data.magFilter(),
                    data.useMipmaps()
            );

            for (Identifier texture : data.textures()) {
                TextureAtlasSprite atlasSprite = textureAtlas.getSprite(texture);
                entries.add(TextureEntry.fromSprite(atlasHandle, sampler, atlasSprite));
            }
        }

        MutableDoubleSpriteSet result = new MutableDoubleSpriteSet(entries, data.rowCount());
        Registry<ParticleType<?>> registry = BuiltInRegistries.PARTICLE_TYPE;
        if (registry.get(id).isPresent() && registry.get(id).get().value() instanceof TextureParticleType textureParticleType) {
            textureParticleType.setSpriteSet(result);
        }
        return result;
    }
}