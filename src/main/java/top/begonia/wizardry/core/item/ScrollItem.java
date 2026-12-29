package top.begonia.wizardry.core.item;

import net.minecraft.ChatFormatting;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import org.jspecify.annotations.NonNull;
import top.begonia.wizardry.api.client.WizardryClientApi;
import top.begonia.wizardry.api.core.event.SpellCastEvent;
import top.begonia.wizardry.api.core.item.ISpellCastingItem;
import top.begonia.wizardry.api.core.item.IWorkbenchItem;
import top.begonia.wizardry.core.data.constant.definition.spell.part.SpellContext;
import top.begonia.wizardry.core.data.runtime.SpellContextFlow;
import top.begonia.wizardry.core.registry.WizardryComponents;
import top.begonia.wizardry.core.registry.WizardryParticles;
import top.begonia.wizardry.core.registry.WizardrySpells;
import top.begonia.wizardry.core.spell.AbstractSpell;
import top.begonia.wizardry.core.util.ItemStackHelper;

import java.util.function.Consumer;

public class ScrollItem extends Item implements ISpellCastingItem, IWorkbenchItem {
    public static final int CASTING_TIME = 120;

    public ScrollItem(Properties properties) {
        super(properties);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(@NonNull ItemStack itemStack, @NonNull TooltipContext context, @NonNull TooltipDisplay display, @NonNull Consumer<Component> builder, @NonNull TooltipFlag tooltipFlag) {
        AbstractSpell spell = this.getCurrentSpell(itemStack);
        builder.accept(spell.getTier().getDisplayName().withStyle(ChatFormatting.GRAY));
        builder.accept(spell.getElement().getDisplayName().withStyle(ChatFormatting.GRAY));
        builder.accept(spell.getType().getDisplayName().withStyle(ChatFormatting.GRAY));
        super.appendHoverText(itemStack, context, display, builder, tooltipFlag);
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        ItemStack handItem = player.getItemInHand(hand);
        AbstractSpell spell = this.getCurrentSpell(handItem);
        SpellContextFlow spellContextFlow = SpellContextFlow.create();
        if (level instanceof ClientLevel clientLevel) {
            Vec3 start = player.getEyePosition();
            Vec3 direction = player.getViewVector(0);
            double range = 100.0D;
            Vec3 end = start.add(direction.scale(range));

            BlockHitResult hit = level.clip(new ClipContext(
                    start,
                    end,
                    ClipContext.Block.OUTLINE,
                    ClipContext.Fluid.NONE,
                    player
            ));

            if (hit.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = hit.getBlockPos();
                double cx = pos.getX() + 0.5;
                double cy = pos.getY() + 0.5;
                double cz = pos.getZ() + 0.5;
                for (int i = 0; i < 10; i++) {
                    double vx = (Math.random() - 0.5) * 0.3;
                    double vy = Math.random() * 0.3 + 0.1;
                    double vz = (Math.random() - 0.5) * 0.3;

                    WizardryClientApi.getParticle(
                            clientLevel,
                            WizardryParticles.ICE.get(),
                            cx + (Math.random() - 0.5) * 0.4,
                            cy + 1.0,
                            cz + (Math.random() - 0.5) * 0.4
                    ).ifPresent(p -> p.setScale(8)
                            .color(0xffffff)
                            .time(40)
                            .speed(vx, vy, vz));
                }
            }
        }
        return InteractionResult.SUCCESS;
//        if (this.canCast(handItem, spell, player, hand, 0, spellContextFlow)) {
//            if (spell.isContinuous) {
//
//            } else if (this.cast(handItem, spell, player, hand, 0, spellContextFlow.packing())) {
//                return InteractionResult.SUCCESS;
//            }
//        }
//        return InteractionResult.PASS;
    }

    @Override
    public @NonNull AbstractSpell getCurrentSpell(@NonNull ItemStack stack) {
        return stack.getOrDefault(WizardryComponents.SPELL, WizardrySpells.NONE).value();
    }

    @Override
    public boolean isFoil(@NonNull ItemStack stack) {
        return true;
    }

    @Override
    public @NonNull Component getName(@NonNull ItemStack stack) {
        return ItemStackHelper.getScrollDisplayName(stack);
    }

    @Override
    public boolean showSpellHUD(Player player, ItemStack stack) {
        return false;
    }

    @Override
    public boolean canCast(ItemStack stack, AbstractSpell spell, Player caster, InteractionHand hand, int castingTick, SpellContextFlow spellContextFlow) {
        if (castingTick == 0) {
            return !NeoForge.EVENT_BUS.post(new SpellCastEvent.Pre(SpellCastEvent.Source.SCROLL, spell, caster, spellContextFlow)).isCanceled();
        } else {
            return !NeoForge.EVENT_BUS.post(new SpellCastEvent.Tick(SpellCastEvent.Source.SCROLL, spell, caster, spellContextFlow, castingTick)).isCanceled();
        }
    }

    @Override
    public boolean cast(ItemStack stack, @NonNull AbstractSpell spell, @NonNull Player caster, InteractionHand hand, int castingTick, SpellContext spellContext) {
        Level level = caster.level();

        if (level.isClientSide() && !spell.isContinuous && spell.requiresPacket()) {
            return false;
        }
        if (spell.cast(level, caster, hand, castingTick, spellContext)) {

            if (castingTick == 0) {
                NeoForge.EVENT_BUS.post(new SpellCastEvent.Post(SpellCastEvent.Source.SCROLL, spell, caster, spellContext));
            }

            if (!level.isClientSide()) {
//                if (!spell.isContinuous && spell.requiresPacket()) {
//                    IMessage msg = new PacketCastSpell.Message(caster.getEntityId(), hand, spell, modifiers);
//                    WizardryPacketHandler.net.sendToDimension(msg, world.provider.getDimension());
//                }

                if (!spell.isContinuous && !caster.isCreative()) {
                    stack.shrink(1);
                }

                if (!spell.isContinuous && !caster.isCreative()) {
                    caster.getCooldowns().addCooldown(stack, spell.getCooldown());
                }
            }

            return true;
        }
        return false;
    }

    @Override
    public int getSpellSlotCount(ItemStack stack) {
        return 0;
    }

    @Override
    public boolean onApplyButtonPressed(Player player, Slot centre, Slot crystals, Slot upgrade, Slot[] spellBooks) {
        return false;
    }

    @Override
    public boolean showTooltip(ItemStack stack) {
        return false;
    }
}
