# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project status

Graduation project (6-person team): **運動地圖** — a Taiwan outdoor-sports achievement map app (hiking, running, water sports, cycling on one map; focus is collecting and reviewing visits, not navigation). The repo currently holds only planning docs; no application code, build system, or tests exist yet. Planned stack: Java app with frontend, backend, and database. Code comments must be bilingual (Chinese + English).

The team is designing the UI from the function map before splitting up development.

## Function map (功能架構圖)

- Source: `docs/function-map/function-map.html`. The tree is plain data in the `MODULES` array at the top of the script; layout and connector lines are computed from it, so edit the array, not the positions.
- `docs/function-map/function-map.png` is rendered from the HTML. After editing the HTML, regenerate it with Playwright: open the file, screenshot the `#chart` element at `deviceScaleFactor: 2`.
- Structure: root 運動地圖 → 7 modules (會員基礎, 地圖地點, 打卡足跡, 遊戲化, 行程賽事, 社群, 整合管理) → 28 features. Feature #28 (Strava/Garmin integration and admin back office) is drawn as two boxes.

## Course requirements that shape the work

- The project must include information analysis and management features.
- At every meeting with the professor, each feature is demonstrated through an interactive screen; the professor does not read code. API or console output alone is not enough.
