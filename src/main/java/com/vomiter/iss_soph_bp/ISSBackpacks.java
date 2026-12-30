package com.vomiter.iss_soph_bp;

import com.mojang.logging.LogUtils;
import com.vomiter.iss_soph_bp.data.ISSBPDataGenerators;
import com.vomiter.iss_soph_bp.registry.ISSBPContainers;
import com.vomiter.iss_soph_bp.registry.ISSBPCreativeTabs;
import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import com.vomiter.iss_soph_bp.registry.ISSBPItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

@Mod(ISSBackpacks.MODID)
public class ISSBackpacks {
    public static final String MODID = "iss_soph_bp";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ISSBackpacks(IEventBus modEventBus, ModContainer modContainer) {
        ISSBPDataComponents.COMPONENTS.register(modEventBus);
        ISSBPItems.ITEMS.register(modEventBus);
        ISSBPCreativeTabs.TABS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ISSBPDataGenerators::gatherData);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ISSBPContainers::registerContainer);
    }

    /*
     * TODO:
     *  Alchemist Pump, directly interact with AC upgrade, basically advanced pump
     *   extra feature: draw from/put into the tank upgrade of the same backpack
     *  Advanced Pump, use cauldron empty recipe to support fluid filters
     *  Normal Pump do not work with AC upgrade
     *
     * TODO:
     *  Scroll Recycling, tab with buttons, mode selection -> {All recycle, No recycle, Recycle Based On School Type, Recycle Based On Rarity, Custom}, Custom filter logic button -> new menu
     *   -> {Filter by School Type, Filter by Rarity, Filter by Spell}
     *   new menu having buttons of different school types,
     *   opening a menu having different buttons for different spell
     *   -> menu having buttons for different rarity and each can be toggled to be X/V
     *
     *
     */
}
