package top.begonia.wizardry.client.registry;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.client.renderer.entity.*;
import top.begonia.wizardry.client.renderer.entity.block.ArcaneWorkbenchRender;
import top.begonia.wizardry.client.renderer.entity.block.BookshelfRender;
import top.begonia.wizardry.client.renderer.entity.block.ImbuementAltarRender;
import top.begonia.wizardry.client.renderer.entity.block.LecternRender;
import top.begonia.wizardry.client.renderer.entity.state.block.ArcaneWorkbenchRenderState;
import top.begonia.wizardry.client.renderer.entity.state.block.BookshelfRenderState;
import top.begonia.wizardry.client.renderer.entity.state.block.ImbuementAltarRenderState;
import top.begonia.wizardry.client.renderer.entity.state.block.LecternRenderState;
import top.begonia.wizardry.core.entity.*;
import top.begonia.wizardry.core.entity.block.ArcaneWorkbenchBlockEntity;
import top.begonia.wizardry.core.entity.block.BookshelfBlockEntity;
import top.begonia.wizardry.core.entity.block.ImbuementAltarBlockEntity;
import top.begonia.wizardry.core.entity.block.LecternBlockEntity;
import top.begonia.wizardry.core.entity.construct.*;
import top.begonia.wizardry.core.entity.construct.scaled.impl.*;
import top.begonia.wizardry.core.entity.living.RemnantEntity;
import top.begonia.wizardry.core.entity.living.minion.HuskMinionEntity;
import top.begonia.wizardry.core.entity.living.minion.StrayMinionEntity;
import top.begonia.wizardry.core.entity.living.minion.VexMinionEntity;
import top.begonia.wizardry.core.entity.living.wizard.impl.EvilWizardEntity;
import top.begonia.wizardry.core.entity.living.wizard.impl.WizardEntity;
import top.begonia.wizardry.core.entity.projectile.MagicArrowEntity;
import top.begonia.wizardry.core.entity.projectile.bomb.FireBombEntity;
import top.begonia.wizardry.core.entity.projectile.bomb.PoisonBombEntity;
import top.begonia.wizardry.core.entity.projectile.bomb.SmokeBombEntity;
import top.begonia.wizardry.core.entity.projectile.bomb.SparkBombEntity;
import top.begonia.wizardry.core.registry.WizardryBlockEntities;
import top.begonia.wizardry.core.registry.WizardryEntities;

public final class WizardryRenderers {
    // @formatter:off
    public static final DependentDeferredRegister.EntityRenderers ENTITY_RENDERERS = DependentDeferredRegister.createEntityRenderers(Wizardry.MODID);
    public static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister.createBlockEntityRenderers(Wizardry.MODID);

