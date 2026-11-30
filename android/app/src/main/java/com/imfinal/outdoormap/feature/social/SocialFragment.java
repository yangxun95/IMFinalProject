package com.imfinal.outdoormap.feature.social;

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
 * 「社群」分頁（暫時的佔位畫面）。負責人請換成自己的畫面，參考 feature/checkin 的寫法。
 * "社群" tab (temporary placeholder). The owner replaces it; see feature/checkin as an example.
 */
public class SocialFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_placeholder, container, false);
        ((TextView) v.findViewById(R.id.placeholder_title)).setText("社群");
        ((TextView) v.findViewById(R.id.placeholder_modules)).setText("#22 安全分享與逾時提醒、#25 好友動態與排行榜、#26 分享與揪團、#27 團體挑戰");
        // TODO 負責人：把「待填」改成你的名字 / Owner: put your name here
        ((TextView) v.findViewById(R.id.placeholder_owner)).setText("負責人：待填");
        return v;
    }
}
