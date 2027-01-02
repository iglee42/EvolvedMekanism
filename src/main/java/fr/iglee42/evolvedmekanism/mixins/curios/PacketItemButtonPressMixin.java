package fr.iglee42.evolvedmekanism.mixins.curios;

import fr.iglee42.evolvedmekanism.curios.CuriosHelper;
import mekanism.common.item.interfaces.IGuiItem;
import mekanism.common.network.to_server.button.PacketItemButtonPress;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = PacketItemButtonPress.class, remap = false)
public class PacketItemButtonPressMixin {

    @ModifyVariable(method = "handle", at = @At("STORE"), ordinal = 0)
    private ItemStack evolvedmekanism$fromCurios(ItemStack stack, IPayloadContext context) {
        PacketItemButtonPress self = (PacketItemButtonPress) (Object) this;
        return CuriosHelper.resolveFromHandOrCurio(context.player(), self.hand(),
                held -> held.getItem() instanceof IGuiItem);
    }
}