# 技術選擇建議 / Recommended Tech Stack

> 狀態：**已定案**（2026-12-05）。專案骨架已建好，怎麼執行見 [DEVELOPMENT.md](DEVELOPMENT.md)。

學校規定用 Java 開發 App，必須有前端、後端、資料庫，資料庫用 MySQL。以下選擇讓**前端、後端、管理後台全部用 Java**，組員只要學一種語言。

## 架構

```
Android App（Java）  ──HTTP／JSON──▶  Spring Boot 後端（Java）  ──▶  MySQL
                                        └─ 管理後台網頁（Thymeleaf，同一個後端）
```

## 前端：Android App（Java）

| 項目 | 建議 | 說明 |
|---|---|---|
| 開發工具 | Android Studio | 語言選 Java |
| 介面 | XML 版面＋Material Components | 已套用 `android/app/src/main/res/values/themes.xml` 的主題 |
| 呼叫後端 | Retrofit＋Gson | 把後端的 JSON 自動轉成 Java 物件 |
| 地圖 | 自製的手繪台灣地圖（`map/TaiwanMapView.java`） | 和 UI 原型一樣的台灣輪廓，用經緯度放 pin；不需要網路、不能縮放（2026-12-06 決定）。之後若需要真實地圖，可加 osmdroid（OpenStreetMap，免金鑰） |
| 定位 | Google Play services 的 FusedLocationProviderClient | GPS 打卡 |
| 照片 EXIF | androidx.exifinterface | 讀照片的拍攝位置與時間（照片補登） |
| 圖片載入 | Glide | 日誌相簿 |
| 圖表 | 自製圖表元件（`stats/StackedBarChartView.java`、`stats/LineChartView.java`） | 統計儀表板的長條圖與折線圖，配色、間距和點選效果與 UI 原型一致，不需要外部圖表套件 |

## 後端：Spring Boot（Java 17）

| 項目 | 建議 | 說明 |
|---|---|---|
| 框架 | Spring Boot 3＋Spring Web | 提供 REST API |
| 資料庫存取 | Spring Data JPA＋MySQL Connector/J | 用 Java 類別對應資料表，不用手寫大部分 SQL |
| 登入 | Spring Security＋JWT，密碼用 BCrypt 加密 | 對應註冊、登入、密碼錯誤鎖定 |
| 管理後台 | Thymeleaf | 和後端在同一個專案，不需要另外學前端框架 |
| 建置 | Maven | 用 Spring Initializr（start.spring.io）產生專案 |

## 資料庫：MySQL 8

主要資料表（之後會另外寫詳細欄位）：使用者、地點、打卡紀錄、徽章、使用者徽章、日誌、照片、好友關係、揪團、團體挑戰、行程、賽事、通知。

## 外部資料

| 用途 | 來源 |
|---|---|
| 天氣預報 | 中央氣象署開放資料平台 |
| Strava 匯入 | Strava API（OAuth 授權） |

## 開會展示方式

後端跑在其中一台筆電上，Android 模擬器用 `10.0.2.2` 連到該筆電的後端；用實體手機的話，手機和筆電要在同一個 Wi‑Fi。
