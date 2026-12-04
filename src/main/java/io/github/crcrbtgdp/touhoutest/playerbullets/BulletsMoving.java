package io.github.crcrbtgdp.touhoutest.playerbullets;

import io.github.crcrbtgdp.touhoutest.HitDetection;
import io.github.crcrbtgdp.touhoutest.PlayerData;
import io.github.crcrbtgdp.touhoutest.barrage.BossMoving;
import io.github.crcrbtgdp.touhoutest.playermovement.InputManager;
import io.github.crcrbtgdp.touhoutest.playermovement.UsedKey;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

public class BulletsMoving {

    public int bossHPMax = 8000;
    public int bossHP = bossHPMax;
    ArrayList<Double> bulletsX = new ArrayList<>();
    ArrayList<Double> bulletsY = new ArrayList<>();

    ArrayList<Double> homingBulletsX = new ArrayList<>();
    ArrayList<Double> homingBulletsY = new ArrayList<>();

    private static final int HOMING_VELOCITY_X = 1;
    ArrayList<Double> misalignment = new ArrayList<>();

    ArrayList<Double> angle = new ArrayList<>();

    double[][] re = new double[4][];
    ArrayList<Boolean> reSlow = new ArrayList<>();

    int totalFrames = 0;
    int lastTotalFrames = -20;

    public void generate(int totalFrames) {
        this.totalFrames = totalFrames;
        //if (totalFrames-lastTotalFrames > PlayerData.fps/3) lastTotalFrames = totalFrames;
        generateBullets(true);
    }

    private void generateBullets(boolean generate) {
        for (int i = 0; i < 4; i++) {
            re[i] = new double[0];
        }

        if (generate && !InputManager.pressingKeys.get(UsedKey.VK_SHIFT)) {
            bulletsX.add(PlayerData.windowRatio*10);
            bulletsY.add(0d);
            bulletsX.add(PlayerData.windowRatio*-10);
            bulletsY.add(0d);
        }

        int playerLevel = Integer.parseInt(String.valueOf(PlayerData.playerPower).substring(0, 1));
        PlayerData.ballCoordinates = new int[2][playerLevel==1?0:playerLevel];

        for (int i = 0; i < playerLevel; i++) {
            double j = switch (i) {
                case 0 -> PlayerData.windowRatio*50;
                case 1 -> PlayerData.windowRatio*-50;
                case 2 -> playerLevel==3?0:PlayerData.windowRatio*-17;
                case 3 -> PlayerData.windowRatio*17;
                default -> throw new IllegalStateException("Unexpected value: " + playerLevel);
            };
            if (playerLevel != 1) PlayerData.ballCoordinates[0][i] = (int)(PlayerData.playerX + j);

            if (InputManager.pressingKeys.get(UsedKey.VK_SHIFT)) {
                j = -40;
            } else {
                j = switch (i) {
                    case 0, 1 -> 0;
                    case 2 -> playerLevel==3?PlayerData.windowRatio*50:PlayerData.windowRatio*30;
                    case 3 -> PlayerData.windowRatio*30;
                    default -> throw new IllegalStateException("Unexpected value: " + playerLevel);
                };
            }
            if (playerLevel != 1) PlayerData.ballCoordinates[1][i] = (int)(PlayerData.playerY + j);

            if ((generate && PlayerData.playerPower >= 200) && (InputManager.pressingKeys.get(UsedKey.VK_SHIFT) || totalFrames-lastTotalFrames >= PlayerData.fps/3 || totalFrames == lastTotalFrames)) {
                homingBulletsX.add((double)PlayerData.ballCoordinates[0][i]);
                homingBulletsY.add((double)PlayerData.ballCoordinates[1][i]);
                misalignment.add((double)Math.abs(PlayerData.ballCoordinates[0][i]) / 2);
                reSlow.add(!InputManager.pressingKeys.get(UsedKey.VK_SHIFT));

                lastTotalFrames = totalFrames;

                j = switch (i) {
                    case 0 -> 0.25;
                    case 1 -> 0.75;
                    case 2 -> playerLevel==3?0.5:0;
                    case 3 -> 1;
                    default -> throw new IllegalStateException("Unexpected value: " + i);
                };
                angle.add(Math.PI*j);
            }
        }
    }

    public double[][] update(int totalFrames) {
        if (this.totalFrames != totalFrames) generateBullets(false);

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
                    bulletsY.set(j, bulletsY.get(j) - PlayerData.windowSize / PlayerData.fps * 2);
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
                reSlow.remove(j);
            } else if (HitDetection.judgement(BossMoving.getBossCoordinateX(), BossMoving.getBossCoordinateY(), homingBulletsX.get(j)/* + PlayerData.playerX*/, homingBulletsY.get(j)/* + misalignment.get(j) + PlayerData.playerY*/, 40)) {
                homingBulletsX.remove(j);
                homingBulletsY.remove(j);
                misalignment.remove(j);
                angle.remove(j);
                reSlow.remove(j);
                bossHP -= InputManager.pressingKeys.get(UsedKey.VK_SHIFT)?3:20;
            }
        }
        re[0] = homingBulletsX.stream().mapToDouble(Double::doubleValue).toArray();
        re[1] = homingBulletsY.stream().mapToDouble(Double::doubleValue).toArray();
        re[2] = angle.stream().mapToDouble(Double::doubleValue).toArray();
        re[3] = misalignment.stream().mapToDouble(Double::doubleValue).toArray();
        Update.update(reSlow, re);
        homingBulletsX = (ArrayList<Double>) Arrays.stream(this.re[0]).boxed().collect(Collectors.toList());
        homingBulletsY = (ArrayList<Double>) Arrays.stream(this.re[1]).boxed().collect(Collectors.toList());
        angle = (ArrayList<Double>) Arrays.stream(this.re[2]).boxed().collect(Collectors.toList());
        misalignment = (ArrayList<Double>) Arrays.stream(this.re[3]).boxed().collect(Collectors.toList());
        return re;
    }
}
