package com.example.mobdrops.model;

import java.util.Random;

/** 드랍 굴림에 필요한 조건 묶음 */
public record RollContext(Random random, int looting, boolean playerKill, double lootingBonus, double multiplier) {
}
