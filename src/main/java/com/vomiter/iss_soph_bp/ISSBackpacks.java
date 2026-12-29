package com.vomiter.iss_soph_bp;

import com.mojang.logging.LogUtils;
import com.vomiter.iss_soph_bp.data.ISSBPDataGenerators;
import com.vomiter.iss_soph_bp.registry.ISSBPContainers;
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
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ISSBPDataGenerators::gatherData);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ISSBPContainers::registerContainer);
    }
}
