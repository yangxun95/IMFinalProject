package com.imfinal.outdoormap.feature.checkin;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.location.LocationManagerCompat;
import androidx.fragment.app.Fragment;

import com.imfinal.outdoormap.R;
import com.imfinal.outdoormap.data.AppRepository;
import com.imfinal.outdoormap.model.CheckIn;
import com.imfinal.outdoormap.model.Place;
import com.imfinal.outdoormap.util.GeoUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 「打卡」分頁：#9 手動打卡、#8 GPS 打卡。
 * 這也是給組員參考的範例：畫面怎麼寫、怎麼用 AppRepository 存取資料。
 *
 * "Check-in" tab: #9 manual and #8 GPS check-in.
 * Also the reference example for teammates: how to build a screen and use AppRepository.
 */
public class CheckInFragment extends Fragment {

    private final AppRepository repo = AppRepository.get();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.TAIWAN);
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.TAIWAN);

    private Place selectedPlace;                 // 目前選的地點 / Selected place
    private final Calendar manualDate = Calendar.getInstance(); // 手動打卡日期 / Manual check-in date

    // 「我」的位置；null 代表還沒定位 / "My" position; null = not located yet
    private Double myLat, myLng, myAccuracy;
    private boolean myIsMock = false;

    // 畫面元件 / Views
    private Button dateButton;
    private TextView myLocationText, resultText, statsText;
    private LinearLayout recordsContainer;

    /**
     * 向使用者要定位權限。Android 12 以上必須同時要求精確與大約位置。
     * Ask for location permission. Android 12+ requires asking for fine and coarse together.
     */
    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    (Map<String, Boolean> granted) -> {
                        if (Boolean.TRUE.equals(granted.get(Manifest.permission.ACCESS_FINE_LOCATION))
                                || Boolean.TRUE.equals(granted.get(Manifest.permission.ACCESS_COARSE_LOCATION))) {
                            fetchRealLocation();
                        } else {
                            showResult(false, "沒有定位權限，無法使用真實 GPS（可用下方模擬按鈕）");
                        }
                    });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_checkin, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dateButton = view.findViewById(R.id.checkin_date_button);
        myLocationText = view.findViewById(R.id.checkin_my_location);
        resultText = view.findViewById(R.id.checkin_result);
        statsText = view.findViewById(R.id.checkin_stats);
        recordsContainer = view.findViewById(R.id.checkin_records);

        setUpPlaceSpinner(view.findViewById(R.id.checkin_place_spinner));

        // ---------- #9 手動打卡 / Manual ----------
        manualDate.add(Calendar.DAY_OF_MONTH, -30); // 預設 30 天前 / Default: 30 days ago
        updateDateButton();
        dateButton.setOnClickListener(v -> pickDate());
        view.findViewById(R.id.checkin_manual_button).setOnClickListener(v -> {
            CheckInRules.Result r = CheckInRules.manual(selectedPlace,
                    manualDate.getTimeInMillis(), System.currentTimeMillis());
            showResult(r.ok, r.message);
        });

        // ---------- #8 GPS 打卡 / GPS ----------
        view.findViewById(R.id.checkin_real_gps_button).setOnClickListener(v -> requestRealLocation());

        // 模擬按鈕：在教室 Demo 時用 / Simulation buttons for classroom demos
        view.findViewById(R.id.checkin_sim_onsite).setOnClickListener(v ->
                setMyLocation(selectedPlace.latitude + 0.00018, selectedPlace.longitude, 10.0, false)); // 約 20 m / ~20 m
        view.findViewById(R.id.checkin_sim_taipei).setOnClickListener(v ->
                setMyLocation(25.0478, 121.5170, 10.0, false)); // 台北車站 / Taipei Main Station
        view.findViewById(R.id.checkin_sim_weak).setOnClickListener(v ->
                setMyLocation(selectedPlace.latitude, selectedPlace.longitude, 250.0, false));

        view.findViewById(R.id.checkin_gps_button).setOnClickListener(v -> {
            if (myLat == null) {
                showResult(false, "請先取得位置（真實 GPS 或模擬按鈕）");
                return;
            }
            CheckInRules.Result r = CheckInRules.gps(selectedPlace, myLat, myLng, myAccuracy,
                    myIsMock, System.currentTimeMillis());
            showResult(r.ok, r.message);
        });

        refreshRecords();
    }

    /** 地點下拉選單 / Place drop-down */
    private void setUpPlaceSpinner(Spinner spinner) {
        List<Place> places = repo.getPlaces();
        List<String> names = new ArrayList<>();
        for (Place p : places) names.add(p.name + "（" + p.category.label + "）");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        selectedPlace = places.get(0);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPlace = places.get(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    /** 跳出日期選擇器 / Show a date picker */
    private void pickDate() {
        new DatePickerDialog(requireContext(), (picker, y, m, d) -> {
            manualDate.set(y, m, d);
            updateDateButton();
        }, manualDate.get(Calendar.YEAR), manualDate.get(Calendar.MONTH),
                manualDate.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateButton() {
        dateButton.setText("活動日期：" + dateFormat.format(manualDate.getTime()));
    }

    // ---------------- 真實 GPS / Real GPS ----------------

    private void requestRealLocation() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fetchRealLocation();
        } else {
            permissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    /**
     * 向手機要一次目前位置。室內可能要等比較久或失敗，Demo 時可改用模擬按鈕。
     * Ask the phone for the current location once. Indoors it may be slow or fail; use simulation in demos.
     */
    @SuppressLint("MissingPermission") // 呼叫前已檢查權限 / Permission checked before calling
    private void fetchRealLocation() {
        LocationManager lm = (LocationManager) requireContext().getSystemService(Context.LOCATION_SERVICE);
        if (lm == null || !LocationManagerCompat.isLocationEnabled(lm)) {
            showResult(false, "請先開啟手機的定位功能");
            return;
        }
        String provider = lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                ? LocationManager.GPS_PROVIDER : LocationManager.NETWORK_PROVIDER;
        myLocationText.setText("定位中…");
        LocationManagerCompat.getCurrentLocation(lm, provider, new CancellationSignal(),
                ContextCompat.getMainExecutor(requireContext()), (Location loc) -> {
                    if (!isAdded()) return; // 使用者已離開此頁 / User left this tab
                    if (loc == null) {
                        myLocationText.setText("定位失敗，請到戶外或使用模擬按鈕");
                        return;
                    }
                    boolean mock = Build.VERSION.SDK_INT >= 31 ? loc.isMock() : loc.isFromMockProvider();
                    setMyLocation(loc.getLatitude(), loc.getLongitude(), (double) loc.getAccuracy(), mock);
                });
    }

    /** 更新「我」的位置 / Update "my" position */
    private void setMyLocation(double lat, double lng, double accuracy, boolean mock) {
        myLat = lat;
        myLng = lng;
        myAccuracy = accuracy;
        myIsMock = mock;
        myLocationText.setText(String.format(Locale.TAIWAN,
                "我的位置：%.5f, %.5f（誤差 %.0f 公尺）", lat, lng, accuracy));
    }

    // ---------------- 顯示 / Display ----------------

    /** 顯示成功（綠）或失敗（紅）訊息 / Show a success (green) or failure (red) message */
    private void showResult(boolean ok, String message) {
        resultText.setTextColor(ContextCompat.getColor(requireContext(), ok ? R.color.success : R.color.error));
        resultText.setText(message);
        refreshRecords();
    }

    /** 重畫打卡紀錄與統計 / Redraw the records list and stats */
    private void refreshRecords() {
        recordsContainer.removeAllViews();
        List<CheckIn> mine = repo.getMyCheckIns();
        int verified = 0;
        for (CheckIn c : mine) {
            if (c.verified) verified++;
            Place p = repo.findPlace(c.placeId);
            String when = c.type == CheckIn.Type.GPS
                    ? timeFormat.format(new Date(c.activityTimeMillis))
                    : dateFormat.format(new Date(c.activityTimeMillis));
            String line = when + "　" + (p != null ? p.name : "?") + "　"
                    + (c.type == CheckIn.Type.GPS ? "GPS" : "手動") + "　"
                    + (c.verified ? "✔ 已驗證" : "未驗證")
                    + (c.distanceMeters != null ? "　" + GeoUtils.format(c.distanceMeters) : "");

            TextView row = new TextView(requireContext());
            row.setText(line);
            row.setPadding(0, 8, 0, 8);
            recordsContainer.addView(row);
        }
        if (mine.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText("還沒有打卡紀錄");
            recordsContainer.addView(empty);
        }
        statsText.setText("已點亮 " + repo.getVisitedPlaceIds().size() + " / " + repo.getPlaces().size()
                + " 個地點　｜　已驗證 " + verified + " 筆");
    }
}
