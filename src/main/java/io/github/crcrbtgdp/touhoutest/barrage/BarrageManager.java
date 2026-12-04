package io.github.crcrbtgdp.touhoutest.barrage;

import io.github.crcrbtgdp.touhoutest.GameLoop;
import io.github.crcrbtgdp.touhoutest.PlayerData;
import io.github.crcrbtgdp.touhoutest.barrage.orbit.Parser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public class BarrageManager {
    private final int[] r;

    private final BarrageMoving[] barrages;
    public BossMoving bm;
    private final double frames;
    private final Parser parser;
    private final int spellNumber;
    private boolean endSpell;
    private double lastTime = 0;
    public boolean outScreen = false;

    public int drawSize = 15;

    public BarrageManager(double frames, int spellNumber) {
        this.spellNumber = spellNumber;
        try {
            List<String> str = Files.readAllLines(new File(GameLoop.jarFile, "r.txt").toPath());
            r = new int[str.size()];
            for (int i = 0; i < str.size(); i++) {
                r[i] = Integer.parseInt(str.get(i));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        barrages = new BarrageMoving[r[this.spellNumber-1]];
        parser = new Parser(this.spellNumber);
        this.frames = frames;
    }

    public void generate() {
        bm = new BossMoving();
        endSpell = false;
        for (int i = 0; i < r[spellNumber-1]; i++) {
            barrages[i] = new BarrageMoving(bm, parser, Math.PI*2*i/r[spellNumber-1]);
        }
    }

    public double[][] update(double t) {
        double[][] coordinates = new double[2][r[spellNumber-1]];
        outScreen  = true;
        if (endSpell) {
            for (int i = 0; i < r[spellNumber - 1]; i++) {
                double[] a = barrages[i].update(lastTime);
                coordinates[0][i] = a[0];
                coordinates[1][i] = a[1] - (t - frames - lastTime) * 20;
            }
        } else {
            for (int i = 0; i < r[spellNumber - 1]; i++) {
                lastTime = t - frames;
                double[] a = barrages[i].update(lastTime);
                coordinates[0][i] = a[0];
                coordinates[1][i] = a[1];
                if (!(coordinates[0][i] > PlayerData.windowSize || coordinates[0][i] < -drawSize || coordinates[1][i] > PlayerData.windowSize || coordinates[1][i] < -drawSize)) {
                    outScreen = false;
                }
            }
        }
        return coordinates;
    }

    public void setEnd(boolean endSpell) {
        this.endSpell = endSpell;
    }

    public boolean getEndStatus() {
        return endSpell;
    }
}
