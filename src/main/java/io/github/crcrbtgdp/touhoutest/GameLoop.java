package io.github.crcrbtgdp.touhoutest;

import io.github.crcrbtgdp.touhoutest.barrage.BarrageManager;
import io.github.crcrbtgdp.touhoutest.barrage.BossMoving;
import io.github.crcrbtgdp.touhoutest.loop.CoordinateConcatenation;
import io.github.crcrbtgdp.touhoutest.playerbullets.BulletsMoving;
import io.github.crcrbtgdp.touhoutest.playermovement.InputManager;
import io.github.crcrbtgdp.touhoutest.playermovement.PlayerMoving;
import io.github.crcrbtgdp.touhoutest.playermovement.UsedKey;
import io.github.crcrbtgdp.touhoutest.screens.BarrageScreen;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.nio.file.Files;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;

import static io.github.crcrbtgdp.touhoutest.PlayerData.fps;

public class GameLoop implements ActionListener {

    private static final int PLAYER_SIZE = 25;
    private static final int BOSS_MOVE_MIN_DISTANCE = PlayerData.windowSize / 5;

    private final JFrame window;
    private final BarrageScreen barrageScreen;

    public static String jarFile;

    private SpellCard spell;

    static {
        try {
            jarFile = new File(GameScreen.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getParentFile().getPath() + File.separator + "assets" + File.separator;
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    private boolean hit;
    public static int pichu = -1;

    public static final int playerMax = 3;
    public static int player = playerMax;

    private double bossX = (double) PlayerData.windowSize / 2;
    private double lastBossX = (double) PlayerData.windowSize / 2;
    private int lastBossFrame;

    public static int lastTotalFrames = 0;
    public static int totalFrames = 0;
    public static ArrayList<BarrageManager> barrage = new ArrayList<>();

    public static BulletsMoving bullets;
    public static double[][] playerBullets;

    public static double[][] playerHomingBullets;

    public static int spellCount = 0;
    public static int spellNumber = 1;
    public static boolean changedSpell = false;

    private boolean generated = false;

    GameLoop(JFrame j, BarrageScreen sc) {
        window = j;
        barrageScreen = sc;
    }

    private int bossMoveTime;

    @Override
    public void actionPerformed(ActionEvent e) {


        if (lastTotalFrames == 0) {
            initializeGame();
        }

        if (lastTotalFrames == (int)fps) {
            boolean[] removes = new boolean[barrage.size()];
            for (int i = 0; i < barrage.size(); i++) {
                if (barrage.get(i).getEndStatus()) {
                    removes[i] = true;
                }
            }
            for (int i = removes.length-1; i >= 0; i--) {
                if (removes[i]) barrage.remove(i);
            }
        }

        if (lastTotalFrames %((int) fps) == 0) {
            spell.generate(barrage, spellNumber);
            spellCount++;
        }

        for (int i = 0; i < barrage.size(); i++) {
            if (barrage.get(i).outScreen) {
                barrage.remove(i);
                i--;
            }
        }

            if (!changedSpell && bullets.bossHP <= bullets.bossHPMax*0.70f) {
            spellNumber++;
            //totalFrames += lastTotalFrames;
            lastTotalFrames = 1;
            for (BarrageManager a : barrage) {
                a.setEnd(true);
            }
            changedSpell = true;
        }

        updateBossPosition();

        PlayerData.coordinates = CoordinateConcatenation.concatenation(barrage, lastTotalFrames, false);
        PlayerData.breakingCoordinates = CoordinateConcatenation.concatenation(barrage, lastTotalFrames, true);


        double[][] extractionCoordinates = new double[2][PlayerData.coordinates[0].length];
        int extractionCount = 0;
        for (int i = 0; i < PlayerData.coordinates[0].length; i++) {
            if (/*PlayerData.coordinates[0][i] >= 0 && */PlayerData.coordinates[0][i] <= 1000 && /*PlayerData.coordinates[1][i] >= 0 && */PlayerData.coordinates[1][i] <= 1000) {
                extractionCoordinates[0][extractionCount] = PlayerData.coordinates[0][i];
                extractionCoordinates[1][extractionCount] = PlayerData.coordinates[1][i];
                extractionCount++;
            }
        }
        PlayerData.coordinates = new double[2][extractionCount];
        for (int i = 0; i < extractionCount; i++) {
            PlayerData.coordinates[0][i] = extractionCoordinates[0][i];
            PlayerData.coordinates[1][i] = extractionCoordinates[1][i];
        }


            //PlayerData.coordinates = barrage.update((double)(lastTotalFrames%720)/60);

        PlayerData.lastPlayerX = PlayerData.playerX;
        PlayerData.lastPlayerY = PlayerData.playerY;

        double[] playerCoordinate = PlayerMoving.move(PlayerData.playerX, PlayerData.playerY);
        if (lastTotalFrames != 0) {
            if (isInsidePlayArea(playerCoordinate[0])) {
                PlayerData.playerX = playerCoordinate[0];
            }
            if (isInsidePlayArea(playerCoordinate[1])) {
                PlayerData.playerY = playerCoordinate[1];
            }
        }

        if (InputManager.pressingKeys.get(UsedKey.VK_Z) && lastTotalFrames % (int)(fps/30) == 0) {
            bullets.generate(lastTotalFrames);
            generated = true;
        }
        if (generated) playerBullets = bullets.update(lastTotalFrames);

        InputManager.update();
        if (pichu == -1) {
            checkPlayerHit(playerCoordinate);
        }
        if (player < 0) {
            System.exit(0);
        }

        barrageScreen.repaint();

        /*if (lastTotalFrames %(int) fps == 0) {
            System.out.println(PlayerData.playerX);
        }*/
        if (bullets.bossHP <= 0) {
            System.exit(0);
        }
        lastTotalFrames++;
        totalFrames++;
        spell.update(lastTotalFrames);
    }

    private void initializeGame() {
        spell = new SpellCard();
        window.setSize((int) (PlayerData.windowSize * 1.33), PlayerData.windowSize);
        window.add(barrageScreen);
        window.setVisible(true);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setFocusable(true);
        window.requestFocusInWindow();
        window.addKeyListener(InputManager.keys);
        playAudio("bgm.wav");
        bullets = new BulletsMoving();

        try {
            bossMoveTime = Integer.parseInt(Files.readString(new File(jarFile, "bossmove.txt").toPath()));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    private void updateBossPosition() {
        int moveDurationFrames = (int) fps * bossMoveTime;
        if (bossMoveTime == 0 || lastTotalFrames == 0 || lastTotalFrames % moveDurationFrames < fps) {
            return;
        }
        if (lastTotalFrames % moveDurationFrames == fps) {
            lastBossX = BossMoving.getBossCoordinateX();
            do {
                bossX = Math.random() * (PlayerData.windowSize-PLAYER_SIZE*2) + PLAYER_SIZE;
            } while (Math.abs(lastBossX - bossX) < BOSS_MOVE_MIN_DISTANCE);
            lastBossFrame = lastTotalFrames;
        }
        double progress = Math.atan((lastTotalFrames - lastBossFrame) / 24d - 2.5) / (2d * Math.atan(2.5)) + 0.5;
        BossMoving.setBossCoordinateX((bossX - lastBossX) * progress + lastBossX);
    }

    private boolean isInsidePlayArea(double coordinate) {
        double margin = PLAYER_SIZE * PlayerData.windowRatio;
        return coordinate < PlayerData.windowSize - margin && coordinate >= margin;
    }

    private void checkPlayerHit(double[] playerCoordinate) {
        for (int i = 0; i < PlayerData.coordinates[0].length; i++) {
            boolean collides = HitDetection.judgement(playerCoordinate[0], playerCoordinate[1],
                    PlayerData.coordinates[0][i], PlayerData.coordinates[1][i], 18);
            if (!hit && collides) {
                player--;
                hit = true;
                pichu = lastTotalFrames;
                playAudio("pichuun.wav");
                return;
            }
            if (i + 1 == PlayerData.coordinates[0].length) {
                hit = collides;
            }
        }
    }

    private void playAudio(String filename) {
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(new File(jarFile, filename))) {
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            clip.start();
        } catch (Exception ex) {
            if (!(ex instanceof NullPointerException)) {
                ex.printStackTrace();
            }
        }
    }
}
