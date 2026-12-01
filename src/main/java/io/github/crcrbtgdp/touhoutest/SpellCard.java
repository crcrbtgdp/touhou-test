package io.github.crcrbtgdp.touhoutest;

import io.github.crcrbtgdp.touhoutest.barrage.BarrageManager;
import java.util.ArrayList;


public class SpellCard {

    private int totalFrames;

    void update(int totalFrames) {
        this.totalFrames = totalFrames;
    }

    void generate(ArrayList<BarrageManager> barrages, int spellNumber) {
        barrages.add(new BarrageManager((double) totalFrames / PlayerData.fps, spellNumber));
        barrages.getLast().generate();
        if (totalFrames >= PlayerData.fps*30) {
            barrages.removeFirst();
        }
    }
}
