package top.begonia.wizardry.client.event;

import com.google.common.collect.ImmutableMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.api.client.WizardryClientApi;
import top.begonia.wizardry.api.client.constants.WizardryKeyMappings;
import top.begonia.wizardry.api.client.particle.CompositeParticle;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleFeatureRenderer;
import top.begonia.wizardry.api.client.particle.renderer.CompositeParticleGroup;
import top.begonia.wizardry.api.core.event.data.RegisterDataParserEvent;
import top.begonia.wizardry.api.core.event.data.RegisterDelegateUnbakedModelEvent;
import top.begonia.wizardry.client.data.definition.handbook.HandbookData;
import top.begonia.wizardry.client.data.parser.*;
import top.begonia.wizardry.client.gui.SpellHud;
import top.begonia.wizardry.client.handle.WizardryControlHandler;
import top.begonia.wizardry.client.model.armour.RobeArmourModel;
import top.begonia.wizardry.client.model.armour.SageArmourModel;
import top.begonia.wizardry.client.model.armour.WizardArmourModel;
import top.begonia.wizardry.client.model.block.RunestoneUnbakedBlockModel;
import top.begonia.wizardry.client.model.entity.HammerModel;
import top.begonia.wizardry.client.model.entity.IceBarrierModel;
import top.begonia.wizardry.client.model.entity.RemnantModel;
import top.begonia.wizardry.client.model.entity.WizardModel;
import top.begonia.wizardry.client.network.ClientPayloadHandler;
import top.begonia.wizardry.client.renderer.WizardryPotionRender;
import top.begonia.wizardry.client.util.EntityLayerLocations;
import top.begonia.wizardry.core.network.data.HandbookRecipesRequestPayload;
import top.begonia.wizardry.core.registry.WizardryItems;
import top.begonia.wizardry.core.registry.WizardryMobEffects;
import top.begonia.wizardry.core.util.ArmourHelper;

