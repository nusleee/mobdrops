package com.example.mobdrops.gui;

import com.example.mobdrops.MobDropsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public class MainMenu extends Menu {

    private final MobDropsPlugin plugin;

    public MainMenu(MobDropsPlugin plugin) {
        this.plugin = plugin;
        this.inv = Bukkit.createInventory(this, 27, Gui.c("&8몹 드랍 설정"));
        render();
    }

    @Override
    public void refresh() {
        render();
    }

    private void render() {
        inv.clear();
        Gui.fill(inv, 0, 26, Gui.pane());

        inv.setItem(10, Gui.item(Material.CHEST, "&6등록된 드랍 테이블",
                "&7현재 &e" + plugin.store().all().size() + "&7개 등록됨", "", "&e클릭: 목록 열기"));
        inv.setItem(12, Gui.item(Material.ZOMBIE_SPAWN_EGG, "&a바닐라 몬스터",
                "&7좀비, 스켈레톤 같은 기본 몹의", "&7드랍을 설정합니다.", "", "&e클릭: 몹 선택"));

        if (plugin.mythic().isInstalled()) {
            inv.setItem(14, Gui.item(Material.WITHER_SKELETON_SKULL, "&dMythicMobs 몬스터",
                    "&7커스텀 몬스터의 드랍을 설정합니다.",
                    "&7감지된 몹: &e" + plugin.mythic().getMobNames().size() + "&7마리",
                    plugin.mythic().isAvailable() ? "&a실시간 연동 정상" : "&c실시간 연동 실패 (서버 로그 확인)",
                    "", "&e클릭: 몹 선택"));
        } else {
            inv.setItem(14, Gui.item(Material.BARRIER, "&cMythicMobs 없음",
                    "&7MythicMobs 플러그인이 설치되어 있지 않아요."));
        }

        inv.setItem(16, Gui.item(Material.BOOK, "&b사용법",
                "&7몹 선택 → 아이템 추가 → 클릭해서 상세 설정",
                "&7아이템 추가: 편집 화면에서",
                "&7내 인벤토리의 아이템을 클릭",
                "",
                "&7전역 확률 배율: &e" + plugin.getConfig().getDouble("global-chance-multiplier", 1.0) + "x",
                "&8(/mobdrops multiplier 값)"));
    }

    @Override
    public void onClick(InventoryClickEvent e, Player p) {
        switch (e.getRawSlot()) {
            case 10 -> new ListMenu(plugin, ListMenu.Mode.REGISTERED, this).open(p);
            case 12 -> new ListMenu(plugin, ListMenu.Mode.VANILLA, this).open(p);
            case 14 -> {
                if (plugin.mythic().isInstalled()) {
                    new ListMenu(plugin, ListMenu.Mode.MYTHIC, this).open(p);
                }
            }
            default -> {
            }
        }
    }
}
