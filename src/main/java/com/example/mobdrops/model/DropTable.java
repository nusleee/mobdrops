package com.example.mobdrops.model;

import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class DropTable {

    public boolean enabled = true;
    public boolean replaceDefault = false;
    public final List<DropEntry> entries = new ArrayList<>();

    public List<ItemStack> roll(RollContext ctx) {
        List<ItemStack> out = new ArrayList<>();
        for (DropEntry e : entries) {
            int n = e.rollAmount(ctx);
            if (n > 0) {
                out.addAll(e.toStacks(n));
            }
        }
        return out;
    }

    /** n번 처치 시뮬레이션. 결과[i] = {드랍된 횟수, 총 개수} */
    public long[][] simulate(int n, RollContext ctx) {
        long[][] stats = new long[entries.size()][2];
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < entries.size(); i++) {
                int amount = entries.get(i).rollAmount(ctx);
                if (amount > 0) {
                    stats[i][0]++;
                    stats[i][1] += amount;
                }
            }
        }
        return stats;
    }

    public DropTable copy() {
        DropTable t = new DropTable();
        t.enabled = enabled;
        t.replaceDefault = replaceDefault;
        for (DropEntry e : entries) {
            t.entries.add(e.copy());
        }
        return t;
    }
}
