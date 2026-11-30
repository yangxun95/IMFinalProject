import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 打卡功能畫面版 Demo：#9 手動打卡、#8 GPS 打卡
 * Check-in demo with a GUI: #9 manual check-in, #8 GPS check-in
 *
 * 執行方式 How to run:  java CheckInApp.java
 *
 * 操作 How to use:
 *   1. 點地圖上的圓點選地點 / Click a pin on the map to select a place
 *   2. 按「手動打卡」或「GPS 打卡」 / Press "Manual" or "GPS" check-in
 *   3. 點地圖空白處 = 把「我」移到那裡 / Click empty map area = move "me" there
 *   灰色 = 還沒去過；打卡成功後變彩色 / Gray = not visited; turns colored after check-in
 */
public class CheckInApp {

    // =========================================================
    // 第 1 步：地點 Step 1: A location
    // =========================================================
    static class Location {
        String name;       // 地點名稱 name
        String category;   // 類別：登山/路跑/水上/自行車 category
        double lat;        // 緯度 latitude
        double lng;        // 經度 longitude
        int radius;        // 打卡半徑（公尺） check-in radius (m)
        boolean visited;   // 是否去過（決定 pin 是灰色還是彩色） visited? (gray or colored pin)

        Location(String name, String category, double lat, double lng, int radius) {
            this.name = name;
            this.category = category;
            this.lat = lat;
            this.lng = lng;
            this.radius = radius;
        }
    }

    // =========================================================
    // 第 2 步：打卡紀錄 Step 2: A check-in record
    // =========================================================
    static class CheckIn {
        Location location;
        String type;        // "手動 MANUAL" 或 or "GPS"
        boolean verified;   // 是否已驗證 verified?
        String time;        // 打卡時間或活動日期 time / activity date
        String distance;    // 與地點的距離（手動打卡為 "-"） distance ("-" for manual)

        CheckIn(Location location, String type, boolean verified, String time, String distance) {
            this.location = location;
            this.type = type;
            this.verified = verified;
            this.time = time;
            this.distance = distance;
        }
    }

    // 打卡結果：成功或失敗 + 訊息 / Check-in result: ok or not + message
    static class Result {
        boolean ok;
        String message;

        Result(boolean ok, String message) {
            this.ok = ok;
            this.message = message;
        }
    }

