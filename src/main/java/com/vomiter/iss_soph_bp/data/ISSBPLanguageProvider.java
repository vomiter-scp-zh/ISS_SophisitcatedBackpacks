package com.vomiter.iss_soph_bp.data;

import com.vomiter.iss_soph_bp.ISSBackpacks;
import com.vomiter.iss_soph_bp.registry.ISSBPItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ISSBPLanguageProvider extends LanguageProvider {
    private static final String GUI = "gui.iss_soph_bp.alchemist_cauldron";
    private final boolean traditionalChinese;

    public ISSBPLanguageProvider(PackOutput output, boolean traditionalChinese) {
        super(output, ISSBackpacks.MODID, traditionalChinese ? "zh_tw" : "en_us");
        this.traditionalChinese = traditionalChinese;
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.iss_soph_bp.upgrades",
                text("Spells, Spellbooks and Sophisticated Backpacks", "法術、法術書與精妙背包"));
        addItem(ISSBPItems.ALCHEMIST_CAULDRON_UPGRADE,
                text("Alchemist Cauldron Upgrade", "煉金坩堝升級"));
        add("item.iss_soph_bp.alchemist_cauldron_upgrade.tooltip",
                text("Stores up to four fluid types in a shared tank and processes Alchemist Cauldron recipes.",
                        "共用儲槽可存放最多四種液體，並自動處理煉金坩堝配方。"));
        addItem(ISSBPItems.ALCHEMIST_PUMP_UPGRADE,
                text("Alchemist Pump Upgrade", "煉金幫浦升級"));
        add("item.iss_soph_bp.alchemist_pump_upgrade.tooltip",
                text("Transfers fluids to and from the Alchemist Cauldron Upgrade.",
                        "可向煉金坩堝升級注入或取出液體。"));
        addItem(ISSBPItems.INSCRIPTION_TABLE_UPGRADE,
                text("Inscription Table Upgrade", "法術抄寫台升級"));
        add("item.iss_soph_bp.inscription_table_upgrade.tooltip",
                text("Adds and removes spells from spellbooks using scrolls.",
                        "使用卷軸將法術加入法術書，或將法術從法術書取出。"));
        add("gui.iss_soph_bp.inscription_table", text("Inscription Table", "法術抄寫台"));
        add("gui.iss_soph_bp.inscription_table.tooltip", text("Inscription Table", "法術抄寫台"));
        add("gui.iss_soph_bp.cauldron_tank.conflict",
                text("An Alchemist Cauldron Upgrade can be installed alongside at most one Tank Upgrade.",
                        "煉金坩堝升級最多只能與一個儲罐升級同時安裝。"));
        add(GUI + ".conflict", text("Only one Alchemist Cauldron can be installed.", "只能安裝一個煉金坩堝升級。"));
        add(GUI, text("Alchemist Cauldron", "煉金坩堝"));
        add(GUI + ".tooltip", text("Alchemist Cauldron", "煉金坩堝"));
        add(GUI + ".reagents", text("Reagents", "材料"));
        add(GUI + ".fill", text("Fill", "注液"));
        add(GUI + ".drain", text("Drain", "取液"));
        add(GUI + ".reagent_slot", text("Brewing reagent", "釀造材料"));
        add(GUI + ".fill_slot", text("Empty into the cauldron", "往坩堝注入液體"));
        add(GUI + ".drain_slot", text("Fill from the cauldron", "從坩堝裝取液體"));

        addItem(ISSBPItems.ARCANE_ANVIL_UPGRADE, text("Arcane Anvil Upgrade", "奧術鐵砧升級"));
        add("item.iss_soph_bp.arcane_anvil_upgrade.tooltip",
                text("Processes Arcane Anvil operations directly in the backpack.",
                        "直接在背包內使用奧術鐵砧加工物品。"));
        add("gui.iss_soph_bp.arcane_anvil", text("Arcane Anvil", "奧術鐵砧"));
        add("gui.iss_soph_bp.arcane_anvil.tooltip", text("Arcane Anvil", "奧術鐵砧"));
    }

    private String text(String english, String chinese) {
        return traditionalChinese ? chinese : english;
    }
}
