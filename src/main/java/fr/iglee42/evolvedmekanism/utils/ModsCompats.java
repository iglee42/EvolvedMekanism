package fr.iglee42.evolvedmekanism.utils;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.LoadingModList;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public enum ModsCompats {

    MEKANISMGENERATORS("tiles.TileEntitySolarGeneratorMixin","tiles.TileEntitySolarGeneratorAccessor",
            "tiles.TileEntityAdvancedSolarGeneratorMixin"),

    MEKANISMTOOLS("client.ShieldTexturesMixin","client.ToolsRenderMekanismShieldItemMixin"),

    MEKAWEAPONS,

    CURIOS("curios.LivingEntityElytraMixin", "curios.PlayerFallFlyingMixin", "curios.HumanoidArmorLayerMixin",
            "curios.LocalPlayerFallFlyingMixin", "curios.ElytraLayerMixin", "curios.MekanismItemContainerMixin",
            "curios.PortableQIODashboardContainerMixin", "curios.PacketPortableTeleporterTeleportMixin",
            "curios.PacketSetItemFrequencyMixin", "curios.PacketItemGuiInteractMixin", "curios.PacketItemButtonPressMixin");
    private final String[] mixinClasses;

    ModsCompats(String... mixinClasses) {
        this.mixinClasses = Arrays.stream(mixinClasses).map(s->"fr.iglee42.evolvedmekanism.mixins."+s).toArray(String[]::new);
    }

    public List<String> getMixinClasses() {
        return Arrays.asList(mixinClasses);
    }

    public String getModId() {
        return name().toLowerCase();
    }

    public boolean isLoaded() {
        return ModList.get() != null ? ModList.get().isLoaded(getModId())
                : LoadingModList.get().getMods().stream()
                        .anyMatch(mod -> mod.getModId().equals(getModId()));
    }

    public static List<String> getAllMixinsClasses() {
        List<String> mixins = new ArrayList<>();
        Arrays.stream(values())
                .forEach(m -> m.getMixinClasses().forEach(mixins::add));
        return mixins;
    }
}
