package com.sportmap.app.boss;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.MainActivity;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.game.AdventureFragment;
import com.sportmap.app.game.Game;
import com.sportmap.app.game.GameArt;
import com.sportmap.app.game.GamePage;
import com.sportmap.app.game.GameState;
import com.sportmap.app.game.GameUi;
import com.sportmap.app.gear.ChestDialog;
import com.sportmap.app.squad.SquadActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * 第 2 份「打大魔王」：抓準時機出招，和小隊一起把血量打到 0。
 * Share 2, the boss fight: time your attacks and bring the boss down together with the squad.
 */
public class BossFragment extends GamePage {

    private static final int HIT_MS = 620;      // 一招的動作時間 / Length of the attack motion
    private static final int SHOW_MS = 1100;    // 招式文字看得完的時間，期間不能再按 / Time to read the move; taps are ignored meanwhile

    private FrameLayout stage;
    private ImageView boss;
    private ImageView pal;
    private TimingBarView bar;
    private TextView hpText;
    private ProgressBar hpBar;
    private String message;
    private boolean busy;

    @Override
    protected void render() {
        Context c = requireContext();
        GameState s = game().state();
        busy = false;
        page.removeAllViews();

        if (!s.hatched()) {
            stage = GameUi.stage(c, R.drawable.game_bg_hills);
            addArt(c, GameArt.egg(s.egg.size()), 190, 190, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            page.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 264)));
            page.addView(GameUi.text(c, "先把蛋孵出來，夥伴才能一起打魔王。", 15, false, R.color.text_primary), GameUi.below(c, 14));
            MaterialButton go = GameUi.primary(c, "去看看蛋");
            go.setOnClickListener(v -> openPage(AdventureFragment.PAL));
            page.addView(go, GameUi.below(c, 14));
            return;
        }

        int hp = s.bossHp();
        LinearLayout head = new LinearLayout(c);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(GameUi.text(c, s.boss().name, 20, true, R.color.text_primary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        hpText = GameUi.text(c, hp + " / " + s.boss().maxHp, 15, false, R.color.text_primary);
        hpText.setId(R.id.text_boss_hp);
        head.addView(hpText);
        page.addView(head);
        LinearLayout.LayoutParams thick = GameUi.below(c, 4);
        thick.height = Ui.dp(c, 16);
        hpBar = GameUi.progress(c, hp, s.boss().maxHp, R.color.boss_hp, 16);
        page.addView(hpBar, thick);

        stage = GameUi.stage(c, R.drawable.game_bg_room);
        boss = addArt(c, GameArt.boss(s), 250, 190, Gravity.CENTER_HORIZONTAL);
        ((FrameLayout.LayoutParams) boss.getLayoutParams()).topMargin = Ui.dp(c, 20);
        boss.setTranslationX(-Ui.dp(c, 14));
        boss.setVisibility(hp == 0 ? View.INVISIBLE : View.VISIBLE);
        pal = addArt(c, 0, 112, 112, Gravity.BOTTOM | Gravity.END);
        pal.setImageDrawable(GameArt.pal(c, s.species, s.stage(), s.wornGear, hp == 0));
        LinearLayout.LayoutParams scene = GameUi.below(c, 10);
        scene.height = Ui.dp(c, 250);
        page.addView(stage, scene);

        if (hp == 0) {
            renderWon(c, s);
        } else {
            renderFight(c, s);
        }
        renderSquad(c, s);
    }

    private ImageView addArt(Context c, int res, int w, int h, int gravity) {
        ImageView v = new ImageView(c);
        if (res != 0) {
            v.setImageResource(res);
        }
        v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        stage.addView(v, new FrameLayout.LayoutParams(Ui.dp(c, w), Ui.dp(c, h), gravity));
        return v;
    }

    // ===== 打鬥 / The fight =====

    private void renderFight(Context c, GameState s) {
        bar = new TimingBarView(c);
        LinearLayout.LayoutParams lp = GameUi.below(c, 12);
        lp.height = Ui.dp(c, 32);
        page.addView(bar, lp);
        int attacks = s.attacksLeft();
        MaterialButton hit = GameUi.primary(c, attacks > 0 ? "出招（剩 " + attacks + " 次）" : "沒招了，去打卡補充");
        hit.setId(R.id.btn_attack);
        if (attacks > 0) {
            hit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Ui.color(c, R.color.boss_hp)));
            hit.setOnClickListener(v -> attack());
        } else {
            hit.setOnClickListener(v -> ((MainActivity) requireActivity()).openTab(R.id.nav_map));
        }
        LinearLayout.LayoutParams tall = GameUi.below(c, 12);
        tall.height = Ui.dp(c, 54);
        page.addView(hit, tall);
        TextView t = GameUi.text(c, message != null ? message
                : "指針停在綠色時出招。弱點是" + Sports.label(s.boss().weakSport) + "，傷害 1.5 倍。", 13, false, R.color.text_secondary);
        t.setId(R.id.text_boss_message);
        page.addView(t, GameUi.below(c, 8));
    }

    private void attack() {
        if (busy) {
            return;
        }
        busy = true;
        game().attack(bar.offset(), this::showHit);
    }

    private void showHit(Game.Hit h) {
        GameState s = game().state();
        String move = Moves.name(s.species, h);
        message = s.palName + "使出「" + move + "」，" + (h.perfect ? "完美！" : h.good ? "打中了。" : "只擦到一點。")
                + (h.weak ? "弱點攻擊，傷害 1.5 倍。" : "");
        lunge(s.species);
        // 夥伴衝到的時候才打中 / The hit lands when the companion gets there
        stage.postDelayed(() -> {
            if (!isResumed()) {
                return;
            }
            hpText.setText(s.bossHp() + " / " + s.boss().maxHp);
            hpBar.setProgress(s.bossHp(), true);
            GameUi.shake(boss);
            HitEffectView effect = new HitEffectView(requireContext(), s.species, h.perfect);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.dp(requireContext(), 250), Ui.dp(requireContext(), 190),
                    Gravity.CENTER_HORIZONTAL);
            lp.topMargin = Ui.dp(requireContext(), 20);
            effect.setTranslationX(-Ui.dp(requireContext(), 14));
            stage.addView(effect, lp);
            effect.play(HIT_MS / 2);
            GameUi.pop(stage, move + "\n" + (h.perfect ? "完美 " : "") + "-" + h.damage);
        }, HIT_MS / 2);
        stage.postDelayed(() -> {
            if (!isResumed()) {
                return;
            }
            render();
            if (h.defeated) {
                message = null;
                ChestDialog.show(requireContext(), this::render);
            }
        }, SHOW_MS);
    }

    // 每種動物衝過去的樣子不同 / Each animal attacks in its own way
    private void lunge(String species) {
        float d = Ui.dp(requireContext(), 74);
        float[] x = {0, -d, -d, 0};
        float[] y = {0, -d * 0.5f, -d * 0.5f, 0};
        float[] turn = {0, -14, -14, 0};
        switch (species) {
            case "WATER":   // 縮著殼轉一圈滑過去 / Spins across in its shell
                y = new float[]{0, -d * 0.2f, -d * 0.2f, 0};
                turn = new float[]{0, -360, -360, -360};
                break;
            case "RUN":     // 撲兩下 / Pounces twice
                x = new float[]{0, -d, -d * 0.5f, -d * 1.2f, 0};
                y = new float[]{0, -d * 0.7f, -d * 0.2f, -d * 0.5f, 0};
                turn = new float[]{0, -18, 0, -18, 0};
                break;
            case "BIKE":    // 先飛高再俯衝 / Climbs, then dives
                x = new float[]{0, -d * 0.2f, -d * 1.2f, 0};
                y = new float[]{0, -d * 1.7f, -d * 0.5f, 0};
                turn = new float[]{0, 12, -28, 0};
                break;
            default:        // 黑熊往前重重一擊 / The bear slams forward
                break;
        }
        ObjectAnimator.ofPropertyValuesHolder(pal,
                PropertyValuesHolder.ofFloat(View.TRANSLATION_X, x),
                PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, y),
                PropertyValuesHolder.ofFloat(View.ROTATION, turn)).setDuration(HIT_MS).start();
    }

    private void renderWon(Context c, GameState s) {
        page.addView(GameUi.text(c, "這週的魔王已經打倒了，下週一會出現新的魔王。", 15, false, R.color.text_primary), GameUi.below(c, 12));
        if (s.chests > 0) {
            MaterialButton open = GameUi.primary(c, "打開寶箱");
            open.setId(R.id.btn_open_chest);
            open.setOnClickListener(v -> ChestDialog.show(c, this::render));
            page.addView(open, GameUi.below(c, 12));
        }
    }

    // ===== 小隊傷害排行 / Squad damage ranking =====

    private void renderSquad(Context c, GameState s) {
        LinearLayout head = new LinearLayout(c);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(GameUi.text(c, "小隊傷害", 15, true, R.color.text_primary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView squad = GameUi.text(c, "我的小隊", 13, true, R.color.forest);
        squad.setId(R.id.btn_squad);
        squad.setGravity(Gravity.CENTER);
        squad.setMinHeight(Ui.dp(c, 44));
        squad.setPadding(Ui.dp(c, 12), 0, 0, 0);
        squad.setOnClickListener(v -> startActivity(new Intent(c, SquadActivity.class)));
        head.addView(squad);
        page.addView(head, GameUi.below(c, 6));

        List<GameState.Mate> all = new ArrayList<>(s.mates);
        all.add(new GameState.Mate("你", s.myDamage));
        all.sort((a, b) -> b.damage - a.damage);
        int top = Math.max(1, all.get(0).damage);
        for (GameState.Mate m : all) {
            page.addView(GameUi.bar(c, m.name, m.damage, top, String.valueOf(m.damage),
                    "你".equals(m.name) ? R.color.sport_run : R.color.moss), GameUi.below(c, 6));
        }
    }
}
