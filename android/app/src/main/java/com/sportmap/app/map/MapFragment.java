package com.sportmap.app.map;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.sportmap.app.R;
import com.sportmap.app.checkin.CheckInActivity;
import com.sportmap.app.common.demo.DemoData;
import com.sportmap.app.common.model.Place;
import com.sportmap.app.common.network.ApiClient;
import com.sportmap.app.common.network.PlaceApi;
import com.sportmap.app.common.ui.Sports;
import com.sportmap.app.common.ui.Ui;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 畫面 1 地圖首頁（工作包 C）。
 * 地點從後端載入，連不到後端時改用示範資料；「已點亮」目前用示範資料，等工作包 D 的打卡 API。
 *
 * Screen 1: map home (work package C).
 * Places come from the backend, falling back to demo data; "lit" status is demo data until package D's check-in API exists.
 */
public class MapFragment extends Fragment {

    private MapView mapView;
    private ChipGroup chipGroup;
    private View cardSelected;
    private TextView textSelectedName;
    private TextView textSelectedInfo;
    private ImageView imageSelectedIcon;

    private final List<Place> places = new ArrayList<>();
    private String sportFilter = null;   // null = 全部 / all
    private Place selected;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // osmdroid 需要設定 User-Agent 才能下載地圖圖磚 / osmdroid needs a User-Agent to download tiles
        Context context = requireContext();
        Configuration.getInstance().setUserAgentValue(context.getPackageName());
        return inflater.inflate(R.layout.fragment_map, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        mapView = view.findViewById(R.id.map_view);
        chipGroup = view.findViewById(R.id.chip_group_sport);
        cardSelected = view.findViewById(R.id.card_selected);
        textSelectedName = view.findViewById(R.id.text_selected_name);
        textSelectedInfo = view.findViewById(R.id.text_selected_info);
        imageSelectedIcon = view.findViewById(R.id.image_selected_icon);

        setUpMap();
        setUpChips();

        view.findViewById(R.id.btn_check_in).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CheckInActivity.class)
                        .putExtra(CheckInActivity.EXTRA_PLACE_NAME, selected != null ? selected.name : "合歡山主峰")));
        view.findViewById(R.id.btn_view_place).setOnClickListener(v -> openPlaceDetail());
        view.findViewById(R.id.btn_trips).setOnClickListener(v ->
                Toast.makeText(requireContext(), "行程頁面在第六批製作", Toast.LENGTH_SHORT).show());

        loadPlaces(view);
    }

    // 地圖初始位置：整個台灣 / Initial camera: all of Taiwan
    private void setUpMap() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(7.4);
        mapView.getController().setCenter(new GeoPoint(23.7, 120.95));
    }

    // 建立「全部、登山、水上、路跑、自行車」篩選按鈕 / Build the sport filter chips
    private void setUpChips() {
        addChip("全部", null, true);
        for (String sport : Sports.ORDER) {
            addChip(Sports.label(sport), sport, false);
        }
    }

    private void addChip(String label, String sport, boolean checked) {
        Chip chip = (Chip) LayoutInflater.from(requireContext()).inflate(R.layout.item_chip, chipGroup, false);
        chip.setText(label);
        chip.setChecked(checked);
        chip.setOnCheckedChangeListener((button, isChecked) -> {
            if (isChecked) {
                sportFilter = sport;
                refreshMarkers();
            }
        });
        chipGroup.addView(chip);
    }

    // 向後端要地點，失敗就用示範資料 / Load places from the backend, or demo data on failure
    private void loadPlaces(View root) {
        ApiClient.create(PlaceApi.class).listPlaces().enqueue(new Callback<List<Place>>() {
            @Override
            public void onResponse(@NonNull Call<List<Place>> call, @NonNull Response<List<Place>> response) {
                if (!isAdded()) {
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    showPlaces(root, response.body(), false);
                } else {
                    showPlaces(root, DemoData.places(), true);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Place>> call, @NonNull Throwable t) {
                if (isAdded()) {
                    showPlaces(root, DemoData.places(), true);
                }
            }
        });
    }

    private void showPlaces(View root, List<Place> loaded, boolean isDemo) {
        places.clear();
        places.addAll(loaded);
        int lit = 0;
        for (Place p : places) {
            if (isLit(p)) {
                lit++;
            }
        }
        ((TextView) root.findViewById(R.id.text_lit_count)).setText("已點亮 " + lit + " / " + places.size() + " 個地點");
        ProgressBar progress = root.findViewById(R.id.progress_lit);
        progress.setMax(Math.max(1, places.size()));
        progress.setProgress(lit);
        if (isDemo) {
            Toast.makeText(requireContext(), "連不到後端，先顯示示範資料", Toast.LENGTH_SHORT).show();
        }
        refreshMarkers();
    }

    private boolean isLit(Place p) {
        return DemoData.LIT_PLACES.contains(p.name);
    }

    // 依篩選重畫 pin / Redraw pins for the current filter
    private void refreshMarkers() {
        mapView.getOverlays().clear();
        for (Place p : places) {
            if (sportFilter != null && !sportFilter.equals(p.sportType)) {
                continue;
            }
            Marker marker = new Marker(mapView);
            marker.setPosition(new GeoPoint(p.latitude, p.longitude));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setIcon(pinIcon(isLit(p)));
            marker.setTitle(p.name);
            marker.setOnMarkerClickListener((m, map) -> {
                select(p);
                return true;
            });
            mapView.getOverlays().add(marker);
        }
        if (selected != null && sportFilter != null && !sportFilter.equals(selected.sportType)) {
            cardSelected.setVisibility(View.GONE);
            selected = null;
        }
        mapView.invalidate();
    }

    // pin 圖示：已點亮森林綠、未造訪灰 / Pin icon: forest when lit, grey when unvisited
    private Drawable pinIcon(boolean lit) {
        Drawable icon = DrawableCompat.wrap(ContextCompat.getDrawable(requireContext(), R.drawable.ic_pin).mutate());
        DrawableCompat.setTint(icon, Ui.color(requireContext(), lit ? R.color.forest : R.color.pin_unvisited));
        return icon;
    }

    // 點 pin 後顯示下方卡片 / Show the bottom card for a tapped pin
    private void select(Place p) {
        selected = p;
        boolean lit = isLit(p);
        textSelectedName.setText(p.name);
        textSelectedInfo.setText(p.county + " · " + Sports.label(p.sportType) + " · " + (lit ? "已點亮" : "尚未造訪"));
        Ui.tint(imageSelectedIcon, lit ? R.color.forest : R.color.text_secondary);
        cardSelected.setVisibility(View.VISIBLE);
    }

    private void openPlaceDetail() {
        if (selected == null) {
            return;
        }
        startActivity(new Intent(requireContext(), PlaceDetailActivity.class)
                .putExtra(PlaceDetailActivity.EXTRA_NAME, selected.name)
                .putExtra(PlaceDetailActivity.EXTRA_COUNTY, selected.county)
                .putExtra(PlaceDetailActivity.EXTRA_SPORT, selected.sportType)
                .putExtra(PlaceDetailActivity.EXTRA_LIT, isLit(selected)));
    }

    // osmdroid 規定要跟著畫面暫停／恢復 / osmdroid must follow the fragment lifecycle
    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
    }
}
