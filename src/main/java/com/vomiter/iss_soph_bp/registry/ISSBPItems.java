package com.vomiter.iss_soph_bp.registry;

import com.vomiter.iss_soph_bp.ISSBackpacks;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronItem;
import com.vomiter.iss_soph_bp.upgrade.alchemist_pump.AlchemistPumpItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;

public class ISSBPItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ISSBackpacks.MODID);

    public static final DeferredHolder<Item, AlchemistCauldronItem> ALCHEMIST_CAULDRON_UPGRADE =
            ITEMS.register("alchemist_cauldron_upgrade", () -> new AlchemistCauldronItem(
                    Config.SERVER.maxUpgradesPerStorage, Config.SERVER.tankUpgrade));

    public static final DeferredHolder<Item, AlchemistPumpItem> ALCHEMIST_PUMP_UPGRADE =
            ITEMS.register("alchemist_pump_upgrade", () -> new AlchemistPumpItem(
                    Config.SERVER.pumpUpgrade, Config.SERVER.maxUpgradesPerStorage));
}
