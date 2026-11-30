package com.imfinal.outdoormap.feature.map;

import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.imfinal.outdoormap.R;
import com.imfinal.outdoormap.data.AppRepository;
import com.imfinal.outdoormap.model.Place;
import com.imfinal.outdoormap.util.CategoryColors;

/**
 * 「地圖」分頁（#5 #6 #7 #21 #23 #24）。
 * 暫時版：用清單顯示每個地點是灰色（沒去過）還是彩色（已點亮）。
 * 地圖負責人請把這頁換成真正的地圖，資料一樣從 AppRepository 拿。
 *
 * "Map" tab (#5 #6 #7 #21 #23 #24).
 * Temporary: a list showing each place as gray (not visited) or colored (lit up).
 * The map owner replaces this with a real map, still reading data from AppRepository.
 */
public class MapFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onResume() {
        super.onResume();
        // 每次回到這頁都重畫，才看得到剛打卡的結果 / Redraw on every visit to show new check-ins
        LinearLayout list = requireView().findViewById(R.id.map_place_list);
        list.removeAllViews();
        AppRepository repo = AppRepository.get();

        for (Place p : repo.getPlaces()) {
            boolean visited = repo.isVisited(p.id);
            int color = visited ? CategoryColors.of(requireContext(), p.category)
                    : CategoryColors.unvisited(requireContext());

            // 「●」用類別色，後面是地點名稱 / The "●" uses the category color
            SpannableString text = new SpannableString("●  " + p.name + "（" + p.category.label + "・"
                    + p.county + "）" + (visited ? "　已點亮" : ""));
            text.setSpan(new ForegroundColorSpan(color), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            TextView row = new TextView(requireContext());
            row.setText(text);
            row.setTextSize(18);
            row.setPadding(0, 16, 0, 16);
            list.addView(row);
        }
    }
}
