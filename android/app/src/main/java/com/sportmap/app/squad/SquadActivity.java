package com.sportmap.app.squad;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.sportmap.app.R;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.ui.Rows;
import com.sportmap.app.common.ui.SimplePageActivity;
import com.sportmap.app.common.ui.Ui;
import com.sportmap.app.game.Game;
import com.sportmap.app.game.GameState;

import java.util.ArrayList;
import java.util.List;

/** 第 5 份「我的小隊」：看隊員、邀請好友 / Share 5, my squad: see the members and invite friends */
public class SquadActivity extends SimplePageActivity {

    private MaterialButton invite;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setPageTitle("我的小隊");
        invite = addBottomPrimary("邀請好友", 1);
        invite.setId(R.id.btn_invite);
        invite.setOnClickListener(v -> chooseFriend());
        render();
    }

    private void render() {
        GameState s = Game.get(this).state();
        content.removeAllViews();
        content.addView(text("小隊最多 " + GameState.MAX_SQUAD + " 人，一起打這週的" + s.boss().name + "。隊員是示範資料。",
                13, false, R.color.text_secondary));
        LinearLayout card = Rows.card(this);
        card.setId(R.id.list_squad);
        addMember(card, "我", s.myDamage);
        for (GameState.Mate m : s.mates) {
            addMember(card, m.name, m.damage);
        }
        content.addView(card);
        boolean full = s.mates.size() + 1 >= GameState.MAX_SQUAD;
        invite.setEnabled(!full);
        invite.setAlpha(full ? 0.5f : 1);
        invite.setText(full ? "小隊已經滿了" : "邀請好友");
    }

    private void addMember(LinearLayout card, String name, int damage) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Ui.dp(this, 60));
        row.addView(Ui.avatar(this, name, DemoData.avatarColor(name), 40, 0));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp.leftMargin = Ui.dp(this, 12);
        row.addView(text(name, 15, true, R.color.text_primary), lp);
        row.addView(text("傷害 " + damage, 13, false, R.color.text_secondary));
        if (card.getChildCount() > 0) {
            Rows.addDivider(card);
        }
        card.addView(row);
    }

    private void chooseFriend() {
        List<String> names = new ArrayList<>();
        for (String friend : DemoData.FRIENDS) {
            boolean in = "我".equals(friend);
            for (GameState.Mate m : Game.get(this).state().mates) {
                in |= m.name.equals(friend);
            }
            if (!in) {
                names.add(friend);
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("邀請好友（示範資料）")
                .setItems(names.toArray(new String[0]), (d, i) -> Game.get(this).invite(names.get(i), this::render))
                .show();
    }
}
