package com.example.mobdrops.gui;

import com.example.mobdrops.MobDropsPlugin;
import com.example.mobdrops.model.DropEntry;
import com.example.mobdrops.model.DropTable;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

/** 드랍 항목 하나의 상세 설정 (확률 / 수량 / 옵션) */
public class DetailMenu extends Menu {

    private static final int MAX_AMOUNT = 64;

    private final MobDropsPlugin plugin;
    private final String key;
    private final int index;
    private final Menu parent;

    public DetailMenu(MobDropsPlugin plugin, String key, int index, Menu parent) {
        this.plugin = plugin;
        this.key = key;
        this.index = index;
        this.parent = parent;
        this.inv = Bukkit.createInventory(this, 36, Gui.c("&8드랍 상세 설정"));
        render();
    }

    private DropEntry entry() {
        DropTable t = plugin.store().get(key);
        return (t != null && index >= 0 && index < t.entries.size()) ? t.entries.get(index) : null;
    }

    private void render() {
        inv.clear();
        Gui.fill(inv, 0, 35, Gui.pane());
        DropEntry en = entry();
        if (en == null) {
            return;
        }

        inv.setItem(4, Gui.entryIcon(en));

        inv.setItem(10, Gui.item(Material.RED_CONCRETE, "&c-10%", "&7클릭"));
        inv.setItem(11, Gui.item(Material.RED_TERRACOTTA, "&c-1%", "&7클릭"));
        inv.setItem(12, Gui.item(Material.PINK_TERRACOTTA, "&c-0.1%", "&7클릭"));
        inv.setItem(13, Gui.item(Material.NAME_TAG, "&e드랍 확률: " + Gui.fmt(en.chance) + "%",
                "&7클릭하면 채팅으로 정확한 값을 입력해요.", "&7(예: 0.35)"));
        inv.setItem(14, Gui.item(Material.LIME_TERRACOTTA, "&a+0.1%", "&7클릭"));
        inv.setItem(15, Gui.item(Material.GREEN_TERRACOTTA, "&a+1%", "&7클릭"));
        inv.setItem(16, Gui.item(Material.GREEN_CONCRETE, "&a+10%", "&7클릭"));

        inv.setItem(19, Gui.item(Material.RED_STAINED_GLASS_PANE, "&c최소 수량 -1", "&7Shift+클릭: -10"));
        inv.setItem(20, Gui.item(Material.PAPER, "&f최소 수량: " + en.min));
        inv.setItem(21, Gui.item(Material.LIME_STAINED_GLASS_PANE, "&a최소 수량 +1", "&7Shift+클릭: +10"));
        inv.setItem(23, Gui.item(Material.RED_STAINED_GLASS_PANE, "&c최대 수량 -1", "&7Shift+클릭: -10"));
        inv.setItem(24, Gui.item(Material.PAPER, "&f최대 수량: " + en.max));
        inv.setItem(25, Gui.item(Material.LIME_STAINED_GLASS_PANE, "&a최대 수량 +1", "&7Shift+클릭: +10"));

        inv.setItem(28, Gui.item(Material.IRON_SWORD,
                en.playerKillOnly ? "&a플레이어 처치 시에만: 예" : "&7플레이어 처치 시에만: 아니오",
                "&7켜면 환경 피해/다른 몹이 죽였을 때는", "&7이 아이템이 드랍되지 않아요.", "", "&e클릭: 전환"));
        inv.setItem(30, Gui.item(Material.ENCHANTED_BOOK,
                en.looting ? "&a약탈 보너스: 적용" : "&7약탈 보너스: 미적용",
                "&7켜면 약탈 마법 레벨에 따라 확률이 증가해요.", "", "&e클릭: 전환"));
        inv.setItem(32, Gui.item(Material.BARRIER, "&4이 드랍 항목 삭제", "", "&cShift+클릭: 삭제"));
        inv.setItem(34, Gui.item(Material.ARROW, "&e완료 (돌아가기)"));
    }

    private static double clampChance(double v) {
        return Math.max(0.01, Math.min(100.0, Math.round(v * 100.0) / 100.0));
    }

    private void setMin(DropEntry en, int v) {
        en.min = Math.max(1, Math.min(MAX_AMOUNT, v));
        if (en.max < en.min) {
            en.max = en.min;
        }
    }

    private void setMax(DropEntry en, int v) {
        en.max = Math.max(1, Math.min(MAX_AMOUNT, v));
        if (en.min > en.max) {
            en.min = en.max;
        }
    }

    @Override
    public void onClick(InventoryClickEvent e, Player p) {
        DropEntry en = entry();
        if (en == null) {
            parent.reopen(p);
            return;
        }
        int step = e.isShiftClick() ? 10 : 1;

        switch (e.getRawSlot()) {
            case 10 -> en.chance = clampChance(en.chance - 10);
            case 11 -> en.chance = clampChance(en.chance - 1);
            case 12 -> en.chance = clampChance(en.chance - 0.1);
            case 14 -> en.chance = clampChance(en.chance + 0.1);
            case 15 -> en.chance = clampChance(en.chance + 1);
            case 16 -> en.chance = clampChance(en.chance + 10);
            case 13 -> {
                plugin.prompts().ask(p, "&e새 확률(%)을 입력하세요. 예: 12.5  (취소: cancel)", text -> {
                    if (text != null) {
                        try {
                            double v = Double.parseDouble(text.replace("%", "").replace(",", ".").trim());
                            DropEntry cur = entry();
                            if (cur != null) {
                                cur.chance = clampChance(v);
                                plugin.store().save();
                            }
                        } catch (NumberFormatException ex) {
                            p.sendMessage(plugin.msg("&c숫자가 아니에요. 변경하지 않았어요."));
                        }
                    }
                    render();
                    open(p);
                });
                return;
            }
            case 19 -> setMin(en, en.min - step);
            case 21 -> setMin(en, en.min + step);
            case 23 -> setMax(en, en.max - step);
            case 25 -> setMax(en, en.max + step);
            case 28 -> en.playerKillOnly = !en.playerKillOnly;
            case 30 -> en.looting = !en.looting;
            case 32 -> {
                if (e.isShiftClick()) {
                    plugin.store().get(key).entries.remove(index);
                    plugin.store().save();
                    parent.reopen(p);
                } else {
                    p.sendMessage(plugin.msg("&c삭제하려면 Shift+클릭 하세요."));
                }
                return;
            }
            case 34 -> {
                parent.reopen(p);
                return;
            }
            default -> {
                return;
            }
        }
        plugin.store().save();
        render();
    }
}
