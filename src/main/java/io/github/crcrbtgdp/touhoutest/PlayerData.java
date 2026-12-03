package io.github.crcrbtgdp.touhoutest;

public class PlayerData {
    public static final float fps = 60;
    public static final int windowSize = 720;

    public static double playerX = (double) windowSize /2;
    public static double playerY = (double) windowSize /2;
    public static double lastPlayerX = (double) windowSize /2;
    public static double lastPlayerY = (double) windowSize /2;
    public static final double windowRatio = (double) windowSize /1000;
    public static final int playerPower = 400;

    public static double[][] coordinates;
    public static double[][] breakingCoordinates;

    public static int[][] ballCoordinates;
}
