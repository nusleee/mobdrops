package com.example.mobdrops.model;

import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class DropEntry {

    public ItemStack item;
    public double chance = 10.0;      // 퍼센트 (0.01 ~ 100)
    public int min = 1;
    public int max = 1;
    public boolean playerKillOnly = false;
    public boolean looting = true;

    public DropEntry(ItemStack source) {
        this.item = source.clone();
        this.item.setAmount(1);
    }

    /** 이번 굴림에서 드랍될 개수 (0이면 꽝) */
    public int rollAmount(RollContext ctx) {
        if (playerKillOnly && !ctx.playerKill()) {
            return 0;
        }
        double c = chance * ctx.multiplier();
        if (looting && ctx.looting() > 0) {
            c *= 1.0 + ctx.looting() * ctx.lootingBonus();
        }
        if (ctx.random().nextDouble() * 100.0 >= c) {
            return 0;
        }
        int lo = Math.min(min, max);
        int hi = Math.max(min, max);
        return lo + ctx.random().nextInt(hi - lo + 1);
    }

    /** 최대 스택 크기에 맞춰 나눈 아이템 목록 */
    public List<ItemStack> toStacks(int amount) {
        List<ItemStack> list = new ArrayList<>();
        int maxStack = Math.max(1, item.getMaxStackSize());
        while (amount > 0) {
            int a = Math.min(amount, maxStack);
            ItemStack s = item.clone();
            s.setAmount(a);
            list.add(s);
            amount -= a;
        }
        return list;
    }

    public DropEntry copy() {
        DropEntry e = new DropEntry(item);
        e.chance = chance;
        e.min = min;
        e.max = max;
        e.playerKillOnly = playerKillOnly;
        e.looting = looting;
        return e;
    }
}
