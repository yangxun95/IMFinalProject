package com.imfinal.outdoormap.feature.achievement;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.imfinal.outdoormap.R;

/**
 * 「成就」分頁（暫時的佔位畫面）。負責人請換成自己的畫面，參考 feature/checkin 的寫法。
 * "成就" tab (temporary placeholder). The owner replaces it; see feature/checkin as an example.
 */
public class AchievementFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_placeholder, container, false);
        ((TextView) v.findViewById(R.id.placeholder_title)).setText("成就");
        ((TextView) v.findViewById(R.id.placeholder_modules)).setText("#13 成就紀念牆、#15 徽章與成就進度、#16 稀有度、#17 集章冊、#18 稱號、#19 自然探索任務、#20 季節限定");
        // TODO 負責人：把「待填」改成你的名字 / Owner: put your name here
        ((TextView) v.findViewById(R.id.placeholder_owner)).setText("負責人：待填");
        return v;
    }
}
