# 打卡模組後端 Check-in Module Backend（#8 GPS 打卡、#9 手動打卡）

Spring Boot 3 + Java 21 + H2（記憶體資料庫，免安裝 / in-memory, no install needed）

## 執行 Run
```bash
mvn spring-boot:run     # 啟動於 http://localhost:8080
mvn test                # 跑全部測試 / run all tests
```
H2 主控台 / console：http://localhost:8080/h2-console（JDBC URL：`jdbc:h2:mem:checkin`）

## API
所有請求都要帶 `X-User-Id` 標頭（之後由 #1 會員模組改成 JWT）。
All requests need an `X-User-Id` header (to be replaced by JWT from module #1).

| 方法 | 路徑 | 說明 |
|---|---|---|
| POST | `/api/checkins/manual` | #9 手動打卡（未驗證） / manual check-in (unverified) |
| POST | `/api/checkins/gps` | #8 GPS 打卡（驗證通過才存） / GPS check-in (saved only if verified) |
| GET | `/api/checkins` | 我的打卡紀錄 / my history |
| GET | `/api/checkins/visited-locations` | 已點亮的地點 ID（給地圖） / visited location IDs (for the map) |
| GET | `/api/locations` | 地點清單 / locations |

### 範例 Examples
```bash
# 手動補登象山 / manual check-in at Elephant Mountain
curl -X POST localhost:8080/api/checkins/manual -H "X-User-Id: 1" -H "Content-Type: application/json" \
  -d '{"locationId":2,"activityTime":"2025-01-01T10:00:00Z","note":"夜景很美"}'

# GPS 打卡玉山（在現場） / GPS check-in at Yushan (on site)
curl -X POST localhost:8080/api/checkins/gps -H "X-User-Id: 1" -H "Content-Type: application/json" \
  -d '{"locationId":1,"latitude":23.4701,"longitude":120.9573,"accuracyMeters":8,"mockLocation":false}'
```

## GPS 驗證規則 Verification rules
依序檢查，任一條不通過回 `422` 與錯誤代碼。 Checked in order; any failure returns `422` with a code.

| # | 規則 Rule | 代碼 Code | 預設值 Default |
|---|---|---|---|
| 1 | 模擬定位 Mock location | `MOCK_LOCATION` | — |
| 2 | GPS 精度 Accuracy | `LOW_ACCURACY` | ≤ 100 m |
| 3 | 定位時間新鮮度 Fix freshness | `STALE_TIMESTAMP` | ± 300 s |
| 4 | 距離 ≤ 半徑 + min(精度, 30 m) | `TOO_FAR` | 半徑依地點 per location |
| 5 | 同地點冷卻 Cooldown | `COOLDOWN` | 6 h |
| 6 | 瞬移偵測 Impossible travel | `IMPOSSIBLE_TRAVEL` | > 400 km/h |

手動打卡規則：時間不可在未來（`FUTURE_TIME`）、同地點同一天只能補登一次（`DUPLICATE_MANUAL`）。
手動打卡一律 `verified=false`，排行榜只計算已驗證紀錄。
Manual rules: no future time, one per location per day. Manual entries are always `verified=false`; leaderboards count verified only.

參數可在 `application.properties` 調整。 Parameters are in `application.properties`.

## 已知限制 Known limits
- 離島航班（如台北→金門）可能觸發瞬移偵測 / Outlying-island flights may trigger impossible-travel.
- `isMock()` 需 Android 12+；舊版用 `isFromMockProvider()` / `isMock()` needs Android 12+.
- 範例地點座標為近似值 / Sample coordinates are approximate.
