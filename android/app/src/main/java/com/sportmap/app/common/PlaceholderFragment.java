package com.sportmap.app.common;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.sportmap.app.R;

/**
 * 尚未開發的分頁共用的暫時畫面。負責人開工後，把自己的分頁改成不繼承這個類別。
 * Temporary screen shared by tabs that are not built yet. Owners stop extending this once they start.
 */
public abstract class PlaceholderFragment extends Fragment {

    // 分頁標題 / Tab title
    protected abstract String getTitle();

    // 這個分頁屬於哪個工作包、要做哪些畫面 / Which work package and screens this tab covers
    protected abstract String getDescription();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_placeholder, container, false);
        ((TextView) view.findViewById(R.id.placeholder_title)).setText(getTitle());
        ((TextView) view.findViewById(R.id.placeholder_description)).setText(getDescription());
        return view;
    }
}
