package com.example.mobdrops.gui;

import com.example.mobdrops.model.DropEntry;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class Gui {

    private Gui() {
    }

    public static String c(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    /** 12.50 -> "12.5", 10.0 -> "10" */
    public static String fmt(double d) {
        double r = Math.round(d * 100.0) / 100.0;
        return BigDecimal.valueOf(r).stripTrailingZeros().toPlainString();
    }

    public static ItemStack item(Material mat, String name, String... lore) {
        ItemStack it = new ItemStack(mat);
        ItemMeta meta = it.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§r" + c(name));
            if (lore.length > 0) {
                List<String> l = new ArrayList<>();
                for (String s : lore) {
                    l.add("§r" + c(s));
                }
                meta.setLore(l);
            }
            meta.addItemFlags(ItemFlag.values());
            it.setItemMeta(meta);
        }
        return it;
    }

    public static ItemStack pane() {
        return item(Material.GRAY_STAINED_GLASS_PANE, " ");
    }

    public static void fill(Inventory inv, int from, int to, ItemStack it) {
        for (int i = from; i <= to; i++) {
            inv.setItem(i, it.clone());
        }
    }

    public static String itemName(ItemStack it) {
        ItemMeta m = it.getItemMeta();
        if (m != null && m.hasDisplayName()) {
            return m.getDisplayName();
        }
        return it.getType().name().toLowerCase().replace('_', ' ');
    }

    /** 드랍 항목을 GUI에 보여줄 아이콘 (원래 아이템 + 설명 추가) */
    public static ItemStack entryIcon(DropEntry e, String... footer) {
        ItemStack it = e.item.clone();
        it.setAmount(1);
        ItemMeta meta = it.getItemMeta();
        if (meta == null) {
            return it;
        }
        List<String> lore = meta.hasLore() && meta.getLore() != null ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.add("§r");
        lore.add(c("&8--------------------"));
        lore.add(c("&7드랍 확률: &e" + fmt(e.chance) + "%"));
        lore.add(c("&7드랍 수량: &f" + e.min + (e.max != e.min ? " ~ " + e.max : "")));
        lore.add(c("&7플레이어 처치 시에만: " + (e.playerKillOnly ? "&a예" : "&c아니오")));
        lore.add(c("&7약탈 보너스: " + (e.looting ? "&a적용" : "&c미적용")));
        for (String f : footer) {
            lore.add(c(f));
        }
        meta.setLore(lore);
        it.setItemMeta(meta);
        return it;
    }
}
