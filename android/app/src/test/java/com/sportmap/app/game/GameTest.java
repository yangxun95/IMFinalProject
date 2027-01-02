package com.sportmap.app.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.test.core.app.ApplicationProvider;

import com.sportmap.app.MainActivity;
import com.sportmap.app.R;
import com.sportmap.app.squad.SquadActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import java.time.LocalDate;
import java.util.Arrays;

/**
 * 冒險：規則（孵蛋、獎勵上限、傷害、換週），以及從打卡到拿裝備的整條展示流程。
 * Adventure: the rules (hatching, reward limits, damage, new weeks) and the whole demo from check-in to gear.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class GameTest {

    private Context context;
    private LocalGame game;
    private LocalDate now = LocalDate.of(2027, 1, 5);   // 星期二 / A Tuesday

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        LocalGame.today = () -> now;
        game = new LocalGame(context);
        game.restart();
    }

    @After
    public void tearDown() {
        game.restart();
        LocalGame.today = () -> LocalDate.now(java.time.ZoneId.of("Asia/Taipei"));
    }

    // ===== 規則 / Rules =====

    @Test
    public void theMostDoneSportDecidesTheAnimal() {
        assertEquals("RUN", LocalGame.mostDone(Arrays.asList("RUN", "HIKE", "RUN")));
        assertEquals("BIKE", LocalGame.mostDone(Arrays.asList("HIKE", "RUN", "BIKE")));    // 平手看最近 / Latest wins a tie
        game.simulateCheckIn("WATER", r -> assertTrue(r.eggCracked));
        game.simulateCheckIn("WATER", r -> assertFalse(r.hatched));
        game.simulateCheckIn("RUN", r -> assertTrue(r.hatched));
        assertEquals("WATER", game.state().species);
    }

    @Test
    public void eachCheckInIsRewardedOnceAndTwoCountPerDay() {
        game.checkedIn(11, "RUN", true, r -> assertEquals(3, r.food));
        game.checkedIn(11, "RUN", true, r -> assertEquals(0, r.food));
        game.checkedIn(12, "RUN", true, r -> assertEquals(3, r.attacks));
        game.checkedIn(13, "RUN", true, r -> assertTrue(r.dailyLimit));
        assertEquals(6, game.state().food);
        now = now.plusDays(1);
        game.checkedIn(13, "RUN", true, r -> assertEquals(3, r.food));
    }

    @Test
    public void backfillsGiveFoodOnly() {
        game.checkedIn(21, "HIKE", false, r -> {
            assertEquals(1, r.food);
            assertEquals(0, r.attacks);
            assertFalse(r.eggCracked);
        });
        assertEquals(0, game.state().egg.size());
        assertEquals(1, game.state().attacksLeft());    // 只有每天送的那一次 / Only the daily free one
    }

    @Test
    public void damageFollowsTimingLevelAndWeakness() {
        Game.Hit h = new Game.Hit();
        assertEquals(21, LocalGame.damage(1, h));
        h.good = true;
        assertEquals(42, LocalGame.damage(1, h));
        h.perfect = true;
        assertEquals(60, LocalGame.damage(1, h));
        h.weak = true;
        assertEquals(114, LocalGame.damage(3, h));
    }

    @Test
    public void restingNeverHurtsTheCompanionAndANewWeekBringsANewBoss() {
        game.prepareDemo();
        game.checkedIn(31, "HIKE", true, r -> { });
        game.feed(e -> { });
        int xp = game.state().xp;
        assertEquals("沙發大魔王", game.state().boss().name);
        now = now.plusDays(60);
        GameState s = game.state();
        assertEquals(xp, s.xp);
        assertEquals(LocalGame.MIN_MOOD, s.mood);
        assertEquals("棉被怪", s.boss().name);
        assertEquals(0, s.myDamage);
        now = LocalDate.of(2027, 1, 1);     // 手機日期往回調也不會壞 / Setting the clock back breaks nothing
        assertEquals(LocalGame.MIN_MOOD, game.state().mood);
    }

    @Test
    public void chestsGiveEachGearOnceThenFood() {
        for (int i = 0; i < 4; i++) {
            game.nextWeek();
            for (int n = 0; n < 3; n++) {
                game.simulateCheckIn("HIKE", r -> { });
            }
            while (game.state().bossHp() > 0) {
                game.simulateCheckIn("HIKE", r -> { });
                game.attack(0, h -> assertTrue(h.damage > 0));
            }
            assertEquals(1, game.state().chests);
            int food = game.state().food;
            boolean last = i == 3;
            game.openChest(gear -> assertEquals(last, gear == null));
            assertEquals(food + (last ? LocalGame.FOOD_INSTEAD_OF_GEAR : 0), game.state().food);
            game.openChest(gear -> assertNull(gear));   // 沒有寶箱就不會再給 / No chest, nothing more
        }
        assertEquals(3, game.state().ownedGear.size());
    }

    @Test
    public void aBrokenSaveStartsOver() {
        context.getSharedPreferences("sportmap_game", Context.MODE_PRIVATE).edit().putString("state_0", "{oops").commit();
        assertFalse(game.state().hatched());
    }

    // ===== 展示流程 / The demo =====

    // 一次真打卡就能走完：孵化 → 取名 → 餵到進化 → 打倒魔王 → 開寶箱 → 穿脫裝備
    // One real check-in is enough: hatch, name, feed until it evolves, beat the boss, open the chest, wear the gear
    @Test
    public void oneCheckInPlaysTheWholeDemo() {
        game.prepareDemo();
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        open(a, AdventureFragment.PAL);
        assertTrue(text(a, R.id.text_egg).contains("還差 1 次"));

        game.checkedIn(41, "RUN", true, r -> assertTrue(r.hatched));
        open(a, AdventureFragment.PAL);
        AlertDialog naming = dialog();
        ((EditText) naming.findViewById(R.id.input_pal_name)).setText("小虎");
        press(naming);
        assertEquals("小虎", text(a, R.id.text_pal_name));

        for (int i = 0; i < 6; i++) {
            a.findViewById(R.id.btn_feed).performClick();
            wait(200);
        }
        assertTrue(text(a, R.id.text_pal_level).contains("長大了"));
        press(dialog());    // 進化了 / It evolved
        assertFalse(a.findViewById(R.id.btn_feed).isEnabled());

        a.findViewById(R.id.card_boss).performClick();
        wait(200);
        assertEquals("150 / 1000", text(a, R.id.text_boss_hp));
        // 每一招都停在黃色區也打得倒 / Even hits in the yellow zone are enough
        for (int i = 0; i < 3; i++) {
            game.attack(0.15, h -> { });
        }
        assertEquals(0, game.state().bossHp());
        open(a, AdventureFragment.BOSS);
        a.findViewById(R.id.btn_open_chest).performClick();
        wait(200);
        press(dialog());
        press(dialog());
        String gear = game.state().wornGear.get(0);
        open(a, AdventureFragment.GEAR);
        LinearLayout row = a.findViewById(R.id.row_gear);
        row.getChildAt(Arrays.asList(LocalGame.GEAR).indexOf(gear)).performClick();
        assertTrue(game.state().wornGear.isEmpty());
    }

    @Test
    public void tappingAttackHurtsTheBossAndUsesOneAttack() {
        game.prepareDemo();
        game.checkedIn(51, "RUN", true, r -> { });
        game.rename("小虎", () -> { });
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        open(a, AdventureFragment.BOSS);
        assertEquals(4, game.state().attacksLeft());
        a.findViewById(R.id.btn_attack).performClick();
        View button = a.findViewById(R.id.btn_attack);
        button.performClick();      // 動畫中再按不會多打 / A second tap during the animation does nothing
        assertEquals(3, game.state().attacksLeft());
        wait(1500);
        assertTrue(game.state().bossHp() < 150);
        assertTrue(text(a, R.id.text_boss_message).startsWith("小虎使出「"));
    }

    @Test
    public void everyPageOpensBeforeTheEggHatches() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        for (int section : new int[]{AdventureFragment.PAL, AdventureFragment.BOSS, AdventureFragment.GEAR, AdventureFragment.BADGES}) {
            open(a, section);
            assertTrue(((android.view.ViewGroup) a.findViewById(R.id.adventure_container)).getChildCount() > 0);
        }
        open(a, AdventureFragment.PAL);
        a.findViewById(R.id.btn_go_check_in).performClick();
        assertEquals(R.id.nav_map, ((com.google.android.material.bottomnavigation.BottomNavigationView)
                a.findViewById(R.id.bottom_nav)).getSelectedItemId());
    }

    // 從打卡完成頁回來：可能是新開的，也可能是回到原本的 / Arriving from the check-in screen, freshly opened or returning
    @Test
    public void checkInLeadsToTheRightPage() {
        ActivityController<MainActivity> fresh = Robolectric.buildActivity(MainActivity.class,
                MainActivity.adventure(context, AdventureFragment.BOSS)).setup();
        ShadowLooper.idleMainLooper();
        assertEquals("大魔王", selected(fresh.get()));
        fresh.pause().stop();
        fresh.newIntent(MainActivity.adventure(context, AdventureFragment.GEAR)).restart().start().resume();
        ShadowLooper.idleMainLooper();
        assertEquals("裝備", selected(fresh.get()));
        fresh.recreate();
        assertEquals("裝備", selected(fresh.get()));
    }

    @Test
    public void squadTakesSixAtMost() {
        SquadActivity a = Robolectric.buildActivity(SquadActivity.class, new Intent()).setup().get();
        a.findViewById(R.id.btn_invite).performClick();
        wait(100);
        AlertDialog d = dialog();
        d.getListView().performItemClick(null, 0, 0);
        wait(100);
        assertEquals(4, game.state().mates.size());
        game.invite("Mia", () -> { });
        game.invite("老王", () -> { });
        assertEquals(GameState.MAX_SQUAD - 1, game.state().mates.size());
    }

    // ===== 小工具 / Helpers =====

    private static void open(MainActivity a, int section) {
        a.openAdventure(section);
        wait(200);
    }

    private static void wait(int ms) {
        ShadowLooper.idleMainLooper(ms, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    private static String text(MainActivity a, int id) {
        return ((TextView) a.findViewById(id)).getText().toString();
    }

    private static AlertDialog dialog() {
        Dialog d = ShadowDialog.getLatestDialog();
        assertNotNull(d);
        assertTrue(d.isShowing());
        return (AlertDialog) d;
    }

    private static void press(AlertDialog d) {
        d.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        wait(200);
    }

    private static String selected(MainActivity a) {
        LinearLayout tabs = a.findViewById(R.id.segment_adventure);
        for (int i = 0; i < tabs.getChildCount(); i++) {
            if (tabs.getChildAt(i).isSelected()) {
                return ((TextView) tabs.getChildAt(i)).getText().toString();
            }
        }
        return null;
    }
}
