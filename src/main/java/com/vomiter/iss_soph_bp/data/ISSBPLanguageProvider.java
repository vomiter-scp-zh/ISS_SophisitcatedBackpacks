package com.vomiter.iss_soph_bp.data;

import com.vomiter.iss_soph_bp.ISSBackpacks;
import com.vomiter.iss_soph_bp.registry.ISSBPItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.data.LanguageProvider;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class ISSBPLanguageProvider extends LanguageProvider {

    private static final String GUI_AC = getGuiKey(ISSBPItems.ALCHEMIST_CAULDRON_UPGRADE);

    private final boolean traditionalChinese;

    public ISSBPLanguageProvider(PackOutput output, boolean traditionalChinese) {
        super(output, ISSBackpacks.MODID, traditionalChinese ? "zh_tw" : "en_us");
        this.traditionalChinese = traditionalChinese;
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.iss_soph_bp.upgrades",
                text("Spells, Spellbooks and Sophisticated Backpacks", "法術、法術書與精妙背包"));
        addUpgradeItemAndTabAndTooltip(ISSBPItems.ALCHEMIST_CAULDRON_UPGRADE,
                text("Alchemist Cauldron", "煉金坩堝"),
                text("Stores up to four fluid types in a shared tank and processes Alchemist Cauldron recipes.",
                        "共用儲槽可存放最多四種液體，並自動處理煉金坩堝配方。")
        );
        addUpgradeItemAndTabAndTooltip(ISSBPItems.ALCHEMIST_PUMP_UPGRADE,
                text("Alchemist Pump", "煉金幫浦"),
                text("Transfers fluids to and from the Alchemist Cauldron Upgrade.",
                        "可向煉金坩堝升級注入或取出液體。"));
        add("gui.iss_soph_bp.alchemist_pump.interact_with_backpack_item_inventory",
                text("Interact With Backpack Item Inventory", "與背包物品庫存互動"));
        add("gui.iss_soph_bp.alchemist_pump.do_not_interact_with_backpack_item_inventory",
                text("Do Not Interact With Backpack Item Inventory", "不與背包物品庫存互動"));
        addUpgradeItemAndTabAndTooltip(ISSBPItems.ALCHEMIST_LOGISTIC_UPGRADE,
                text("Alchemist Logistics", "煉金物流"),
                text("Transfers reagents between the backpack and its Alchemist Cauldron.",
                        "在背包與其煉金坩堝之間搬運釀造材料。"));
        add("gui.iss_soph_bp.alchemist_logistic.input", text("Input into cauldron", "輸入坩堝"));
        add("gui.iss_soph_bp.alchemist_logistic.output", text("Output from cauldron", "從坩堝輸出"));
        addUpgradeItemAndTabAndTooltip(ISSBPItems.INSCRIPTION_TABLE_UPGRADE,
                text("Inscription Table", "法術抄寫"),
                text("Adds and removes spells from spellbooks using scrolls.",
                        "使用卷軸將法術加入法術書，或將法術從法術書取出。")
        );

        add("gui.iss_soph_bp.cauldron_tank.conflict",
                text("An Alchemist Cauldron Upgrade can be installed alongside at most one Tank Upgrade.",
                        "煉金坩堝升級最多只能與一個儲罐升級同時安裝。"));

        add(GUI_AC + ".conflict", text("Only one Alchemist Cauldron can be installed.", "只能安裝一個煉金坩堝升級。"));
        add(GUI_AC + ".reagents", text("Reagents", "材料"));
        add(GUI_AC + ".fill", text("Fill", "注液"));
        add(GUI_AC + ".drain", text("Drain", "取液"));
        add(GUI_AC + ".reagent_slot", text("Brewing reagent", "釀造材料"));
        add(GUI_AC + ".fill_slot", text("Empty into the cauldron", "往坩堝注入液體"));
        add(GUI_AC + ".drain_slot", text("Fill from the cauldron", "從坩堝裝取液體"));

        addUpgradeItemAndTabAndTooltip(ISSBPItems.ARCANE_ANVIL_UPGRADE,
                text("Arcane Anvil", "奧術鐵砧"),
                text("Processes Arcane Anvil operations directly in the backpack.",
                        "直接在背包內使用奧術鐵砧加工物品。")
        );

        addUpgradeItemAndTabAndTooltip(ISSBPItems.SCROLL_FORGE_UPGRADE,
                text("Scroll Forge", "卷軸撰寫"),
                text("Make scrolls directly in the backpack.", "直接在背包內撰寫卷軸")
        );
    }

    private void addUpgradeItemAndTabAndTooltip(Supplier<? extends Item> itemSupplier, String name, String tooltip) {
        Item item = itemSupplier.get();
        add(item, name + getUpgradeName());
        add(item.getDescriptionId() + ".tooltip", tooltip);
        String guiKey = getGuiKey(itemSupplier);
        add(guiKey, name);
        add(guiKey + ".tooltip", name);
    }

    public static @NotNull String getGuiKey(Supplier<? extends Item> itemSupplier) {
        String guiKey = itemSupplier.get().getDescriptionId()
                .replaceFirst("^item\\.", "gui.")
                .replaceFirst("_upgrade$", "");
        return guiKey;
    }

    private String getUpgradeName(){
        return traditionalChinese? "升級": " Upgrade";
    }

    private String text(String english, String chinese) {
        return traditionalChinese ? chinese : english;
    }
}
