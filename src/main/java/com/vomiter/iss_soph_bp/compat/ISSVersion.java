package com.vomiter.iss_soph_bp.compat;

import net.neoforged.fml.loading.FMLLoader;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

public final class ISSVersion {
    private static final DefaultArtifactVersion ISS_4 = new DefaultArtifactVersion("1.21.1-4.0.0");

    private ISSVersion() {}

    // The loading list is populated before Mixin selects its targets.
    public static boolean isISS4() {
        var file = FMLLoader.getLoadingModList().getModFileById("irons_spellbooks");
        var version = file.getMods().stream()
                .filter(mod -> mod.getModId().equals("irons_spellbooks"))
                .findFirst().orElseThrow().getVersion();
        return version.compareTo(ISS_4) >= 0;
    }
}
