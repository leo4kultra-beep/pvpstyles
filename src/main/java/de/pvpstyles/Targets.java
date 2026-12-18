package de.pvpstyles;

import net.minecraft.item.Item;
import net.minecraft.item.Items;
import java.util.*;

public final class Targets {
    public static final String[] CATS = {"Crystal PvP", "Mace", "Waffen", "Rüstung", "Heilung", "Base"};
    public static final List<Target> ALL = new ArrayList<>();
    static final String[] MATS = {"wooden", "stone", "copper", "iron", "golden", "diamond", "netherite"};

    private static void add(String id, String cat, String label, Item icon, String... tex) {
        ALL.add(new Target(id, cat, label, icon, List.of(tex)));
    }
    private static String[] tools(String kind) {
        String[] r = new String[MATS.length];
        for (int i = 0; i < MATS.length; i++) r[i] = "item/" + MATS[i] + "_" + kind;
        return r;
    }
    private static void armor(String mat, Item icon) {
        String l = mat.substring(0, 1).toUpperCase() + mat.substring(1);
        add("armor_" + mat, "Rüstung", l + "-Rüstung", icon,
                "item/" + mat + "_helmet", "item/" + mat + "_chestplate", "item/" + mat + "_leggings", "item/" + mat + "_boots",
                "entity/equipment/humanoid/" + mat, "entity/equipment/humanoid_leggings/" + mat);
    }

    static {
        add("crystal", "Crystal PvP", "End Crystal", Items.END_CRYSTAL, "entity/end_crystal/end_crystal", "item/end_crystal");
        add("obsidian", "Crystal PvP", "Obsidian", Items.OBSIDIAN, "block/obsidian");
        add("anchor", "Crystal PvP", "Respawn Anchor", Items.RESPAWN_ANCHOR,
                "block/respawn_anchor_top", "block/respawn_anchor_top_off", "block/respawn_anchor_bottom",
                "block/respawn_anchor_side0", "block/respawn_anchor_side1", "block/respawn_anchor_side2",
                "block/respawn_anchor_side3", "block/respawn_anchor_side4");
        add("glowstone", "Crystal PvP", "Glowstone", Items.GLOWSTONE, "block/glowstone");
        add("tntcart", "Crystal PvP", "TNT-Minecart", Items.TNT_MINECART, "item/tnt_minecart");

        add("mace", "Mace", "Mace", Items.MACE, "item/mace");
        add("windcharge", "Mace", "Wind Charge", Items.WIND_CHARGE, "item/wind_charge");
        add("breeze", "Mace", "Breeze Rod", Items.BREEZE_ROD, "item/breeze_rod");

        add("swords", "Waffen", "Schwerter", Items.NETHERITE_SWORD, tools("sword"));
        add("axes", "Waffen", "Äxte", Items.NETHERITE_AXE, tools("axe"));
        add("spears", "Waffen", "Speere", Items.TRIDENT, tools("spear"));
        add("pickaxes", "Waffen", "Spitzhacken", Items.NETHERITE_PICKAXE, tools("pickaxe"));
        add("shovels", "Waffen", "Schaufeln", Items.NETHERITE_SHOVEL, tools("shovel"));

        armor("netherite", Items.NETHERITE_CHESTPLATE);
        armor("diamond", Items.DIAMOND_CHESTPLATE);
        armor("iron", Items.IRON_CHESTPLATE);

        add("gapple", "Heilung", "Goldener Apfel", Items.GOLDEN_APPLE, "item/golden_apple");
        add("totem", "Heilung", "Totem", Items.TOTEM_OF_UNDYING, "item/totem_of_undying");
        add("pearl", "Heilung", "Enderperle", Items.ENDER_PEARL, "item/ender_pearl");
        add("bow", "Heilung", "Bogen", Items.BOW, "item/bow", "item/bow_pulling_0", "item/bow_pulling_1", "item/bow_pulling_2");

        add("cobweb", "Base", "Cobweb", Items.COBWEB, "block/cobweb");
        add("bedrock", "Base", "Bedrock", Items.BEDROCK, "block/bedrock");
        add("crying", "Base", "Weinendes Obsidian", Items.CRYING_OBSIDIAN, "block/crying_obsidian");
        add("endstone", "Base", "Endstein", Items.END_STONE, "block/end_stone");
    }

    public static List<Target> in(int cat) {
        return ALL.stream().filter(t -> t.category().equals(CATS[cat])).toList();
    }
    public static Target byId(String id) {
        return ALL.stream().filter(t -> t.id().equals(id)).findFirst().orElse(null);
    }
}
