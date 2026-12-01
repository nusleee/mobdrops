package com.example.mobdrops.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public abstract class Menu implements InventoryHolder {

    protected Inventory inv;

    @Override
    public Inventory getInventory() {
        return inv;
    }

    public void open(Player p) {
        p.openInventory(inv);
    }

    /** 내용을 다시 그림 (뒤로가기 등으로 돌아올 때 사용) */
    public void refresh() {
    }

    public void reopen(Player p) {
        refresh();
        open(p);
    }

    /** 위쪽(메뉴) 인벤토리 클릭 */
    public abstract void onClick(InventoryClickEvent e, Player p);

    /** 아래쪽(내 인벤토리) 클릭 */
    public void onBottomClick(InventoryClickEvent e, Player p) {
    }
}