    // 实体渲染器
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<FireBombEntity>> FIRE_BOMB = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.FIRE_BOMB,
            ThrownItemRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<PoisonBombEntity>> POISON_BOMB = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.POISON_BOMB,
            ThrownItemRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<SmokeBombEntity>> SMOKE_BOMB = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.SMOKE_BOMB,
            ThrownItemRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<SparkBombEntity>> SPARK_BOMB = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.SPARK_BOMB,
            ThrownItemRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<MagicArrowEntity>> MAGIC_MISSILE = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.MAGIC_MISSILE,
            context -> new MagicArrowRenderer(
                    context,
                    Identifier.fromNamespaceAndPath(
                            Wizardry.MODID,
                            "textures/entity/magic_missile.png"
                    ),
                    false,
                    8.0F,
                    4.0,
                    16,
                    9,
                    false
            )
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<DecayEntity>> DECAY = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.DECAY,
            DecayRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<WizardEntity>> WIZARD = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.WIZARD,
            WizardRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EvilWizardEntity>> EVIL_WIZARD = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.EVIL_WIZARD,
            WizardRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<VexMinionEntity>> VEX_MINION = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.VEX_MINION,
            VexMinionRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<RemnantEntity>> REMNANT = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.REMNANT,
            RemnantRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<BlizzardEntity>> BLIZZARD = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.BLIZZARD,
            BlankRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<TornadoEntity>> TORNADO = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.TORNADO,
            BlankRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<ArrowRainEntity>> ARROW_RAIN = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.ARROW_RAIN,
            BlankRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<ShadowWraithEntity>> SHADOW_WRAITH = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.SHADOW_WRAITH,
            BlankRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<ThunderboltEntity>> THUNDERBOLT = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.THUNDERBOLT,
            BlankRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<StormElementalEntity>> STORM_ELEMENTAL = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.STORM_ELEMENTAL,
            BlankRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EarthquakeEntity>> EARTHQUAKE = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.EARTHQUAKE,
            BlankRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<HailstormEntity>> HAILSTORM = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.HAILSTORM,
            BlankRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<StormcloudEntity>> STORMCLOUD = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.STORMCLOUD,
            BlankRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<BlackHoleEntity>> BLACK_HOLE = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.BLACK_HOLE,
            BlackHoleRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<ShieldEntity>> SHIELD = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.SHIELD,
            BlankRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<BubbleEntity>> BUBBLE = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.BUBBLE,
            BubbleRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<HammerEntity>> LIGHTNING_HAMMER = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.LIGHTNING_HAMMER,
            HammerRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<IceBarrierEntity>> ICE_BARRIER = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.ICE_BARRIER,
            IceBarrierRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<Zombie>> ZOMBIE_MINION = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.ZOMBIE_MINION,
            ZombieRenderer::new
    );
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<WitherSkeleton>> WITHER_SKELETON_MINION = ENTITY_RENDERERS.registerRenderer(
            WizardryEntities.WITHER_SKELETON_MINION,
            WitherSkeletonRenderer::new
    );
    // Minions
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<HuskMinionEntity>> HUSK_MINION =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.HUSK_MINION, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<Skeleton>> SKELETON_MINION =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.SKELETON_MINION, SkeletonRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<StrayMinionEntity>> STRAY_MINION =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.STRAY_MINION, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<SpiderMinionEntity>> SPIDER_MINION =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.SPIDER_MINION, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<BlazeMinionEntity>> BLAZE_MINION =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.BLAZE_MINION, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<SilverfishMinionEntity>> SILVERFISH_MINION =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.SILVERFISH_MINION, BlankRenderer::new);

    // Creatures
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<IceWraithEntity>> ICE_WRAITH =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.ICE_WRAITH, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<LightningWraithEntity>> LIGHTNING_WRAITH =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.LIGHTNING_WRAITH, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<SpiritWolfEntity>> SPIRIT_WOLF =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.SPIRIT_WOLF, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<SpiritHorseEntity>> SPIRIT_HORSE =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.SPIRIT_HORSE, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<PhoenixEntity>> PHOENIX =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.PHOENIX, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<IceGiantEntity>> ICE_GIANT =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.ICE_GIANT, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<SpectralGolemEntity>> SPECTRAL_GOLEM =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.SPECTRAL_GOLEM, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<MagicSlimeEntity>> MAGIC_SLIME =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.MAGIC_SLIME, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<DecoyEntity>> DECOY =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.DECOY, BlankRenderer::new);

    // Projectiles
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<IceShardEntity>> ICE_SHARD =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.ICE_SHARD, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<LightningArrowEntity>> LIGHTNING_ARROW =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.LIGHTNING_ARROW, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<ForceArrowEntity>> FORCE_ARROW =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.FORCE_ARROW, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<DartEntity>> DART =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.DART, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<IceLanceEntity>> ICE_LANCE =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.ICE_LANCE, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<FlamecatcherArrowEntity>> FLAMECATCHER_ARROW =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.FLAMECATCHER_ARROW, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<ConjuredArrowEntity>> CONJURED_ARROW =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.CONJURED_ARROW, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<IceChargeEntity>> ICE_CHARGE =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.ICE_CHARGE, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<ForceOrbEntity>> FORCE_ORB =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.FORCE_ORB, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<SparkEntity>> SPARK =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.SPARK, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<DarknessOrbEntity>> DARKNESS_ORB =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.DARKNESS_ORB, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<FireboltEntity>> FIREBOLT =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.FIREBOLT, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<LightningDiscEntity>> LIGHTNING_DISC =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.LIGHTNING_DISC, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<EmberEntity>> EMBER =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.EMBER, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<MagicFireballEntity>> MAGIC_FIREBALL =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.MAGIC_FIREBALL, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<LargeMagicFireballEntity>> LARGE_MAGIC_FIREBALL =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.LARGE_MAGIC_FIREBALL, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<IceballEntity>> ICEBALL =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.ICEBALL, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<MeteorEntity>> METEOR =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.METEOR, BlankRenderer::new);

    // Constructs and spell effects
    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<LevitatingBlockEntity>> LEVITATING_BLOCK =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.LEVITATING_BLOCK, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<ForcefieldEntity>> FORCEFIELD =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.FORCEFIELD, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<FireSigilEntity>> FIRE_SIGIL =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.FIRE_SIGIL, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<FrostSigilEntity>> FROST_SIGIL =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.FROST_SIGIL, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<LightningSigilEntity>> LIGHTNING_SIGIL =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.LIGHTNING_SIGIL, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<CombustionRuneEntity>> COMBUSTION_RUNE =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.COMBUSTION_RUNE, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<FireRingEntity>> RING_OF_FIRE =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.RING_OF_FIRE, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<HealAuraEntity>> HEALING_AURA =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.HEALING_AURA, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<ZombieSpawnerEntity>> ZOMBIE_SPAWNER =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.ZOMBIE_SPAWNER, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<RadiantTotemEntity>> RADIANT_TOTEM =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.RADIANT_TOTEM, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<WitheringTotemEntity>> WITHERING_TOTEM =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.WITHERING_TOTEM, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<IceSpikeEntity>> ICE_SPIKE =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.ICE_SPIKE, BlankRenderer::new);

    public static final DeferredHolder<EntityRendererProvider<?>, EntityRendererProvider<BoulderEntity>> BOULDER =
            ENTITY_RENDERERS.registerRenderer(WizardryEntities.BOULDER, BlankRenderer::new);

    // 块实体渲染器
    public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<ArcaneWorkbenchBlockEntity, ArcaneWorkbenchRenderState>> ARCANE_WORKBENCH = BLOCK_ENTITY_RENDERERS.registerRenderer(
            WizardryBlockEntities.ARCANE_WORKBENCH,
            ArcaneWorkbenchRender::new
    );
    public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<BookshelfBlockEntity, BookshelfRenderState>> BOOKSHELF = BLOCK_ENTITY_RENDERERS.registerRenderer(
            WizardryBlockEntities.BOOKSHELF,
            BookshelfRender::new
    );
    public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<ImbuementAltarBlockEntity, ImbuementAltarRenderState>> IMBUEMENT_ALTAR = BLOCK_ENTITY_RENDERERS.registerRenderer(
            WizardryBlockEntities.IMBUEMENT_ALTAR,
            ImbuementAltarRender::new
    );
    public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<LecternBlockEntity, LecternRenderState>> LECTERN = BLOCK_ENTITY_RENDERERS.registerRenderer(
            WizardryBlockEntities.LECTERN,
            LecternRender::new
    );

    public static void register(IEventBus eventBus) {
        ENTITY_RENDERERS.register(eventBus);
        BLOCK_ENTITY_RENDERERS.register(eventBus);
    }
    // @formatter:on
}
