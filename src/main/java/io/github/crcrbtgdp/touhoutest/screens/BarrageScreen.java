package io.github.crcrbtgdp.touhoutest.screens;

import io.github.crcrbtgdp.touhoutest.GameLoop;
import io.github.crcrbtgdp.touhoutest.PlayerData;
import io.github.crcrbtgdp.touhoutest.barrage.BossMoving;

import javax.swing.*;
import java.awt.*;
import java.awt.image.ImageObserver;
import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;

public class BarrageScreen extends JPanel {

    private static final int STAR_POINT_COUNT = 10;
    ImageIcon fran;
    ImageIcon reimu;
    Font font;
    URL[] imageUrl = {new File(GameLoop.jarFile + "/fran.png").toURI().toURL(), new File(GameLoop.jarFile + "reimu.png").toURI().toURL()};
    ImageObserver imageObserver;
    int[] xPoints = new int[STAR_POINT_COUNT];
    int[] yPoints = new int[STAR_POINT_COUNT];

    public BarrageScreen() throws MalformedURLException {
        super();
        this.setFocusable(true);
        this.requestFocusInWindow();
        fran = new ImageIcon(imageUrl[0]);
        reimu = new ImageIcon(imageUrl[1]);
        imageObserver = (img, infoflags, x, y, width, height) -> false;
        font = new Font("", Font.BOLD, PlayerData.windowSize/36);

        for (int i = 0; i < STAR_POINT_COUNT; i++) {
            xPoints[i] = (int)(Math.sin(i*Math.PI/5)*PlayerData.windowRatio*15*(i%2==0?(3-Math.sqrt(5))/2:1));
            yPoints[i] = (int)(Math.cos(i*Math.PI/5)*PlayerData.windowRatio*15*(i%2==0?(3-Math.sqrt(5))/2:1));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(Color.WHITE);
        if (GameLoop.lastTotalFrames - GameLoop.pichu < 100 && GameLoop.pichu != -1) {
            int r = (GameLoop.lastTotalFrames - GameLoop.pichu) * PlayerData.windowSize /30;
            g.fillOval((int)PlayerData.playerX-(r/2), (int)PlayerData.playerY-(r/2), r, r);
            if (GameLoop.lastTotalFrames - GameLoop.pichu >= 40) {
                g.setColor(Color.BLACK);
                int r2 = (GameLoop.lastTotalFrames - GameLoop.pichu-40) * PlayerData.windowSize /30;
                g.fillOval((int)PlayerData.playerX-(r2/2), (int)PlayerData.playerY-(r2/2), r2, r2);
            }
            if (GameLoop.lastTotalFrames - GameLoop.pichu == 99) {
                GameLoop.pichu = -1;
            }
        }

        g.setColor(Color.GRAY);
        for (int i = 0; i < PlayerData.breakingCoordinates[0].length; i++) {
            g.fillOval((int)PlayerData.breakingCoordinates[0][i]-(int)(5*PlayerData.windowRatio), (int)PlayerData.breakingCoordinates[1][i]-(int)(5*PlayerData.windowRatio), (int)(10*PlayerData.windowRatio),(int)(10*PlayerData.windowRatio));
        }
        g.setColor(Color.RED);
        for (int i = 0; i < PlayerData.coordinates[0].length; i++) {
            g.fillOval((int)PlayerData.coordinates[0][i]-(int)(15*PlayerData.windowRatio), (int)PlayerData.coordinates[1][i]-(int)(15*PlayerData.windowRatio), (int)(30*PlayerData.windowRatio),(int)(30*PlayerData.windowRatio));
        }
        g.setColor(Color.WHITE);
        for (int i = 0; i < PlayerData.coordinates[0].length; i++) {
            g.fillOval((int)PlayerData.coordinates[0][i]-(int)(10*PlayerData.windowRatio), (int)PlayerData.coordinates[1][i]-(int)(10*PlayerData.windowRatio), (int)(20*PlayerData.windowRatio),(int)(20*PlayerData.windowRatio));
        }

        g.setColor(Color.LIGHT_GRAY);
        if (GameLoop.playerBullets != null && GameLoop.playerBullets[0] != null) {
            int x;
            int y;
            double angle;
            int playerBulletSize = 20;
            for (int i = 0; i < GameLoop.playerBullets[0].length; i++) {
                x = (int) GameLoop.playerBullets[0][i];// - (int) (5 * PlayerData.windowRatio);
                y = (int) GameLoop.playerBullets[1][i];// - (int) (5 * PlayerData.windowRatio);
                angle = GameLoop.playerBullets[2][i];
                g.fillPolygon(new int[] {(int)(Math.cos(angle-0.5)*playerBulletSize*PlayerData.windowRatio+x),(int)(Math.cos(angle+0.5)*playerBulletSize*PlayerData.windowRatio+x),(int)(-Math.cos(angle-0.5)*playerBulletSize*PlayerData.windowRatio+x),(int)(-Math.cos(angle+0.5)*playerBulletSize*PlayerData.windowRatio+x)}, new int[] {(int)(-Math.sin(angle-0.5)*playerBulletSize*PlayerData.windowRatio+y),(int)(-Math.sin(angle+0.5)*playerBulletSize*PlayerData.windowRatio+y),(int)(Math.sin(angle-0.5)*playerBulletSize*PlayerData.windowRatio+y),(int)(Math.sin(angle+0.5)*playerBulletSize*PlayerData.windowRatio+y)}, 4);
            }
        }

        g.setColor(Color.PINK);
        if (PlayerData.ballCoordinates != null && PlayerData.ballCoordinates[0] != null && PlayerData.ballCoordinates[1] != null) {
            for (int i = 0; i < PlayerData.ballCoordinates[0].length; i++) {
                g.fillOval(PlayerData.ballCoordinates[0][i] - (int) (10 * PlayerData.windowRatio), PlayerData.ballCoordinates[1][i] - (int) (10 * PlayerData.windowRatio), (int) (20 * PlayerData.windowRatio), (int) (20 * PlayerData.windowRatio));
                //System.out.println(i);
            }
        }

        g.setColor(Color.DARK_GRAY);
        g.drawImage(reimu.getImage(), (int)PlayerData.playerX-(int)(25*PlayerData.windowRatio), (int)PlayerData.playerY-(int)(25*PlayerData.windowRatio), (int) (50*PlayerData.windowRatio), (int) (50*PlayerData.windowRatio), imageObserver);

        g.setColor(Color.WHITE);
        g.fillOval((int)PlayerData.playerX-(int)(8*PlayerData.windowRatio), (int)PlayerData.playerY-(int)(8*PlayerData.windowRatio), (int) (16*PlayerData.windowRatio), (int) (16*PlayerData.windowRatio));
        g.setColor(Color.BLACK);
        g.drawOval((int)PlayerData.playerX-(int)(8*PlayerData.windowRatio), (int)PlayerData.playerY-(int)(8*PlayerData.windowRatio), (int) (16*PlayerData.windowRatio), (int) (16*PlayerData.windowRatio));

        g.setColor(Color.DARK_GRAY);
        g.drawImage(fran.getImage(), (int) ((int) BossMoving.getBossCoordinateX()-(40*PlayerData.windowRatio)), (int) BossMoving.getBossCoordinateY()-(int) (40*PlayerData.windowRatio), (int) (80*PlayerData.windowRatio), (int) (80*PlayerData.windowRatio), imageObserver);
        g.fillRect(PlayerData.windowSize, 0, (int)(PlayerData.windowSize*0.33), PlayerData.windowSize);
        g.setColor(Color.BLACK);
        g.setFont(font);
        g.drawString("Player", (int)(PlayerData.windowSize*1.02), PlayerData.windowSize/5);
        g.setColor(Color.RED);

        int[] xPoints2 = new int[STAR_POINT_COUNT];
        int[] yPoints2 = new int[STAR_POINT_COUNT];

        for (int i = 0; i < GameLoop.playerMax; i++) {
            for (int j = 0; j < STAR_POINT_COUNT; j++) {
                xPoints2[j] = xPoints[j] + (int) (PlayerData.windowSize * 1.14 + ((double) (i * PlayerData.windowSize) /36));
                yPoints2[j] = yPoints[j] + (int) (PlayerData.windowSize*0.19);
            }
            if (i < GameLoop.player) {
                g.fillPolygon(xPoints2, yPoints2, STAR_POINT_COUNT);
            } else {
                g.drawPolygon(xPoints2, yPoints2, STAR_POINT_COUNT);
            }
        }

        g.setColor(Color.ORANGE);
        g.fillRect(0, 0, (int)(PlayerData.windowRatio* GameLoop.bullets.bossHP/8), 5);
    }
}
