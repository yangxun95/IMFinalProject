package com.sportmap.app.pal;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.sportmap.app.MainActivity;
import com.sportmap.app.R;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.game.AdventureFragment;
import com.sportmap.app.game.GameArt;
import com.sportmap.app.game.GamePage;
import com.sportmap.app.game.GameState;
import com.sportmap.app.game.GameUi;

import java.util.Collections;

/**
 * 第 1 份「動物夥伴」：孵蛋、取名、摸摸、餵食、升級和圖鑑。
 * Share 1, companion: hatching, naming, petting, feeding, levelling up and the animal book.
 */
public class PalFragment extends GamePage {

    private static final int NAME_LENGTH = 6;

    private FrameLayout stage;
    private ImageView pal;
    private boolean naming;     // 取名對話框開著，避免重複跳 / The name dialog is open; do not open it twice

    @Override
    protected void render() {
        Context c = requireContext();
        GameState s = game().state();
        page.removeAllViews();

        stage = GameUi.stage(c, R.drawable.game_bg_hills);
        pal = new ImageView(c);
        pal.setId(R.id.image_pal);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.dp(c, 210), Ui.dp(c, 210),
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = Ui.dp(c, 10);
        stage.addView(pal, lp);
        page.addView(stage, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 270)));

        if (!s.hatched()) {
            renderEgg(c, s);
            return;
        }
        pal.setImageDrawable(GameArt.pal(c, s.species, s.stage(), s.wornGear, false));
        pal.setPivotX(Ui.dp(c, 105));
        pal.setPivotY(Ui.dp(c, 210));
        float size = s.stage() == 1 ? 0.76f : s.stage() == 2 ? 0.94f : 1.02f;
        pal.setScaleX(size);
        pal.setScaleY(size);
        pal.setContentDescription("摸摸" + s.palName);
        pal.setOnClickListener(v -> pet());

        LinearLayout head = new LinearLayout(c);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = GameUi.text(c, s.palName, 20, true, R.color.text_primary);
        name.setId(R.id.text_pal_name);
        head.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView level = GameUi.text(c, "第 " + s.level() + " 級 · " + GameArt.stageName(s.stage()), 13, true, R.color.status_verified_text);
        level.setId(R.id.text_pal_level);
        level.setBackgroundResource(R.drawable.bg_tag_verified);
        level.setPadding(Ui.dp(c, 10), Ui.dp(c, 3), Ui.dp(c, 10), Ui.dp(c, 3));
        head.addView(level);
        page.addView(head, GameUi.below(c, 12));

        page.addView(GameUi.bar(c, "心情", s.mood, 100,
                s.mood >= 85 ? "超開心" : s.mood >= 50 ? "不錯" : "想你了", R.color.sport_run), GameUi.below(c, 8));
        int xp = s.xp % GameState.XP_PER_LEVEL;
        page.addView(GameUi.bar(c, "成長", xp, GameState.XP_PER_LEVEL, xp + " / " + GameState.XP_PER_LEVEL,
                R.color.forest), GameUi.below(c, 8));

        LinearLayout buttons = new LinearLayout(c);
        MaterialButton feed = GameUi.primary(c, "餵食（" + s.food + "）");
        feed.setId(R.id.btn_feed);
        feed.setEnabled(s.food > 0);
        feed.setAlpha(s.food > 0 ? 1 : 0.5f);
        feed.setOnClickListener(v -> feed());
        buttons.addView(feed, new LinearLayout.LayoutParams(0, Ui.dp(c, 50), 1));
        LinearLayout.LayoutParams right = new LinearLayout.LayoutParams(0, Ui.dp(c, 50), 1);
        right.leftMargin = Ui.dp(c, 10);
        buttons.addView(checkInButton(c, false), right);
        page.addView(buttons, GameUi.below(c, 14));
        page.addView(bossCard(c, s), GameUi.below(c, 12));
        renderBook(c, s);

        if (s.palName.equals(GameArt.speciesName(s.species)) && s.xp == 0) {
            askName(s);
        }
    }

    // ===== 蛋 / The egg =====

    private void renderEgg(Context c, GameState s) {
        int done = s.egg.size();
        pal.setImageResource(GameArt.egg(done));
        pal.setContentDescription("蛋");
        pal.setOnClickListener(v -> GameUi.hop(pal));
        TextView t = GameUi.text(c, done == 0 ? "一顆會發熱的蛋。去運動三次，牠就會孵出來。"
                : "蛋裂開了一點，還差 " + (GameState.EGG_CHECK_INS - done) + " 次打卡。", 15, false, R.color.text_primary);
        t.setId(R.id.text_egg);
        page.addView(t, GameUi.below(c, 14));
        page.addView(GameUi.bar(c, "孵化", done, GameState.EGG_CHECK_INS,
                done + " / " + GameState.EGG_CHECK_INS + " 次", R.color.sport_run), GameUi.below(c, 12));
        page.addView(checkInButton(c, true), GameUi.below(c, 16));
        renderBook(c, s);
    }

    private MaterialButton checkInButton(Context c, boolean primary) {
        MaterialButton b = primary ? GameUi.primary(c, "去打卡") : GameUi.secondary(c, "去打卡");
        b.setId(R.id.btn_go_check_in);
        b.setOnClickListener(v -> ((MainActivity) requireActivity()).openTab(R.id.nav_map));
        return b;
    }

    // ===== 互動 / Interactions =====

    private void pet() {
        game().pet(() -> {
            GameState s = game().state();
            pal.setImageDrawable(GameArt.pal(requireContext(), s.species, s.stage(), s.wornGear, true));
            GameUi.hop(pal);
            GameUi.pop(stage, "喜歡");
            // 笑一下再恢復 / Smile for a moment
            pal.postDelayed(() -> {
                if (isResumed()) {
                    render();
                }
            }, 1000);
        });
    }

    private void feed() {
        game().feed(evolved -> {
            render();
            GameUi.hop(pal);
            GameUi.pop(stage, "成長 +20");
            if (evolved) {
                GameState s = game().state();
                GameUi.dialog(requireContext(), GameArt.pal(requireContext(), s.species, s.stage(), s.wornGear, true),
                        s.palName + "進化了", (s.stage() == 3 ? "變成傳說中的" : "長成一隻大") + GameArt.speciesName(s.species)
                                + "，出招傷害也變高了。", null, "太棒了", () -> { });
            }
        });
    }

    private void askName(GameState s) {
        if (naming) {
            return;
        }
        naming = true;
        Context c = requireContext();
        EditText input = new EditText(c);
        input.setId(R.id.input_pal_name);
        input.setHint("幫牠取名字，最多 " + NAME_LENGTH + " 個字");
        input.setSingleLine(true);
        input.setGravity(Gravity.CENTER);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(NAME_LENGTH)});
        GameUi.dialog(c, GameArt.pal(c, s.species, 1, Collections.emptyList(), true),
                "孵出一隻" + GameArt.speciesName(s.species) + "寶寶",
                "因為你最常做的運動是" + Sports.label(s.species) + "。", input, "就叫這個名字", () -> {
                    naming = false;
                    String name = input.getText().toString().trim();
                    // 沒填就用「小」加最後一個字，才不會一直問 / Left empty: a short default, so it is not asked again
                    String species = GameArt.speciesName(s.species);
                    game().rename(name.isEmpty() ? "小" + species.substring(species.length() - 1) : name, this::render);
                });
    }

    // ===== 下面的卡片 / Cards below =====

    private View bossCard(Context c, GameState s) {
        LinearLayout card = new LinearLayout(c);
        card.setId(R.id.card_boss);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Ui.rounded(Ui.color(c, R.color.boss_night), Ui.dp(c, 16)));
        int pad = Ui.dp(c, 12);
        card.setPadding(pad, pad, pad, pad);
        ImageView art = new ImageView(c);
        art.setImageResource(GameArt.boss(s));
        art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.addView(art, new LinearLayout.LayoutParams(Ui.dp(c, 76), Ui.dp(c, 56)));
        boolean won = s.bossHp() == 0;
        LinearLayout words = new LinearLayout(c);
        words.setOrientation(LinearLayout.VERTICAL);
        words.addView(GameUi.text(c, s.boss().name + (won ? "被打倒了" : "還剩 " + s.bossHp()), 15, true, R.color.text_on_dark));
        words.addView(GameUi.text(c, won ? "下週一會出現新的魔王" : "你有 " + s.attacksLeft() + " 次出招，去挑戰", 13, false, R.color.text_on_dark));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp.leftMargin = pad;
        card.addView(words, lp);
        card.setOnClickListener(v -> openPage(AdventureFragment.BOSS));
        return card;
    }

    // 圖鑑：還沒遇到的只畫影子 / The animal book: unmet animals are silhouettes
    private void renderBook(Context c, GameState s) {
        page.addView(GameUi.text(c, "圖鑑", 15, true, R.color.text_primary), GameUi.below(c, 18));
        LinearLayout row = new LinearLayout(c);
        for (String sport : Sports.ORDER) {
            boolean met = sport.equals(s.species);
            LinearLayout cell = new LinearLayout(c);
            cell.setOrientation(LinearLayout.VERTICAL);
            ImageView art = new ImageView(c);
            Drawable d = GameArt.portrait(c, sport);
            if (!met) {
                d.setColorFilter(Color.rgb(0xC8, 0xC2, 0xB2), PorterDuff.Mode.SRC_IN);
            }
            art.setImageDrawable(d);
            art.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            cell.addView(art, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(c, 72)));
            TextView t = GameUi.text(c, met ? GameArt.speciesName(sport) : "常做" + Sports.label(sport), 12, met, R.color.text_secondary);
            t.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.addView(t);
            row.addView(cell, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        page.addView(row, GameUi.below(c, 6));
    }
}
