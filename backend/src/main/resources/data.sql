-- 範例地點（座標為近似值，正式資料請以 #6 地點資料庫的政府開放資料為準）
-- Sample locations (approximate coordinates; real data comes from module #6's open government data)
INSERT INTO locations (name, category, county, latitude, longitude, check_in_radius_meters) VALUES
('玉山主峰 Yushan Main Peak',          'HIKING',  '南投縣', 23.4700, 120.9573, 50),
('象山親山步道 Elephant Mountain',      'HIKING',  '臺北市', 25.0272, 121.5707, 150),
('合歡山主峰 Hehuan Main Peak',         'HIKING',  '南投縣', 24.1417, 121.2722, 50),
('大佳河濱公園 Dajia Riverside Park',   'RUNNING', '臺北市', 25.0745, 121.5338, 300),
('日月潭向山遊客中心 Xiangshan Visitor Center', 'CYCLING', '南投縣', 23.8546, 120.8996, 200),
('墾丁南灣 Kenting South Bay',          'WATER',   '屏東縣', 21.9590, 120.7640, 300);
