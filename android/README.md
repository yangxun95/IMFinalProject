# 戶外成就地圖 Android App（共用骨架）

## 第一次使用（每個組員都要做一次）

1. **安裝 Android Studio**：到官網 developer.android.com/studio 下載，一路按「下一步」安裝。第一次開啟時會自動下載 Android SDK，等它跑完。
2. **下載專案**：GitHub → 切換到正確的分支 → 綠色 `Code` → `Download ZIP`，然後解壓縮（會用 Git 的話直接 clone）。
3. **開啟專案**：Android Studio → `Open` → 選 **`android` 這個資料夾**（不是外層的 IMFinalProject）。
4. **等右下角的 Gradle 同步跑完**。第一次會下載很多東西，大約要 5–15 分鐘。
5. **建立模擬器**：右側 `Device Manager` → `+` → 選一台 Pixel → 下載一個系統映像（建議 API 34 或 35）→ Finish。
6. **執行**：按上方綠色 ▶ 按鈕，模擬器就會開啟 App。

## App 的架構

```
下方五個分頁：  地圖 ｜ 打卡 ｜ 成就 ｜ 社群 ｜ 我的
```

| 分頁 | 資料夾 | 功能編號 | 負責人 |
|---|---|---|---|
| 地圖 | `feature/map/` | #5 #6 #7 #21 #23 #24 | 待填 |
| 打卡 | `feature/checkin/` | #8 #9 #10 #11 #12 | 待填 |
| 成就 | `feature/achievement/` | #13 #15 #16 #17 #18 #19 #20 | 待填 |
| 社群 | `feature/social/` | #22 #25 #26 #27 | 待填 |
| 我的 | `feature/profile/` | #1 #2 #3 #4 #14 #28 | 待填 |

（功能編號怎麼分到各分頁，全組可以再討論調整）

## 程式在哪裡

```
app/src/main/java/com/imfinal/outdoormap/
├── MainActivity.java      【共用】App 外框和下方分頁，改之前先在群組討論
├── model/                 【共用】資料格式：Place 地點、CheckIn 打卡、User 使用者
├── data/AppRepository     【共用】唯一的資料來源，大家都從這裡存取資料
├── util/                  【共用】小工具：距離計算、類別顏色
└── feature/               ★ 各自的分頁，只改自己的資料夾
    ├── map/
    ├── checkin/           ← 完整範例，寫自己的分頁前先看這個
    ├── achievement/
    ├── social/
    └── profile/

app/src/main/res/
├── layout/                畫面檔，檔名用 fragment_<功能>_xxx.xml
├── values/colors.xml      【共用】顏色
├── values/strings_<功能>.xml   各自的文字檔
└── drawable/              圖示
```

## 打卡分頁 Demo 怎麼操作

教室裡收不到 GPS，所以有「Demo 模擬」按鈕：

1. 選「玉山主峰」→ 按「在台北車站」→ 按「GPS 打卡」→ **失敗**，顯示還有 184 公里
2. 按「在現場」→ 按「GPS 打卡」→ **成功**
3. 切到「地圖」分頁 → 玉山已經點亮成綠色
4. 回到「打卡」→ 選「墾丁南灣」→ 按「手動打卡」→ 成功，但標示為「未驗證」

想測試真實 GPS：在模擬器右側選 `⋯` → `Location`，輸入座標後按 `Set Location`，再按 App 裡的「取得我的真實位置」。
