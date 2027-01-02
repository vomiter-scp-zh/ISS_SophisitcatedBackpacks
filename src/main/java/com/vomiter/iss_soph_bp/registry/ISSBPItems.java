package com.vomiter.iss_soph_bp.registry;

import com.vomiter.iss_soph_bp.ISSBackpacks;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronItem;
import com.vomiter.iss_soph_bp.upgrade.alchemist_pump.AlchemistPumpItem;
import com.vomiter.iss_soph_bp.upgrade.alchemist_logistic.AlchemistLogisticItem;
import com.vomiter.iss_soph_bp.upgrade.inscription_table.InscriptionTableItem;
import com.vomiter.iss_soph_bp.upgrade.arcane_anvil.ArcaneAnvilItem;
import com.vomiter.iss_soph_bp.upgrade.scroll_forge.ScrollForgeItem;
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

    public static final DeferredHolder<Item, AlchemistLogisticItem> ALCHEMIST_LOGISTIC_UPGRADE =
            ITEMS.register("alchemist_logistic_upgrade", () -> new AlchemistLogisticItem(
                    Config.SERVER.maxUpgradesPerStorage));

    public static final DeferredHolder<Item, InscriptionTableItem> INSCRIPTION_TABLE_UPGRADE =
            ITEMS.register("inscription_table_upgrade", () -> new InscriptionTableItem(
                    Config.SERVER.maxUpgradesPerStorage));

    public static final DeferredHolder<Item, ArcaneAnvilItem> ARCANE_ANVIL_UPGRADE =
            ITEMS.register("arcane_anvil_upgrade", () -> new ArcaneAnvilItem(
                    Config.SERVER.maxUpgradesPerStorage));

    public static final DeferredHolder<Item, ScrollForgeItem> SCROLL_FORGE_UPGRADE =
            ITEMS.register("scroll_forge_upgrade", () -> new ScrollForgeItem(
                    Config.SERVER.maxUpgradesPerStorage));

}
