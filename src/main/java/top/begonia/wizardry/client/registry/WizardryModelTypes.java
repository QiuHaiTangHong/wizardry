package top.begonia.wizardry.client.registry;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.item.ItemModel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import top.begonia.wizardry.Wizardry;
import top.begonia.wizardry.client.model.item.RunestoneUnbakedItemModel;
import top.begonia.wizardry.client.model.item.SpellBookUnbakedItemModel;

public final class WizardryModelTypes {
    public static final DeferredRegister<MapCodec<? extends ItemModel.Unbaked>> ITEM_MODEL_TYPES = DeferredRegister.create(
            BuiltInClientRegistries.ITEM_MODEL_TYPE.key(),
            Wizardry.MODID
    );

    public static final DeferredHolder<MapCodec<? extends ItemModel.Unbaked>, MapCodec<RunestoneUnbakedItemModel>> RUNESTONE = ITEM_MODEL_TYPES.register(
            "runestone_item_model",
            () -> RunestoneUnbakedItemModel.CODEC
    );
    public static final DeferredHolder<MapCodec<? extends ItemModel.Unbaked>, MapCodec<SpellBookUnbakedItemModel>> SPELL_BOOK = ITEM_MODEL_TYPES.register(
            "spell_book_item_model",
            () -> SpellBookUnbakedItemModel.CODEC
    );

    public static void register(IEventBus eventBus) {
        ITEM_MODEL_TYPES.register(eventBus);
    }
}
