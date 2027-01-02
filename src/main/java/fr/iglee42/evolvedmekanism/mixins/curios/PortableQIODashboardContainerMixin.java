package fr.iglee42.evolvedmekanism.mixins.curios;

import fr.iglee42.evolvedmekanism.curios.CuriosHelper;
import fr.iglee42.evolvedmekanism.utils.ModsCompats;
import mekanism.common.content.qio.IQIOCraftingWindowHolder;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.inventory.container.SelectedWindowData;
import mekanism.common.inventory.container.item.PortableQIODashboardContainer;
import mekanism.common.inventory.container.slot.HotBarSlot;
import mekanism.common.network.to_client.qio.BulkQIOData;
import mekanism.common.registration.impl.ContainerTypeRegistryObject;
import mekanism.common.registries.MekanismDataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PortableQIODashboardContainer.class, remap = false)
public abstract class PortableQIODashboardContainerMixin extends QIOItemViewerContainer {

    @Shadow
    protected ItemStack stack;

    @Shadow
    @Final
    protected InteractionHand hand;

    protected PortableQIODashboardContainerMixin(ContainerTypeRegistryObject<?> type, int id, Inventory inv, boolean remote, IQIOCraftingWindowHolder craftingWindowHolder, BulkQIOData itemData, CachedSearchData searchData, CachedSortingData sortingData, @Nullable SelectedWindowData selectedWindow) {
        super(type, id, inv, remote, craftingWindowHolder, itemData, searchData, sortingData, selectedWindow);
    }

    @Redirect(method = "stillValid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack evolvedmekanism$heldOrCurio(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.isEmpty() && (stack.isEmpty() || held.is(stack.getItem()))) {
            return held;
        }
        if (ModsCompats.CURIOS.isLoaded() && !stack.isEmpty() && CuriosHelper.isAvailableOutsideHand(player, stack)) {
            return stack;
        }
        return held;
    }

    @Inject(method = "createHotBarSlot", at = @At("HEAD"), cancellable = true)
    private void evolvedmekanism$createNormalSlotForCurio(Inventory inv, int index, int x, int y, CallbackInfoReturnable<HotBarSlot> cir){
        if (!ModsCompats.CURIOS.isLoaded()) return;
        if (hand == InteractionHand.MAIN_HAND && index == inv.selected && !stack.isEmpty() && CuriosHelper.isAvailableOutsideHand(inv.player, stack)) {
            cir.setReturnValue(new HotBarSlot(inv, index, x, y));
        }
    }

    @Inject(method = "shiftClickIntoFrequency", at = @At("HEAD"), cancellable = true)
    private void evolvedmekanism$shiftClickIntoFrequencyForCurio(CallbackInfoReturnable<Boolean> cir) {
        if (!ModsCompats.CURIOS.isLoaded()) return;
        if (hand == InteractionHand.MAIN_HAND && !stack.isEmpty() && CuriosHelper.isAvailableOutsideHand(inv.player, stack)) {
            ItemStack curioStack = CuriosHelper.findFirst(inv.player, stack.getItem());
            if (!curioStack.isEmpty())
                cir.setReturnValue(curioStack.getOrDefault(MekanismDataComponents.INSERT_INTO_FREQUENCY, true));
        }
    }
}
