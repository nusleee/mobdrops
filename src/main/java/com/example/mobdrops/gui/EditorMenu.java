package com.example.mobdrops.gui;

import com.example.mobdrops.MobDropsPlugin;
import com.example.mobdrops.MobKeys;
import com.example.mobdrops.model.DropEntry;
import com.example.mobdrops.model.DropTable;
import com.example.mobdrops.model.RollContext;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

/** 한 몹의 드랍 테이블 편집 화면 */
public class EditorMenu extends Menu {

    private static final int MAX_ENTRIES = 45;

    private final MobDropsPlugin plugin;
    private final String key;
    private final Menu parent;

    public EditorMenu(MobDropsPlugin plugin, String key, Menu parent) {
        this.plugin = plugin;
        this.key = key;
        this.parent = parent;
        String name = MobKeys.name(key);
        if (name.length() > 24) {
            name = name.substring(0, 24);
        }
        this.inv = Bukkit.createInventory(this, 54, Gui.c("&8드랍 편집: " + name));
        render();
    }

    @Override
    public void refresh() {
        render();
    }

    private void render() {
        inv.clear();
        DropTable t = plugin.store().get(key);
        List<DropEntry> entries = t == null ? List.of() : t.entries;
        for (int i = 0; i < Math.min(MAX_ENTRIES, entries.size()); i++) {
            inv.setItem(i, Gui.entryIcon(entries.get(i), "", "&e클릭: 상세 설정"));
        }

        Gui.fill(inv, 45, 53, Gui.pane());
        inv.setItem(45, Gui.item(Material.OAK_DOOR, "&c뒤로가기"));
        inv.setItem(46, Gui.item(Material.BOOK, "&b" + MobKeys.name(key),
                "&7종류: " + (MobKeys.isMythic(key) ? "&dMythicMobs" : "&f바닐라"),
                "&7드랍 항목: &e" + entries.size() + "&7 / " + MAX_ENTRIES,
                "",
                "&a아이템 추가 방법",
                "&7내 인벤토리의 아이템을 클릭하거나,",
                "&7아이템을 들고 위쪽 빈 칸을 클릭하세요.",
                "&7(내 아이템은 사라지지 않아요)"));

        boolean enabled = t == null || t.enabled;
        inv.setItem(47, Gui.item(enabled ? Material.LIME_DYE : Material.GRAY_DYE,
                enabled ? "&a드랍 테이블: 활성" : "&c드랍 테이블: 비활성",
                "&7끄면 설정은 유지한 채 드랍만 멈춰요.", "", "&e클릭: 켜기/끄기"));

        boolean replace = t != null && t.replaceDefault;
        inv.setItem(48, Gui.item(replace ? Material.HOPPER : Material.CHEST_MINECART,
                replace ? "&6기본 드랍 제거: 켜짐" : "&7기본 드랍 제거: 꺼짐",
                "&7켜면 이 몹이 원래 떨구던 아이템을",
                "&7없애고 아래 설정한 드랍만 나와요.", "", "&e클릭: 켜기/끄기"));

        inv.setItem(50, Gui.item(Material.TARGET, "&d드랍 테스트",
                "&e좌클릭: 내 발밑에 1회 굴려서 드랍",
                "&e우클릭: 1000번 처치 시뮬레이션 통계"));

        inv.setItem(53, Gui.item(Material.LAVA_BUCKET, "&4이 테이블 삭제",
                "&7모든 드랍 설정이 사라져요!", "", "&cShift+클릭: 삭제"));
    }

    private void addItem(Player p, ItemStack src) {
        if (src == null || src.getType().isAir()) {
            return;
        }
        DropTable t = plugin.store().getOrCreate(key);
        if (t.entries.size() >= MAX_ENTRIES) {
            p.sendMessage(plugin.msg("&c드랍 항목은 최대 " + MAX_ENTRIES + "개까지만 추가할 수 있어요."));
            return;
        }
        t.entries.add(new DropEntry(src));
        plugin.store().save();
        render();
        p.sendMessage(plugin.msg("&a" + Gui.itemName(src) + " &a추가! (기본 확률 10%) 아이템을 클릭해서 확률을 조정하세요."));
    }

    @Override
    public void onBottomClick(InventoryClickEvent e, Player p) {
        addItem(p, e.getCurrentItem());
    }

    @Override
    public void onClick(InventoryClickEvent e, Player p) {
        int slot = e.getRawSlot();
        ItemStack cursor = e.getCursor();

        if (slot < MAX_ENTRIES) {
            if (cursor != null && !cursor.getType().isAir()) {
                addItem(p, cursor);
                return;
            }
            DropTable t = plugin.store().get(key);
            if (t != null && slot < t.entries.size()) {
                new DetailMenu(plugin, key, slot, this).open(p);
            }
            return;
        }

        switch (slot) {
            case 45 -> {
                if (parent != null) {
                    parent.reopen(p);
                } else {
                    p.closeInventory();
                }
            }
            case 47 -> {
                DropTable t = plugin.store().getOrCreate(key);
                t.enabled = !t.enabled;
                plugin.store().save();
                render();
            }
            case 48 -> {
                DropTable t = plugin.store().getOrCreate(key);
                t.replaceDefault = !t.replaceDefault;
                plugin.store().save();
                render();
            }
            case 50 -> test(p, e.isRightClick());
            case 53 -> {
                if (e.isShiftClick()) {
                    plugin.store().remove(key);
                    plugin.store().save();
                    p.sendMessage(plugin.msg("&a'" + key + "' 드랍 테이블을 삭제했어요."));
                    if (parent != null) {
                        parent.reopen(p);
                    } else {
                        p.closeInventory();
                    }
                } else {
                    p.sendMessage(plugin.msg("&c삭제하려면 Shift+클릭 하세요."));
                }
            }
            default -> {
            }
        }
    }

    private void test(Player p, boolean simulate) {
        DropTable t = plugin.store().get(key);
        if (t == null || t.entries.isEmpty()) {
            p.sendMessage(plugin.msg("&c테스트할 드랍 항목이 없어요."));
            return;
        }
        RollContext ctx = plugin.context(0, true);
        if (!simulate) {
            List<ItemStack> drops = t.roll(ctx);
            if (drops.isEmpty()) {
                p.sendMessage(plugin.msg("&7이번에는 아무것도 드랍되지 않았어요. (꽝)"));
                return;
            }
            for (ItemStack s : drops) {
                p.getWorld().dropItemNaturally(p.getLocation(), s);
            }
            p.sendMessage(plugin.msg("&a테스트 드랍! " + drops.size() + "스택이 떨어졌어요."));
        } else {
            int n = 1000;
            long[][] stats = t.simulate(n, ctx);
            p.sendMessage(plugin.msg("&6시뮬레이션 결과 &7(" + n + "번 처치, 약탈 0, 전역 배율 "
                    + Gui.fmt(ctx.multiplier()) + "x)"));
            for (int i = 0; i < t.entries.size(); i++) {
                DropEntry en = t.entries.get(i);
                double rate = stats[i][0] * 100.0 / n;
                double avg = stats[i][1] / (double) n;
                p.sendMessage(Gui.c("&7 - &f" + Gui.itemName(en.item) + "&7: 실제 드랍률 &e"
                        + Gui.fmt(rate) + "%&7, 처치당 평균 &e" + Gui.fmt(avg) + "&7개"));
            }
        }
    }
}
