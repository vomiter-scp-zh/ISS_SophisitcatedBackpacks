package com.vomiter.iss_soph_bp;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;

@Mod(ISSBackpacks.MODID)
public class ISSBackpacks {
    public static final String MODID = "iss_soph_bp";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ISSBackpacks(IEventBus modEventBus, ModContainer modContainer) {
    }
}
