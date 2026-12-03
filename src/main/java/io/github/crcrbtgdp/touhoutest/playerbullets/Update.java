package io.github.crcrbtgdp.touhoutest.playerbullets;

import io.github.crcrbtgdp.touhoutest.barrage.BossMoving;

class Update {
    static double[][] update(boolean homing, double[][] bullets) {
        if (bullets == null || bullets.length == 0 || bullets[0] == null || bullets[0].length == 0) return new double[0][0];
        if (homing) {
            for (int i = 0; i < bullets[0].length; i++) {
                double j = BossMoving.getBossCoordinateY()-bullets[1][i];
                double k = BossMoving.getBossCoordinateX()-bullets[0][i];
                bullets[2][i] -= (bullets[2][i]+(Math.atan(j/k) /*-(j>=0?0:Math.PI)*/ -(k>=0?0:Math.PI) ))*0.2;
                bullets[0][i] += Math.cos(bullets[2][i])*20;
                bullets[1][i] += Math.sin(bullets[2][i])*-20;
            }
        } else {
            for (int i = 0; i < bullets[0].length; i++) {
                bullets[1][i] += 0.5;
            }
        }
        return bullets;
    }
}
