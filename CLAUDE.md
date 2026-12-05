# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project status

Graduation project (6-person team): **運動地圖** — a Taiwan outdoor-sports achievement map app (hiking, running, water sports, cycling on one map; focus is collecting and reviewing visits, not navigation). The repo currently holds only planning docs; no application code, build system, or tests exist yet. Planned stack: Java app with frontend, backend, and database. Code comments must be bilingual (Chinese + English).

The UI prototype is finalized; the team is about to split up development by module. Proposed stack (pending team confirmation): Android app in Java, Spring Boot backend, MySQL, admin back office as Thymeleaf pages in the same backend — see `docs/TECH_STACK.md`.

## UI (finalized prototype)

- Interactive prototype: https://claude.ai/artifact/8UubJRkMxCZjnqx566JhLs — 30 app screens plus a web admin page. Each screen can be opened directly at `…#play-<ScreenName>` (e.g. `#play-CheckIn`).
- `docs/ui/SCREENS.md` maps every screen to its module and feature numbers (#1–#28) and lists features that still lack a screen (#19 自然探索任務, manual GPX upload for #11).
- `docs/ui/STYLE_GUIDE.md` is the single source for colors, type sizes, spacing and components. `docs/ui/android/` holds the matching `colors.xml`, `dimens.xml`, `themes.xml` to copy into the Android project; layouts reference these resources instead of hard-coded values.
- Fixed rules that are easy to break: the four sport colors and their order (登山 `#2E8540` → 水上 `#2F6DA8` → 路跑 `#D07A34` → 自行車 `#8E5BB5`) are used everywhere, including charts; status colors (verified green / 補登 clay / emergency red) are only used for those states and always paired with a text label; leaderboards count only verified check-ins.
- `docs/ui/prototype/` is a backup of the prototype source (`.dc.html` files). It only runs inside the prototype link, not when opened directly; use it to look up exact copy, spacing and demo data.

## Function map (功能架構圖)

- Source: `docs/function-map/function-map.html`. The tree is plain data in the `MODULES` array at the top of the script; layout and connector lines are computed from it, so edit the array, not the positions.
- `docs/function-map/function-map.png` is rendered from the HTML. After editing the HTML, regenerate it with Playwright: open the file, screenshot the `#chart` element at `deviceScaleFactor: 2`.
- Structure: root 運動地圖 → 7 modules (會員基礎, 地圖地點, 打卡足跡, 遊戲化, 行程賽事, 社群, 整合管理) → 28 features. Feature #28 (Strava/Garmin integration and admin back office) is drawn as two boxes.

## Course requirements that shape the work

- The project must include information analysis and management features.
- At every meeting with the professor, each feature is demonstrated through an interactive screen; the professor does not read code. API or console output alone is not enough.
