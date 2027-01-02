package fr.iglee42.evolvedmekanism.mixins.curios;

import fr.iglee42.evolvedmekanism.curios.CuriosHelper;
import fr.iglee42.evolvedmekanism.utils.ModsCompats;
import mekanism.common.inventory.container.item.PortableQIODashboardContainer;
import mekanism.common.inventory.container.slot.HotBarSlot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PortableQIODashboardContainer.class)
public class PortableQIODashboardContainerMixin {

    @Shadow(remap = false)
    protected ItemStack stack;

    @Shadow(remap = false)
    @Final
    protected InteractionHand hand;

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

    @Inject(method = "createHotBarSlot", at = @At("HEAD"), cancellable = true, remap = false)
    private void evolvedmekanism$createNormalSlotForCurio(Inventory inv, int index, int x, int y, CallbackInfoReturnable<HotBarSlot> cir){
        if (!ModsCompats.CURIOS.isLoaded()) return;
        if (hand == InteractionHand.MAIN_HAND && index == inv.selected && !stack.isEmpty() && CuriosHelper.isAvailableOutsideHand(inv.player, stack)) {
            cir.setReturnValue(new HotBarSlot(inv, index, x, y));
        }
    }
}
