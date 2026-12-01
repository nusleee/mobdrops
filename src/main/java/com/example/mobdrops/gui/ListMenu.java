package com.example.mobdrops.gui;

import com.example.mobdrops.MobDropsPlugin;
import com.example.mobdrops.MobKeys;
import com.example.mobdrops.model.DropTable;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 몹 목록 (등록된 것 / 바닐라 / Mythic) - 페이지 + 검색 지원 */
public class ListMenu extends Menu {

    public enum Mode { REGISTERED, VANILLA, MYTHIC }

    private static final int PER_PAGE = 45;

    private final MobDropsPlugin plugin;
    private final Mode mode;
    private final Menu parent;
    private int page = 0;
    private String filter = "";
    private List<String> keys = new ArrayList<>();

    public ListMenu(MobDropsPlugin plugin, Mode mode, Menu parent) {
        this.plugin = plugin;
        this.mode = mode;
        this.parent = parent;
        String title = switch (mode) {
            case REGISTERED -> "등록된 드랍 테이블";
            case VANILLA -> "바닐라 몬스터 선택";
            case MYTHIC -> "MythicMobs 몬스터 선택";
        };
        this.inv = Bukkit.createInventory(this, 54, Gui.c("&8" + title));
        render();
    }

    @Override
    public void refresh() {
        render();
    }

    private List<String> collect() {
        List<String> list = new ArrayList<>();
        switch (mode) {
            case REGISTERED -> list.addAll(plugin.store().all().keySet());
            case VANILLA -> {
                for (EntityType t : MobKeys.vanillaTypes()) {
                    list.add(MobKeys.vanilla(t));
                }
            }
            case MYTHIC -> {
                for (String n : plugin.mythic().getMobNames()) {
                    list.add(MobKeys.mythic(n));
                }
            }
        }
        if (!filter.isEmpty()) {
            String f = filter.toLowerCase(Locale.ROOT);
            list.removeIf(k -> !MobKeys.name(k).toLowerCase(Locale.ROOT).contains(f)
                    && !(mode == Mode.REGISTERED && k.toLowerCase(Locale.ROOT).contains(f)));
        }
        return list;
    }

    private void render() {
        keys = collect();
        int maxPage = Math.max(0, (keys.size() - 1) / PER_PAGE);
        page = Math.max(0, Math.min(page, maxPage));

        inv.clear();
        for (int i = 0; i < PER_PAGE; i++) {
            int idx = page * PER_PAGE + i;
            if (idx >= keys.size()) {
                break;
            }
            inv.setItem(i, iconFor(keys.get(idx)));
        }

        Gui.fill(inv, 45, 53, Gui.pane());
        if (page > 0) {
            inv.setItem(45, Gui.item(Material.ARROW, "&e이전 페이지"));
        }
        inv.setItem(48, Gui.item(Material.OAK_DOOR, "&c뒤로가기"));
        inv.setItem(49, Gui.item(Material.PAPER, "&f" + (page + 1) + " / " + (maxPage + 1) + " 페이지",
                "&7총 &e" + keys.size() + "&7개"));
        inv.setItem(50, Gui.item(Material.NAME_TAG, "&b검색",
                "&7현재: &f" + (filter.isEmpty() ? "(없음)" : filter),
                "&e좌클릭: 검색어 입력", "&e우클릭: 검색 초기화"));
        if (page < maxPage) {
            inv.setItem(53, Gui.item(Material.ARROW, "&e다음 페이지"));
        }
    }

    private ItemStack iconFor(String key) {
        DropTable t = plugin.store().get(key);
        String status = t == null
                ? "&7아직 설정된 드랍이 없어요"
                : "&7드랍 &e" + t.entries.size() + "&7개 " + (t.enabled ? "&a[활성]" : "&c[비활성]");
        return Gui.item(MobKeys.icon(key),
                (MobKeys.isMythic(key) ? "&d" : "&f") + MobKeys.name(key),
                "&8" + (MobKeys.isMythic(key) ? "MythicMobs" : "바닐라"),
                status, "", "&e클릭: 드랍 편집");
    }

    @Override
    public void onClick(InventoryClickEvent e, Player p) {
        int slot = e.getRawSlot();
        if (slot < PER_PAGE) {
            int idx = page * PER_PAGE + slot;
            if (idx < keys.size()) {
                new EditorMenu(plugin, keys.get(idx), this).open(p);
            }
            return;
        }
        switch (slot) {
            case 45 -> {
                if (page > 0) {
                    page--;
                    render();
                }
            }
            case 48 -> {
                if (parent != null) {
                    parent.reopen(p);
                } else {
                    p.closeInventory();
                }
            }
            case 50 -> {
                if (e.isRightClick()) {
                    filter = "";
                    page = 0;
                    render();
                } else {
                    plugin.prompts().ask(p, "&e검색어를 채팅으로 입력하세요. (취소: cancel)", text -> {
                        if (text != null) {
                            filter = text.trim();
                            page = 0;
                        }
                        render();
                        open(p);
                    });
                }
            }
            case 53 -> {
                if (page < Math.max(0, (keys.size() - 1) / PER_PAGE)) {
                    page++;
                    render();
                }
            }
            default -> {
            }
        }
    }
}
