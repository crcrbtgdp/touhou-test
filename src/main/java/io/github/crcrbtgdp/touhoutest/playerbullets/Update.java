package io.github.crcrbtgdp.touhoutest.playerbullets;

import io.github.crcrbtgdp.touhoutest.PlayerData;
import io.github.crcrbtgdp.touhoutest.barrage.BossMoving;

import java.util.ArrayList;

class Update {

    static final double up = Math.PI/2;

    static double[][] update(ArrayList<Boolean> homing, double[][] bullets) {
        if (bullets == null || bullets.length == 0 || bullets[0] == null || bullets[0].length == 0) return new double[0][0];
        for (int i = 0; i < bullets[0].length; i++) {
            if (homing.get(i)) {
                double j = BossMoving.getBossCoordinateY() - bullets[1][i];
                double k = BossMoving.getBossCoordinateX() - bullets[0][i];
                bullets[2][i] -= (bullets[2][i] + (Math.atan(j / k) /*-(j>=0?0:Math.PI)*/ - (k >= 0 ? 0 : Math.PI))) * 0.2;
                bullets[0][i] += Math.cos(bullets[2][i]) * 20;
                bullets[1][i] += Math.sin(bullets[2][i]) * -20;
            } else {
                bullets[0][i] += PlayerData.playerX-PlayerData.lastPlayerX;
                bullets[1][i] += (PlayerData.playerY-PlayerData.lastPlayerY) - PlayerData.windowSize / PlayerData.fps * 2;
                bullets[2][i] = up;
            }
        }
        return bullets;
    }
}