    // =========================================================
    // 第 3 步：計算兩點距離（Haversine 公式），回傳公尺
    // Step 3: Distance between two points (Haversine), in meters
    // =========================================================
    static double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double R = 6371000; // 地球半徑（公尺） Earth radius (m)
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                 + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    // =========================================================
    // 第 4 步：#9 手動打卡規則 Step 4: #9 Manual check-in rule
    // 只檢查日期不能在未來；成功後標記為「未驗證」
    // Only checks the date is not in the future; saved as "unverified"
    // =========================================================
    Result manualCheckIn(Location place, LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            return new Result(false, "失敗：日期不可以在未來 / Date cannot be in the future");
        }
        records.add(new CheckIn(place, "手動 MANUAL", false, date.toString(), "-"));
        place.visited = true; // 地圖上點亮 light up the pin
        return new Result(true, "成功：手動打卡「" + place.name + "」（未驗證，不列入排行榜）");
    }

    // =========================================================
    // 第 5 步：#8 GPS 打卡規則 Step 5: #8 GPS check-in rules
    // 檢查 1：GPS 誤差 ≤ 100 公尺 / Check 1: GPS error <= 100 m
    // 檢查 2：距離 ≤ 地點半徑   / Check 2: distance <= radius
    // =========================================================
    Result gpsCheckIn(Location place, double myLat, double myLng, double accuracy) {
        // 檢查 1 Check 1
        if (accuracy > 100) {
            return new Result(false, String.format(
                    "失敗：GPS 訊號太差（誤差 %.0f 公尺，需 ≤ 100）", accuracy));
        }
        // 檢查 2 Check 2
        double d = distanceMeters(myLat, myLng, place.lat, place.lng);
        if (d > place.radius) {
            return new Result(false, String.format(
                    "失敗：離「%s」還有 %s（需在 %d 公尺內）", place.name, formatDistance(d), place.radius));
        }
        // 都通過 → 已驗證 / All passed → verified
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        records.add(new CheckIn(place, "GPS", true, now, String.format("%.0f m", d)));
        place.visited = true;
        return new Result(true, String.format("成功：GPS 打卡「%s」，距離 %.0f 公尺，已驗證！", place.name, d));
    }

    /** 距離太遠時改用公里顯示 / Show km when far */
    static String formatDistance(double meters) {
        return meters >= 1000 ? String.format("%.1f 公里", meters / 1000) : String.format("%.0f 公尺", meters);
    }

    /** 類別對應的顏色 / Color for each category */
    static Color colorOf(String category) {
        switch (category) {
            case "登山": return new Color(46, 160, 67);    // 綠 green
            case "路跑": return new Color(240, 140, 0);    // 橘 orange
            case "水上": return new Color(30, 120, 220);   // 藍 blue
            case "自行車": return new Color(150, 70, 200); // 紫 purple
            default: return Color.GRAY;
        }
    }

    // =========================================================
    // 資料 Data（座標為近似值 / approximate coordinates）
    // =========================================================
    List<Location> locations = new ArrayList<>();
    List<CheckIn> records = new ArrayList<>();
    Location selected;               // 目前選到的地點 currently selected place
    double myLat = 25.0478;          // 「我」的位置，預設台北車站 "my" position, default Taipei Main Station
    double myLng = 121.5170;

    // 畫面元件 UI components
    JFrame frame;
    MapPanel map;
    JComboBox<String> placeBox;
    JTextField dateField, latField, lngField, accField;
    JLabel resultLabel, statsLabel;
    DefaultTableModel tableModel;

    // =========================================================
    // 第 6 步：建立視窗 Step 6: Build the window
    // =========================================================
    CheckInApp() {
        locations.add(new Location("玉山主峰", "登山", 23.4700, 120.9573, 50));
        locations.add(new Location("象山步道", "登山", 25.0272, 121.5707, 150));
        locations.add(new Location("合歡山主峰", "登山", 24.1417, 121.2722, 50));
        locations.add(new Location("高雄愛河", "路跑", 22.6240, 120.2870, 300));
        locations.add(new Location("日月潭環湖", "自行車", 23.8546, 120.8996, 200));
        locations.add(new Location("墾丁南灣", "水上", 21.9590, 120.7640, 300));
        selected = locations.get(0);

        frame = new JFrame("台灣戶外運動成就地圖 - 打卡 Demo");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(8, 8));

        map = new MapPanel();
        frame.add(map, BorderLayout.CENTER);
        frame.add(buildControlPanel(), BorderLayout.EAST);
        frame.add(buildTablePanel(), BorderLayout.SOUTH);

        refresh();
        frame.setSize(1100, 800);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /** 右側控制面板 / Right-side control panel */
    JPanel buildControlPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(360, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 8));

        // --- 選地點 Select place ---
        JPanel placePanel = section("1. 選擇地點 Select place");
        placeBox = new JComboBox<>();
        for (Location l : locations) placeBox.addItem(l.name + "（" + l.category + "）");
        placeBox.addActionListener(e -> {
            selected = locations.get(placeBox.getSelectedIndex());
            map.repaint();
        });
        placePanel.add(placeBox);
        panel.add(placePanel);

        // --- #9 手動打卡 Manual ---
        JPanel manualPanel = section("2. #9 手動打卡 Manual check-in");
        manualPanel.add(new JLabel("活動日期 Date (yyyy-MM-dd)："));
        dateField = new JTextField(LocalDate.now().minusDays(30).toString());
        manualPanel.add(dateField);
        JButton manualBtn = bigButton("手動打卡 Manual");
        manualBtn.addActionListener(e -> {
            try {
                LocalDate date = LocalDate.parse(dateField.getText().trim());
                show(manualCheckIn(selected, date));
            } catch (Exception ex) {
                show(new Result(false, "失敗：日期格式要像 2025-10-10"));
            }
        });
        manualPanel.add(manualBtn);
        panel.add(manualPanel);

        // --- #8 GPS 打卡 GPS ---
        JPanel gpsPanel = section("3. #8 GPS 打卡 GPS check-in");
        gpsPanel.add(new JLabel("緯度 Lat ｜ 經度 Lng ｜ 誤差 m："));
        JPanel fields = new JPanel(new GridLayout(1, 3, 4, 0));
        latField = new JTextField();
        lngField = new JTextField();
        accField = new JTextField("10");
        fields.add(latField);
        fields.add(lngField);
        fields.add(accField);
        gpsPanel.add(fields);

        gpsPanel.add(new JLabel("快速模擬 Quick simulate："));
        JPanel quick = new JPanel(new GridLayout(1, 3, 4, 0));
        JButton nearBtn = new JButton("在現場");
        JButton taipeiBtn = new JButton("在台北車站");
        JButton weakBtn = new JButton("訊號很差");
        // 在現場：放在地點北方約 20 公尺 / On site: ~20 m north of the place
        nearBtn.addActionListener(e -> setMyPosition(selected.lat + 0.00018, selected.lng, 10));
        taipeiBtn.addActionListener(e -> setMyPosition(25.0478, 121.5170, 10));
        weakBtn.addActionListener(e -> setMyPosition(selected.lat, selected.lng, 250));
        quick.add(nearBtn);
        quick.add(taipeiBtn);
        quick.add(weakBtn);
        gpsPanel.add(quick);

        JButton gpsBtn = bigButton("GPS 打卡 GPS check-in");
        gpsBtn.addActionListener(e -> {
            try {
                double lat = Double.parseDouble(latField.getText().trim());
                double lng = Double.parseDouble(lngField.getText().trim());
                double acc = Double.parseDouble(accField.getText().trim());
                myLat = lat;
                myLng = lng;
                show(gpsCheckIn(selected, lat, lng, acc));
            } catch (NumberFormatException ex) {
                show(new Result(false, "失敗：緯度、經度、誤差都要填數字"));
            }
        });
        gpsPanel.add(gpsBtn);
        panel.add(gpsPanel);

        // --- 結果 Result ---
        JPanel resultPanel = section("4. 結果 Result");
        resultLabel = new JLabel(wrap("請選地點後按打卡"));
        resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 15f));
        resultLabel.setVerticalAlignment(SwingConstants.TOP);
        resultLabel.setPreferredSize(new Dimension(320, 80));
        resultLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        resultPanel.add(resultLabel);
        statsLabel = new JLabel();
        resultPanel.add(statsLabel);
        panel.add(resultPanel);

        // 每一區裡的元件都靠左對齊 / Left-align everything inside each section
        for (Component sec : panel.getComponents()) {
            for (Component c : ((JPanel) sec).getComponents()) {
                ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
        }
        panel.add(Box.createVerticalGlue());
        setMyPosition(myLat, myLng, 10);
        return panel;
    }

    /** 下方打卡紀錄表 / Bottom check-in records table */
    JScrollPane buildTablePanel() {
        tableModel = new DefaultTableModel(
                new String[]{"時間 Time", "地點 Place", "類別 Category", "方式 Type", "驗證 Verified", "距離 Distance"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false; // 表格只能看不能改 read-only
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(0, 170));
        scroll.setBorder(new TitledBorder("我的打卡紀錄 My check-ins"));
        return scroll;
    }

    /** 更新「我」的位置並同步到輸入框 / Move "me" and sync the input fields */
    void setMyPosition(double lat, double lng, double accuracy) {
        myLat = lat;
        myLng = lng;
        latField.setText(String.format("%.5f", lat));
        lngField.setText(String.format("%.5f", lng));
        accField.setText(String.format("%.0f", accuracy));
        map.repaint();
    }

    /** 顯示結果並更新畫面 / Show the result and refresh the screen */
    void show(Result r) {
        resultLabel.setForeground(r.ok ? new Color(20, 130, 50) : new Color(200, 30, 30));
        resultLabel.setText(wrap(r.message));
        refresh();
    }

    /** 重畫表格、統計與地圖 / Redraw table, stats and map */
    void refresh() {
        tableModel.setRowCount(0);
        for (int i = records.size() - 1; i >= 0; i--) { // 新的在上面 newest first
            CheckIn c = records.get(i);
            tableModel.addRow(new Object[]{c.time, c.location.name, c.location.category, c.type,
                    c.verified ? "已驗證 ✔" : "未驗證", c.distance});
        }
        long lit = locations.stream().filter(l -> l.visited).count();
        long verified = records.stream().filter(c -> c.verified).count();
        statsLabel.setText("<html>已點亮 " + lit + " / " + locations.size() + " 個地點"
                + "　｜　已驗證 " + verified + " 筆</html>");
        map.repaint();
    }

    // ---------- 小工具：統一外觀 Helpers for a consistent look ----------
    JPanel section(String title) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
                new TitledBorder(title), BorderFactory.createEmptyBorder(4, 6, 6, 6)));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));
        return p;
    }

    /** 長文字自動換行 / Wrap long text */
    static String wrap(String text) {
        return "<html><body style='width:240px'>" + text + "</body></html>";
    }

    JButton bigButton(String text) {
        JButton b = new JButton(text);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 15f));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        return b;
    }

    // =========================================================
    // 第 7 步：畫台灣地圖 Step 7: Draw the Taiwan map
    // 經緯度 → 螢幕座標，畫海岸線、地點 pin、「我」的位置
    // lat/lng → screen pixels; draws coastline, pins and "me"
    // =========================================================
    class MapPanel extends JPanel {
        // 地圖範圍 Map bounds
        final double minLng = 119.9, maxLng = 122.2, minLat = 21.8, maxLat = 25.45;
        // 經度方向要縮小（緯度越高經線越密） shrink longitude so the island is not stretched
        final double kx = Math.cos(Math.toRadians(23.7));
        double scale, ox, oy;

        // 台灣海岸線（簡化版，約 24 個點） Simplified Taiwan coastline (~24 points)
        final double[][] coast = {
                {25.30, 121.53}, {25.12, 121.92}, {25.01, 122.00}, {24.60, 121.85}, {24.30, 121.75},
                {23.98, 121.62}, {23.50, 121.50}, {23.10, 121.40}, {22.75, 121.18}, {22.30, 120.90},
                {21.90, 120.85}, {21.95, 120.70}, {22.37, 120.59}, {22.62, 120.27}, {23.00, 120.12},
                {23.40, 120.15}, {23.80, 120.25}, {24.15, 120.48}, {24.55, 120.70}, {24.85, 120.92},
                {25.05, 121.05}, {25.18, 121.40}
        };

        MapPanel() {
            setBackground(new Color(190, 225, 245)); // 海 sea
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    // 點到 pin → 選地點；點空白處 → 移動「我」
                    // Clicked a pin → select it; clicked elsewhere → move "me"
                    for (int i = 0; i < locations.size(); i++) {
                        Point p = toScreen(locations.get(i).lat, locations.get(i).lng);
                        if (p.distance(e.getPoint()) < 14) {
                            placeBox.setSelectedIndex(i);
                            return;
                        }
                    }
                    double lat = maxLat - (e.getY() - oy) / scale;
                    double lng = minLng + (e.getX() - ox) / (scale * kx);
                    setMyPosition(lat, lng, Double.parseDouble(accField.getText().trim()));
                }
            });
        }

        /** 經緯度轉螢幕座標 / lat/lng to screen point */
        Point toScreen(double lat, double lng) {
            return new Point((int) (ox + (lng - minLng) * kx * scale), (int) (oy + (maxLat - lat) * scale));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // 算出縮放比例，讓台灣置中 / Fit and center Taiwan in the panel
            double w = (maxLng - minLng) * kx, h = maxLat - minLat;
            scale = Math.min(getWidth() / w, getHeight() / h) * 0.95;
            ox = (getWidth() - w * scale) / 2;
            oy = (getHeight() - h * scale) / 2;

            // 陸地 Land
            Polygon land = new Polygon();
            for (double[] c : coast) {
                Point p = toScreen(c[0], c[1]);
                land.addPoint(p.x, p.y);
            }
            g.setColor(new Color(235, 230, 210));
            g.fillPolygon(land);
            g.setColor(new Color(150, 140, 110));
            g.drawPolygon(land);

            // 地點 pin：去過 = 類別色，沒去過 = 灰色 / Pins: visited = category color, else gray
            for (Location l : locations) {
                Point p = toScreen(l.lat, l.lng);
                g.setColor(l.visited ? colorOf(l.category) : new Color(170, 170, 170));
                g.fillOval(p.x - 10, p.y - 10, 20, 20);
                g.setColor(Color.DARK_GRAY);
                g.drawOval(p.x - 10, p.y - 10, 20, 20);
                if (l == selected) { // 選到的地點加黃框 yellow ring on the selected one
                    g.setColor(new Color(255, 200, 0));
                    g.setStroke(new BasicStroke(3));
                    g.drawOval(p.x - 15, p.y - 15, 30, 30);
                    g.setStroke(new BasicStroke(1));
                }
                g.setColor(Color.BLACK);
                g.setFont(getFont().deriveFont(Font.BOLD, 13f));
                g.drawString(l.name, p.x + 14, p.y + 5);
            }

            // 「我」的位置 "Me"
            Point me = toScreen(myLat, myLng);
            g.setColor(new Color(220, 30, 30));
            g.fillOval(me.x - 6, me.y - 6, 12, 12);
            g.drawString("我 Me", me.x + 9, me.y - 6);

            // 圖例 Legend
            String[] cats = {"登山", "路跑", "水上", "自行車"};
            int y = 22;
            g.setFont(getFont().deriveFont(13f));
            for (String c : cats) {
                g.setColor(colorOf(c));
                g.fillOval(12, y - 11, 13, 13);
                g.setColor(Color.BLACK);
                g.drawString(c, 32, y);
                y += 20;
            }
            g.setColor(new Color(170, 170, 170));
            g.fillOval(12, y - 11, 13, 13);
            g.setColor(Color.BLACK);
            g.drawString("還沒去過", 32, y);
            g.drawString("點 pin 選地點；點空白處移動「我」", 12, getHeight() - 12);
        }
    }

    // =========================================================
    // 程式進入點 Program entry point
    // =========================================================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(CheckInApp::new);
    }
}
