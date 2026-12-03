package io.github.crcrbtgdp.touhoutest.playerbullets;

import io.github.crcrbtgdp.touhoutest.HitDetection;
import io.github.crcrbtgdp.touhoutest.PlayerData;
import io.github.crcrbtgdp.touhoutest.barrage.BossMoving;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

public class BulletsMoving {

    public int bossHPMax = 4000;
    public int bossHP = bossHPMax;
    ArrayList<Double> bulletsX = new ArrayList<>();
    ArrayList<Double> bulletsY = new ArrayList<>();

    ArrayList<Double> homingBulletsX = new ArrayList<>();
    ArrayList<Double> homingBulletsY = new ArrayList<>();

    private static final int HOMING_VELOCITY_X = 1;
    ArrayList<Double> misalignment = new ArrayList<>();

    ArrayList<Double> angle = new ArrayList<>();

    double[][] re = new double[4][];

    public void generate() {
        for (int i = 0; i < 4; i++) {
            re[i] = new double[0];
        }

        bulletsX.add(0d);
        bulletsY.add(0d);
        for (int i = 0; i < Integer.parseInt(String.valueOf(PlayerData.playerPower).substring(0,1)); i++) {
            double j = switch (Integer.parseInt(String.valueOf(PlayerData.playerPower).substring(0,1))) {
                case 1 -> 0;
                case 2 -> i==2?PlayerData.windowRatio*30:PlayerData.windowRatio*-30;
                default -> i<=2?(i==2?PlayerData.windowRatio*30:PlayerData.windowRatio*-30):(i==3?PlayerData.windowRatio*15:PlayerData.windowRatio*-15);
            };

            homingBulletsX.add(PlayerData.playerX + j);
            homingBulletsY.add(PlayerData.playerY + Math.abs(j)/2);
            misalignment.add(Math.abs(j)/2);
            angle.add(Math.PI/4*(i==3?1:3));//一時的
        }
    }

    public double[][] update() {
        double[][] re = new double[2][];

        for (int j = 0; j < bulletsX.size(); j++) {
            if (HitDetection.judgement(BossMoving.getBossCoordinateX(), BossMoving.getBossCoordinateY(), bulletsX.get(j)+PlayerData.playerX, bulletsY.get(j)+PlayerData.playerY, 40)) {
                bulletsX.remove(j);
                bulletsY.remove(j);
                j--;
                bossHP -= 4;
            }
        }
        for (int i = 0; i < 2; i++) {
            re[i] = new double[bulletsX.size()];
            for (int j = 0; j < bulletsX.size(); j++) {
                if (i == 1) {
                    bulletsY.set(j, bulletsY.get(j) - PlayerData.windowSize / PlayerData.fps);
                }
                re[i][j] = (i==0?bulletsX.get(j)+PlayerData.playerX:bulletsY.get(j)+PlayerData.playerY);
            }
        }
        double[][] re2 = homingUpdate().clone();
        double[][] re3 = new double[3][];
        double[] sameValue = new double[re[0].length];
        Arrays.fill(sameValue, Math.PI/2);

        re3[0] = new double[re[0].length + re2[0].length];
        re3[1] = new double[re[1].length + re2[1].length];
        re3[2] = new double[sameValue.length + re2[2].length];

        System.arraycopy(re[0], 0, re3[0], 0, re[0].length);
        System.arraycopy(re2[0], 0, re3[0], re[0].length, re2[0].length);
        System.arraycopy(re[1], 0, re3[1], 0, re[1].length);
        System.arraycopy(re2[1], 0, re3[1], re[1].length, re2[1].length);
        System.arraycopy(sameValue, 0, re3[2], 0, sameValue.length);
        System.arraycopy(re2[2], 0, re3[2], sameValue.length, re2[2].length);
        return re3;
    }

    private double[][] homingUpdate() {
        for (int j = homingBulletsX.size() - 1; j >= 0; j--) {
            if (homingBulletsX.get(j) < (double) PlayerData.windowSize / -2 || homingBulletsX.get(j) >= PlayerData.windowSize * 1.5 || homingBulletsY.get(j)/* + PlayerData.playerY*/ < (double) PlayerData.windowSize / -2 || homingBulletsY.get(j)/* + PlayerData.playerY*/ >= PlayerData.windowSize * 1.5) {
                homingBulletsX.remove(j);
                homingBulletsY.remove(j);
                misalignment.remove(j);
                angle.remove(j);
            } else if (HitDetection.judgement(BossMoving.getBossCoordinateX(), BossMoving.getBossCoordinateY(), homingBulletsX.get(j)/* + PlayerData.playerX*/, homingBulletsY.get(j)/* + misalignment.get(j) + PlayerData.playerY*/, 40)) {
                homingBulletsX.remove(j);
                homingBulletsY.remove(j);
                misalignment.remove(j);
                angle.remove(j);
                bossHP--;
            }
        }
        re[0] = homingBulletsX.stream().mapToDouble(Double::doubleValue).toArray();
        re[1] = homingBulletsY.stream().mapToDouble(Double::doubleValue).toArray();
        re[2] = angle.stream().mapToDouble(Double::doubleValue).toArray();
        re[3] = misalignment.stream().mapToDouble(Double::doubleValue).toArray();
        Update.update(true, re);
        homingBulletsX = (ArrayList<Double>) Arrays.stream(this.re[0]).boxed().collect(Collectors.toList());
        homingBulletsY = (ArrayList<Double>) Arrays.stream(this.re[1]).boxed().collect(Collectors.toList());
        angle = (ArrayList<Double>) Arrays.stream(this.re[2]).boxed().collect(Collectors.toList());
        misalignment = (ArrayList<Double>) Arrays.stream(this.re[3]).boxed().collect(Collectors.toList());
        return re;
    }
}
