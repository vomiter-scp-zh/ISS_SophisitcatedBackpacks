package com.vomiter.iss_soph_bp.data;

import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ISSBPDataGenerators {
    private ISSBPDataGenerators() {
    }

    public static void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var lookup = event.getLookupProvider();
        var existingFiles = event.getExistingFileHelper();

        generator.addProvider(event.includeServer(), new ISSBPItemTagsProvider(output, lookup, existingFiles));
        generator.addProvider(event.includeServer(), new ISSBPRecipeProvider(output, lookup));
        generator.addProvider(event.includeClient(), new ISSBPItemModelProvider(output, existingFiles));
        generator.addProvider(event.includeClient(), new ISSBPLanguageProvider(output, false));
        generator.addProvider(event.includeClient(), new ISSBPLanguageProvider(output, true));
    }
}
