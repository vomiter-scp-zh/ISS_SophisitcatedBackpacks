package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class AlchemistCauldronParticleHelper {

    public static int getAverageWaterColor(AlchemistCauldronWrapper wrapper){
        return 0;
    }

    public static Vec3 getParticleCenter(Level level, Entity entity){
        return Vec3.ZERO;
    }

    public static Vec3 getParticleCenter(Level level, BlockState state){
        return Vec3.ZERO;
    }

    public interface ITintedBackpackParticle{
        Vector3f issbp$getTint();
        void issbp$setTint(Vector3f tint);
    }
}
