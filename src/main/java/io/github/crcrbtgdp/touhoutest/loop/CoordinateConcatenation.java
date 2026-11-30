package io.github.crcrbtgdp.touhoutest.loop;

import io.github.crcrbtgdp.touhoutest.PlayerData;
import io.github.crcrbtgdp.touhoutest.barrage.BarrageManager;

import java.util.ArrayList;

public class CoordinateConcatenation {

    public static double[][] concatenation(ArrayList<BarrageManager> barrage, int totalFrames, boolean breaking) {
        int len = barrage.size();
        double[][][] barrages = new double[len][][];
        for (int i = 0; i < len; i++) {
            barrages[i] = new double[][]{{Double.MAX_VALUE}};
        }
        int n = 0;
        for (BarrageManager barrage2: barrage) {
            if (breaking == barrage2.getEndStatus()) {
                barrages[n] = barrage2.update((double) totalFrames / PlayerData.fps);
            }
            n++;
        }

        boolean[] indexSort = new boolean[len];
        int indexSortLen = 0;
        for (int i = 0; i < len; i++) {
            indexSort[i] = barrages[i][0][0] != Double.MAX_VALUE;
            if (indexSort[i]) indexSortLen++;
        }
        double[][][] indexSortList = new double[indexSortLen][][];
        int indexSortCount = 0;
        for (int i = 0; i < indexSortLen; i++) {
            while (!indexSort[indexSortCount]) indexSortCount++;
            indexSortList[i] = barrages[indexSortCount];
            indexSortCount++;
        }
        barrages = indexSortList;
        len = barrages.length;

        int coordinateCount = 0;
        for (int i = 0; i < len; i++) {
            coordinateCount += barrages[i][0].length;
        }
        double[] coordinatesX = new double[coordinateCount];
        double[] coordinatesY = new double[coordinateCount];
        int offset = 0;
        for (int i = 0; i < len; i++) {
            int barrageSize = barrages[i][0].length;
            System.arraycopy(barrages[i][0], 0, coordinatesX, offset, barrageSize);
            System.arraycopy(barrages[i][1], 0, coordinatesY, offset, barrageSize);
            offset += barrageSize;
        }
        return new double[][]{coordinatesX, coordinatesY};
    }
}