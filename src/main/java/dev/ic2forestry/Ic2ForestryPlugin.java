package dev.ic2forestry;

import forestry.api.circuits.ForestryCircuitLayouts;
import forestry.api.farming.ForestryFarmTypes;
import forestry.api.plugin.ICircuitRegistration;
import forestry.api.plugin.IFarmingRegistration;
import forestry.api.plugin.IForestryPlugin;
import forestry.core.features.CoreItems;
import forestry.core.items.definitions.EnumElectronTube;
import forestry.farming.circuits.CircuitFarmLogic;
import forestry.farming.logic.farmables.FarmableSapling;
import ic2.core.platform.registries.IC2Blocks;
import ic2.core.platform.registries.IC2Items;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Found by Forestry through META-INF/services. */
public class Ic2ForestryPlugin implements IForestryPlugin {
    public static final ResourceLocation RUBBER = new ResourceLocation(Ic2Forestry.ID, "rubber");

    @Override
    public ResourceLocation id() {
        return new ResourceLocation(Ic2Forestry.ID, "plugin");
    }

    @Override
    public void registerCircuits(ICircuitRegistration circuits) {
        // Rubber electron tube -> manual rubber farm, as in Forestry 1.7.10
        circuits.registerCircuit(ForestryCircuitLayouts.MANUAL_FARM,
                CoreItems.ELECTRON_TUBES.stack(EnumElectronTube.RUBBER, 1),
                new CircuitFarmLogic("ic2forestry.manual_rubber", RUBBER, true));
    }

    @Override
    public void registerFarming(IFarmingRegistration farming) {
        farming.createFarmType(RUBBER, FarmLogicRubber::new, new ItemStack(IC2Items.STICKY_RESIN))
                .setFertilizerConsumption(40)
                .setWaterConsumption(hydration -> (int) (5.0F * hydration))
                .addProduct(new ItemStack(IC2Items.STICKY_RESIN));

        // IC2 crops are served by the manual orchard (copper tube)
        farming.modifyFarmType(ForestryFarmTypes.ORCHARD,
                orchard -> orchard.addFarmable(new FarmableIc2Crop()));

        // Rubber sapling in the tree farm, resin counts as windfall
        farming.modifyFarmType(ForestryFarmTypes.ARBOREAL,
                arboreal -> arboreal.addWindfallFarmable(IC2Blocks.RUBBER_SAPLING.m_5456_(), FarmableSapling::new,
                        sapling -> sapling.addWindfall(IC2Items.STICKY_RESIN)));
    }
}
