# 台灣戶外運動成就地圖（畢業專題）

六人小組的畢業專題。App 把台灣的登山步道、路跑、水上運動、自行車四類活動整合在同一張地圖上，重點是收藏與回顧使用者真的去過的地方。

## 開發規定

- 用 Java 開發，最終成果是一支 App
- 要有前端、後端、資料庫
- 程式碼一律附中英雙語註解
- 題目要有資訊分析與管理功能

## ⭐ 教授開會規定：Demo 一定要有畫面

- **每次開會展示功能，都要有畫面**
- **畫面要能實際互動操作**（點按鈕、輸入資料、看到結果）
- **教授不看程式碼**，只看畫面操作的成果

因此：
- 每個功能完成時，要附一個可以操作的畫面版 Demo，不能只有後端 API 或 console 輸出
- 開會前先確認 Demo 能一鍵啟動，現場直接操作給教授看
- 畫面可以做得有趣（專題規定允許示意畫面有趣）

## ⭐ Android 共用規則（全組 vibe coding 都要遵守）

全組決定做 **Android App（Java）**，專案在 `android/` 資料夾。使用說明在 `android/README.md`。

AI 幫忙寫程式時必須遵守：

1. **只改自己負責的 `feature/<功能>/` 資料夾。** 每個分頁是一個 Fragment，參考 `feature/checkin/` 的寫法
2. **標成【共用】的檔案不能自己改**，要先在群組討論：`MainActivity`、`model/`、`data/AppRepository`、`util/`、`values/colors.xml`、`values/themes.xml`、`values/strings.xml`、`menu/bottom_nav.xml`
3. **資料一律用 `AppRepository.get()` 存取。** 不要自己另外建資料類別或資料清單；地點用 `Place`（不叫 Location，避免和 Android 內建類別撞名）、打卡用 `CheckIn`、使用者用 `User`
4. **顏色只能用 `@color/...` 或 `CategoryColors`**，不要在程式或 XML 裡寫色碼。類別色：登山綠、路跑橘、水上藍、自行車紫、未去過灰
5. **命名加功能前綴，避免撞名：**
   - 畫面檔：`fragment_<功能>_xxx.xml`
   - 元件 ID：`<功能>_xxx`，例如 `checkin_gps_button`
   - 文字放在自己的 `values/strings_<功能>.xml`
6. **寫法統一：** Java、用 `findViewById`、畫面用 XML 版面；不用 Kotlin、Compose 或 ViewBinding
7. **新增套件（dependencies）前要先在群組討論**
8. **Demo 要能在教室操作：** 需要 GPS、外部 API 的功能，要附「模擬」按鈕或假資料
9. 程式碼一律附中英雙語註解
10. **Git：** 每人一個分支（例如 `feature/checkin-小明`），每週整合一次到主分支

## 發表與文件重點

- 簡報要有頁碼／進度條
- 說明商業化可行性
- 圖表、分析圖要人工檢查
- 紙本補充資料越多越好
- 多用專業指標
- 要和市面上同類 App 比較，並提出優化
- 資料來源要標清楚，能回答教授追問
- 發表時 2 人上台講，1 人負責回答問題

## 目前進度

| 功能 | 負責 | 狀態 | 位置 |
|---|---|---|---|
| Android 共用骨架（五個分頁、共用資料、主題） | 本人 | 完成，**尚未在 Android Studio 實際編譯過** | `android/` |
| #9 手動打卡、#8 GPS 打卡（Android 版） | 本人 | 完成，含 Demo 模擬按鈕 | `android/.../feature/checkin/` |
| #9、#8 電腦視窗版 Demo | 本人 | 完成（Android 版跑起來前的備案） | `simple/CheckInApp.java` |
| #9、#8 文字練習版 | 本人 | console 版（學習用） | `simple/Main.java` |
| #9、#8 後端 API | 本人 | Spring Boot 版完成（之後接資料庫用） | `backend/` |