@EventBusSubscriber(modid = Wizardry.MODID, value = Dist.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.@NonNull RegisterLayerDefinitions event) {
        final CubeDeformation OUTER_ARMOR_DEFORMATION = new CubeDeformation(0.75F);
        final CubeDeformation INNER_ARMOR_DEFORMATION = new CubeDeformation(0.75f);
        ImmutableMap.Builder<ModelLayerLocation, LayerDefinition> result = ImmutableMap.builder();
        ArmourHelper.ModelLayers.WIZARD.putFrom(
                WizardArmourModel
                        .createArmorMeshSetExtension(INNER_ARMOR_DEFORMATION, OUTER_ARMOR_DEFORMATION)
                        .map(((meshDefinition, equipmentSlot) -> equipmentSlot == EquipmentSlot.LEGS
                                ? LayerDefinition.create(meshDefinition, 64, 32)
                                : LayerDefinition.create(meshDefinition, 64, 64))
                        ),
                result
        );
        ArmourHelper.ModelLayers.SAGE.putFrom(
                SageArmourModel
                        .createArmorMeshSetExtension(INNER_ARMOR_DEFORMATION, OUTER_ARMOR_DEFORMATION)
                        .map(((meshDefinition, equipmentSlot) -> equipmentSlot == EquipmentSlot.LEGS
                                ? LayerDefinition.create(meshDefinition, 64, 32)
                                : LayerDefinition.create(meshDefinition, 64, 64))
                        ),
                result
        );
        ArmourHelper.ModelLayers.ROBE.putFrom(
                RobeArmourModel
                        .createArmorMeshSetExtension(INNER_ARMOR_DEFORMATION, OUTER_ARMOR_DEFORMATION)
                        .map(((meshDefinition, equipmentSlot) -> equipmentSlot == EquipmentSlot.LEGS
                                ? LayerDefinition.create(meshDefinition, 64, 32)
                                : LayerDefinition.create(meshDefinition, 64, 64))
                        ),
                result
        );
        result.build().forEach((modelLayerLocation, layerDefinition) ->
                event.registerLayerDefinition(modelLayerLocation, () -> layerDefinition)
        );
        event.registerLayerDefinition(EntityLayerLocations.WIZARD_ENTITY, () -> WizardModel.createLayer(CubeDeformation.NONE));
        event.registerLayerDefinition(EntityLayerLocations.HAMMER_ENTITY, () -> HammerModel.createLayer(CubeDeformation.NONE));
        event.registerLayerDefinition(EntityLayerLocations.REMNANT_ENTITY, () -> RemnantModel.createLayer(CubeDeformation.NONE));
        event.registerLayerDefinition(EntityLayerLocations.ICE_BARRIER_ENTITY, () -> IceBarrierModel.createLayer(CubeDeformation.NONE));
    }

    @SubscribeEvent
    public static void onRenderGuiLayer(RenderHudLayerEvent.Post event) {
        SpellHud.onRenderGuiLayer(event);
    }

    @SubscribeEvent
    public static void onFrameGraphSetupEvent(@NonNull FrameGraphSetupEvent event) {
    }

    @SubscribeEvent
    public static void onRegisterParticleGroups(@NonNull RegisterParticleGroupsEvent event) {
        event.register(
                CompositeParticle.RENDER_TYPE,
                CompositeParticleGroup::new
        );
    }

    @SubscribeEvent
    public static void onRegisterFeatureRenderers(@NonNull RegisterFeatureRenderersEvent event) {
        event.register(
                CompositeParticleFeatureRenderer.TYPE,
                new CompositeParticleFeatureRenderer()
        );
    }

    @SubscribeEvent
    public static void onRegisterDelegateUnbakedModel(@NonNull RegisterDelegateUnbakedModelEvent event) {
        event.register(Identifier.fromNamespaceAndPath(Wizardry.MODID, "runestone_model"), RunestoneUnbakedBlockModel::new);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(@NonNull RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            @Override
            public @NonNull Model<?> getHumanoidArmorModel(@NonNull ItemStack itemStack, EquipmentClientInfo.@NonNull LayerType layerType, @NonNull Model original) {
                Equippable equippable = itemStack.get(DataComponents.EQUIPPABLE);
                if (equippable != null && equippable.assetId().isPresent()) {
                    Model<?> model = ArmourHelper.getModelLayer(equippable.assetId().get(), equippable.slot());
                    return model != null ? model : original;
                }
                return original;
            }
        }, WizardryItems.ARMOUR.get());
        for (DeferredHolder<MobEffect, ? extends MobEffect> effect : WizardryMobEffects.EFFECTS.getEntries()) {
            event.registerMobEffect(WizardryPotionRender.getInstance(), effect.get());
        }
    }

    @SubscribeEvent
    public static void onClientRegisterDataParserEvent(RegisterDataParserEvent.@NonNull ClientRegisterDataParserEvent event) {
        event.register(new BookshelfBookSettingsParser());
        event.register(new HandbookDataParser());
        event.register(new BookshelfModelParser());
        event.register(new ParticleParser());
        event.register(new SkinDataParser());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(ClientPlayerNetworkEvent.LoggingIn event) {
        ClientPayloadHandler.clearCache();
        WizardryClientApi.getInstance().getData(
                Identifier.fromNamespaceAndPath(Wizardry.MODID, "handbook"),
                HandbookData.class
        ).ifPresent(handbookData -> {
            if (Minecraft.getInstance().getConnection() != null) {
                Wizardry.LOGGER.info("正在向服务端发送手册配方同步请求...");
                ClientPacketDistributor.sendToServer(new HandbookRecipesRequestPayload(handbookData.recipes()));
            }
        });
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        WizardryKeyMappings.register(event);
    }

    @SubscribeEvent
    public static void onMouseScrollingEvent(InputEvent.MouseScrollingEvent event) {
        WizardryControlHandler.onMouseScrollingEvent(event);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        WizardryControlHandler.onClientTickEvent(event);
    }

    @SubscribeEvent
    public static void onPlayerTickPreEvent(PlayerTickEvent.@NonNull Pre event) {
        SpellHud.onPlayerTickPreEvent(event);
    }
}
