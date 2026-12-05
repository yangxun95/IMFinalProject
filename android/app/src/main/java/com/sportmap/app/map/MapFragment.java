package com.sportmap.app.map;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

import com.sportmap.app.R;
import com.sportmap.app.common.PlaceholderFragment;
import com.sportmap.app.common.model.Place;
import com.sportmap.app.common.network.ApiClient;
import com.sportmap.app.common.network.PlaceApi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 地圖分頁（工作包 C）。目前示範如何呼叫後端：顯示從後端載入的地點數量。
 * Map tab (work package C). For now it demonstrates a backend call by showing how many places loaded.
 */
public class MapFragment extends PlaceholderFragment {

    @Override
    protected String getTitle() {
        return "地圖";
    }

    @Override
    protected String getDescription() {
        return "工作包 C 地圖與地點：畫面 1 地圖首頁、2 地點詳情";
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView status = view.findViewById(R.id.placeholder_status);
        status.setText(R.string.map_loading);

        // 在背景向後端要地點資料，回來後更新畫面 / Ask the backend for places in the background, then update the screen
        ApiClient.create(PlaceApi.class).listPlaces().enqueue(new Callback<List<Place>>() {
            @Override
            public void onResponse(@NonNull Call<List<Place>> call, @NonNull Response<List<Place>> response) {
                if (!isAdded()) {
                    return;
                }
                List<Place> places = response.body();
                if (response.isSuccessful() && places != null) {
                    status.setText(getString(R.string.map_loaded, places.size()));
                } else {
                    status.setText(R.string.map_failed);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Place>> call, @NonNull Throwable t) {
                if (isAdded()) {
                    status.setText(R.string.map_failed);
                }
            }
        });
    }
}
