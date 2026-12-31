package top.begonia.wizardry.core.registry;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.particle.type.TextureParticleType;

public final class WizardryParticles {
    private WizardryParticles() {
    }

    public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(
            BuiltInRegistries.PARTICLE_TYPE.key(),
            Wizardry.MODID
    );

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> BEAM = PARTICLES.register(
            "beam",
            _ -> new SimpleParticleType(false)
    );

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> BLOCK_HIGHLIGHT = register("block_highlight");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> BUFF = register("buff");

    /**
     * 云粒子类型
     */
    public static final DeferredHolder<ParticleType<?>, TextureParticleType> CLOUD = register("cloud");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> DARK_MAGIC = register("dark_magic");

    /**
     * 尘埃粒子类型
     */
    public static final DeferredHolder<ParticleType<?>, TextureParticleType> DUST = register("dust");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> FLASH = register("flash");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> GUARDIAN_BEAM = register("guardian_beam");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> ICE = register("ice");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> LEAF = register("leaf");

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> LIGHTNING = PARTICLES.register(
            "lightning",
            _ -> new SimpleParticleType(false)
    );

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> LIGHTNING_PULSE = register("lightning_pulse");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> MAGIC_BUBBLE = register("magic_bubble");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> MAGIC_FIRE = register("magic_fire");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> PATH = register("path");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> SCORCH = register("scorch");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> SNOW = register("snow");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> SPARK = register("spark");

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> SPARKLE = register("sparkle");

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SPHERE = PARTICLES.register("particles/sphere", _ -> new SimpleParticleType(false));

    public static final DeferredHolder<ParticleType<?>, TextureParticleType> VINE = register("vine");

    public static @NonNull DeferredHolder<ParticleType<?>, TextureParticleType> register(String name) {
        return PARTICLES.register("particles/" + name, (_) -> new TextureParticleType(false));
    }

    public static void register(IEventBus eventBus) {
        PARTICLES.register(eventBus);
    }
}
