package top.begonia.wizardry.client.registry;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.particle.options.QuadParticleOptions;
import top.begonia.wizardry.api.client.particle.variant.SphereParticle;
import top.begonia.wizardry.client.particle.quad.*;
import top.begonia.wizardry.client.particle.target.BeamParticle;
import top.begonia.wizardry.client.particle.target.LightningParticle;
import top.begonia.wizardry.core.registry.WizardryParticles;

public final class WizardryParticleProviders {
    public static final DependentDeferredRegister.ParticleProviders PARTICLE_PROVIDERS = DependentDeferredRegister.createParticleProviders(
            Wizardry.MODID
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> BEAM = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.BEAM,
            () -> BeamParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> BLOCK_HIGHLIGHT = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.BLOCK_HIGHLIGHT,
            () -> BlockHighlightParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> BUFF = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.BUFF,
            () -> BuffParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> CLOUD = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.CLOUD,
            () -> CloudParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> DARK_MAGIC = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.DARK_MAGIC,
            () -> DarkMagicParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> DUST = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.DUST,
            () -> DustParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> FLASH = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.FLASH,
            () -> FlashParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> GUARDIAN_BEAM = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.GUARDIAN_BEAM,
            () -> GuardianBeamParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> ICE = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.ICE,
            () -> IceParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> LEAF = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.LEAF,
            () -> LeafParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> LIGHTNING = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.LIGHTNING,
            () -> LightningParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> LIGHTNING_PULSE = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.LIGHTNING_PULSE,
            () -> LightningPulseParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> MAGIC_BUBBLE = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.MAGIC_BUBBLE,
            () -> MagicBubbleParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> MAGIC_FIRE = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.MAGIC_FIRE,
            () -> MagicFlameParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> PATH = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.PATH,
            () -> PathParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> SCORCH = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.SCORCH,
            () -> ScorchParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> SNOW = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.SNOW,
            () -> SnowParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> SPARK = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.SPARK,
            () -> SparkParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> SPARKLE = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.SPARKLE,
            () -> SparkleParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<SimpleParticleType>> SPHERE = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.SPHERE,
            () -> SphereParticle::new
    );
    public static final DeferredHolder<ParticleProvider<?>, ParticleProvider<QuadParticleOptions>> VINE = PARTICLE_PROVIDERS.registerProvider(
            WizardryParticles.VINE,
            () -> VineParticle::new
    );

    public static void register(IEventBus eventBus) {
        PARTICLE_PROVIDERS.register(eventBus);
    }
}
