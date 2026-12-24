package top.begonia.wizardry.client.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.client.model.conditional.DiscoveredConditional;
import top.begonia.wizardry.client.model.conditional.FestivalConditional;

public final class WizardryConditionalItemModelProperties {
    public static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_PROPS = DeferredRegister.create(
            BuiltInClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE.key(),
            Wizardry.MODID
    );

    public static final DeferredHolder<MapCodec<? extends ConditionalItemModelProperty>, MapCodec<FestivalConditional>> FESTIVE =
            CONDITIONAL_PROPS.register("festive", () -> FestivalConditional.CODEC);

    public static final DeferredHolder<MapCodec<? extends ConditionalItemModelProperty>, MapCodec<DiscoveredConditional>> DISCOVERED =
            CONDITIONAL_PROPS.register("discovered", () -> DiscoveredConditional.CODEC);

    public static void register(IEventBus eventBus) {
        CONDITIONAL_PROPS.register(eventBus);
    }
}
