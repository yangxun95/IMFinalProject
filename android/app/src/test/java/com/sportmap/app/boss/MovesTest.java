package com.sportmap.app.boss;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.widget.TextView;

import androidx.test.core.app.ApplicationProvider;

import com.sportmap.app.MainActivity;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.game.AdventureFragment;
import com.sportmap.app.game.Game;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/** 四種動物的招式、動作和特效 / The moves, motions and effects of the four animals */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class MovesTest {

    @Test
    public void everyAnimalHasThreeMovesOfItsOwn() {
        Set<String> names = new HashSet<>();
        for (String sport : Sports.ORDER) {
            names.addAll(Arrays.asList(Moves.of(sport)));
        }
        assertEquals(12, names.size());
        Game.Hit h = new Game.Hit();
        assertEquals("貓貓拳", Moves.name("RUN", h));
        h.good = true;
        assertEquals("利爪連擊", Moves.name("RUN", h));
        h.perfect = true;
        assertEquals("草叢飛撲", Moves.name("RUN", h));
    }

    // 四種動物都真的出一招，動畫從頭播到尾 / Every animal really attacks once and the animation plays to the end
    @Test
    public void everyAnimalCanFight() {
        Game game = Game.get(ApplicationProvider.getApplicationContext());
        for (String sport : Sports.ORDER) {
            game.restart();
            for (int i = 0; i < 3; i++) {
                game.simulateCheckIn(sport, r -> { });
            }
            game.rename("小寶", () -> { });
            MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
            a.openAdventure(AdventureFragment.BOSS);
            ShadowLooper.idleMainLooper(100, TimeUnit.MILLISECONDS);
            int before = game.state().bossHp();
            a.findViewById(R.id.btn_attack).performClick();
            for (int i = 0; i < 30; i++) {
                ShadowLooper.idleMainLooper(50, TimeUnit.MILLISECONDS);
            }
            assertTrue(game.state().bossHp() < before);
            String message = ((TextView) a.findViewById(R.id.text_boss_message)).getText().toString();
            assertTrue(message, Arrays.stream(Moves.of(sport)).anyMatch(m -> message.contains("「" + m + "」")));

            HitEffectView effect = new HitEffectView(a, sport, true);
            effect.layout(0, 0, 400, 300);
            for (float t : new float[]{0, 0.3f, 0.9f, 1}) {
                effect.show(t);
                effect.draw(new Canvas(Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888)));
            }
        }
        game.restart();
    }
}
