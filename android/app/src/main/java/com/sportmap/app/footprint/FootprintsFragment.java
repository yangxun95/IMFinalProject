package com.sportmap.app.footprint;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.sportmap.app.R;
import com.sportmap.app.common.ui.Segment;
import com.sportmap.app.stats.StatsFragment;

/**
 * 足跡分頁：上方「日誌／統計」切換，日誌是工作包 E 的時間軸，統計是工作包 F 的儀表板。
 * Footprints tab: a "Journal / Stats" switch; Journal is package E's timeline, Stats is package F's dashboard.
 */
public class FootprintsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_footprints, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Segment segment = new Segment(view.findViewById(R.id.segment), "日誌", "統計", this::show);
        segment.select(0);
        if (savedInstanceState == null) {
            show(0);
        }
    }

    // 0 = 日誌時間軸、1 = 統計儀表板 / 0 = journal timeline, 1 = stats dashboard
    private void show(int position) {
        Fragment child = position == 0 ? new TimelineFragment() : new StatsFragment();
        getChildFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.footprints_container, child)
                .commit();
    }
}
