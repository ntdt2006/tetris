package tetris.screen;

import tetris.app;
import tetris.view.theme;

public class leaderboard extends javax.swing.JPanel {
    private app frame;
    private final tetris.view.reveal hien = new tetris.view.reveal(this);
    private java.awt.Point[] goc_the;
    private final javax.swing.Timer nhay_moi = new javax.swing.Timer(520, null);
    private javax.swing.JLabel nhan_moi;
    private int lan_nhay;
    private final confirm_dialog hoi_xoa = new confirm_dialog();
    private Runnable khi_xoa;
    private String[][] ds_hien = new String[0][];

    public leaderboard() {
        initComponents();
        theme.gian_chu(lbl_1, 1f);
        theme.gian_chu(lbl_so_top_2, 1f);
        theme.gian_chu(lbl_ten_top_2, 1f);
        theme.gian_chu(lbl_so_top_1, 1f);
        theme.gian_chu(lbl_ten_top_1, 1f);
        theme.gian_chu(lbl_so_top_3, 1f);
        theme.gian_chu(lbl_ten_top_3, 1f);
        theme.gian_chu(lbl_moi, 1f);
        theme.gian_chu(lbl_cot_0, 2.4f);
        theme.gian_chu(lbl_cot_1, 2.4f);
        theme.gian_chu(lbl_cot_2, 2.4f);
        theme.gian_chu(lbl_cot_3, 2.4f);
        theme.gian_chu(lbl_cot_4, 2.4f);
        theme.gian_chu(lbl_cot_5, 2.4f);
        theme.gian_chu(lbl_so_4, 1f);
        theme.gian_chu(lbl_diem_4, 1f);
        theme.gian_chu(lbl_level_4, 1f);
        theme.gian_chu(lbl_hang_4, 1f);
        theme.gian_chu(lbl_ngay_4, 1f);
        theme.gian_chu(lbl_so_5, 1f);
        theme.gian_chu(lbl_diem_5, 1f);
        theme.gian_chu(lbl_level_5, 1f);
        theme.gian_chu(lbl_hang_5, 1f);
        theme.gian_chu(lbl_ngay_5, 1f);
        theme.gian_chu(lbl_so_6, 1f);
        theme.gian_chu(lbl_diem_6, 1f);
        theme.gian_chu(lbl_level_6, 1f);
        theme.gian_chu(lbl_hang_6, 1f);
        theme.gian_chu(lbl_ngay_6, 1f);
        theme.gian_chu(lbl_so_7, 1f);
        theme.gian_chu(lbl_diem_7, 1f);
        theme.gian_chu(lbl_level_7, 1f);
        theme.gian_chu(lbl_hang_7, 1f);
        theme.gian_chu(lbl_ngay_7, 1f);
        theme.gian_chu(lbl_so_8, 1f);
        theme.gian_chu(lbl_diem_8, 1f);
        theme.gian_chu(lbl_level_8, 1f);
        theme.gian_chu(lbl_hang_8, 1f);
        theme.gian_chu(lbl_ngay_8, 1f);
        theme.gian_chu(lbl_so_9, 1f);
        theme.gian_chu(lbl_diem_9, 1f);
        theme.gian_chu(lbl_level_9, 1f);
        theme.gian_chu(lbl_hang_9, 1f);
        theme.gian_chu(lbl_ngay_9, 1f);
        theme.gian_chu(lbl_so_10, 1f);
        theme.gian_chu(lbl_diem_10, 1f);
        theme.gian_chu(lbl_level_10, 1f);
        theme.gian_chu(lbl_hang_10, 1f);
        theme.gian_chu(lbl_ngay_10, 1f);
        theme.gian_chu(lbl_5, 1f);
        theme.gian_chu(lbl_6, 1f);
        theme.gian_chu(lbl_7, 1f);
        hoi_xoa.dat_noi_dung("XÓA BẢNG?", "Toàn bộ điểm trong bảng xếp hạng sẽ bị xóa", "và không lấy lại được.",
                "Hủy", "ESC", "Xóa bảng", "ENTER");
        add(hoi_xoa, 0);
        hoi_xoa.setBounds(0, 0, 800, 720);
        hoi_xoa.setVisible(false);
        goc_the = new java.awt.Point[]{the_1.getLocation(), the_2.getLocation(), the_3.getLocation()};
        nhay_moi.addActionListener(e -> {
            if (nhan_moi == null || lan_nhay++ >= 5 || !isShowing()) {
                nhay_moi.stop();
                return;
            }
            tetris.view.effects.nhay_mau(nhan_moi, java.awt.Color.WHITE, 480);
        });
        dat_danh_sach(new String[0][], 0);
        theme.phim(this, "ENTER", () -> {
            if (!hoi_xoa.isVisible()) {
                frame.mo_man(app.man_choi);
            } else if (hoi_xoa.dang_chon() == 1) {
                xoa_bang();
            } else {
                hoi_xoa.setVisible(false);
            }
        });
        theme.phim(this, "ESCAPE", () -> {
            if (hoi_xoa.isVisible()) {
                hoi_xoa.setVisible(false);
            } else {
                frame.mo_man(app.man_menu);
            }
        });
        theme.phim(this, "UP", () -> { if (hoi_xoa.isVisible()) hoi_xoa.len(); });
        theme.phim(this, "DOWN", () -> { if (hoi_xoa.isVisible()) hoi_xoa.xuong(); });
        theme.phim(this, "DELETE", this::bam_xoa);
        theme.phim(this, "BACK_SPACE", this::bam_xoa);
    }

    public void dat_frame(app frame) {
        this.frame = frame;
    }

    public void khi_xoa(Runnable viec) {
        khi_xoa = viec;
    }

    private void bam_xoa() {
        if (!hoi_xoa.isVisible() && ds_hien.length > 0) {
            hoi_xoa.mo();
        }
    }

    private void xoa_bang() {
        hoi_xoa.setVisible(false);
        if (khi_xoa != null) {
            khi_xoa.run();
        }
        hien.an(() -> {
            dat_danh_sach(new String[0][], 0);
            hien.chay();
        });
    }

    public void khi_hien() {
        hien.chay();
    }

    @Override
    public void paint(java.awt.Graphics g) {
        if (!hien.ve(g, super::paint)) {
            super.paint(g);
        }
    }

    public void danh_dau_moi(int hang_moi) {
        dat_danh_sach(ds_hien, hang_moi);
    }

    public void dat_danh_sach(String[][] ds, int hang_moi) {
        ds_hien = ds;
        lbl_trong.setText(ds.length == 0 ? "Chưa có điểm nào, chơi một ván để ghi tên" : "");
        javax.swing.JComponent[][] top = {
            {the_1, huy_1, lbl_so_top_1, lbl_ten_top_1, lbl_diem_top_1, lbl_phu_top_1},
            {the_2, huy_2, lbl_so_top_2, lbl_ten_top_2, lbl_diem_top_2, lbl_phu_top_2},
            {the_3, huy_3, lbl_so_top_3, lbl_ten_top_3, lbl_diem_top_3, lbl_phu_top_3}};
        lbl_moi.setVisible(false);
        nen_moi.setVisible(false);
        for (int k = 0; k < 3; k++) {
            boolean co = k < ds.length;
            for (javax.swing.JComponent l : top[k]) l.setVisible(co);
            if (co) {
                String[] d = ds[k];
                ((javax.swing.JLabel) top[k][3]).setText(d[0]);
                ((javax.swing.JLabel) top[k][4]).setText(d[1]);
                ((javax.swing.JLabel) top[k][5]).setText("Level " + d[2] + " · " + d[4]);
                if (hang_moi == k + 1) {
                    java.awt.Point p = goc_the[k];
                    nen_moi.setLocation(p.x + 169, p.y + 23);
                    lbl_moi.setLocation(p.x + 177, p.y + 20);
                    lbl_moi.setVisible(true);
                    nen_moi.setVisible(true);
                }
            }
        }
        javax.swing.JLabel[][] dong = {
            {lbl_so_4, lbl_ten_4, lbl_diem_4, lbl_level_4, lbl_hang_4, lbl_ngay_4, lbl_vach_4},
            {lbl_so_5, lbl_ten_5, lbl_diem_5, lbl_level_5, lbl_hang_5, lbl_ngay_5, lbl_vach_5},
            {lbl_so_6, lbl_ten_6, lbl_diem_6, lbl_level_6, lbl_hang_6, lbl_ngay_6, lbl_vach_6},
            {lbl_so_7, lbl_ten_7, lbl_diem_7, lbl_level_7, lbl_hang_7, lbl_ngay_7, lbl_vach_7},
            {lbl_so_8, lbl_ten_8, lbl_diem_8, lbl_level_8, lbl_hang_8, lbl_ngay_8, lbl_vach_8},
            {lbl_so_9, lbl_ten_9, lbl_diem_9, lbl_level_9, lbl_hang_9, lbl_ngay_9, lbl_vach_9},
            {lbl_so_10, lbl_ten_10, lbl_diem_10, lbl_level_10, lbl_hang_10, lbl_ngay_10, null}};
        for (int k = 0; k < 7; k++) {
            int i = k + 3;
            boolean co = i < ds.length;
            for (javax.swing.JLabel l : dong[k]) if (l != null) l.setVisible(co);
            if (dong[k][6] != null) dong[k][6].setVisible(i + 1 < ds.length);
            if (co) {
                String[] d = ds[i];
                dong[k][1].setText(hang_moi == i + 1 ? d[0] + "  · mới" : d[0]);
                dong[k][1].setForeground(hang_moi == i + 1 ? theme.nhan_bang : theme.chu_1);
                dong[k][2].setText(d[1]);
                dong[k][3].setText(d[2]);
                dong[k][4].setText(d[3]);
                dong[k][5].setText(d[4]);
            }
        }
        boolean co_bang = ds.length > 3;
        for (javax.swing.JLabel l : new javax.swing.JLabel[]{lbl_cot_0, lbl_cot_1, lbl_cot_2, lbl_cot_3, lbl_cot_4,
            lbl_cot_5, lbl_vach_tieu_de}) {
            l.setVisible(co_bang);
        }
        boolean dong_dong = isShowing() && !tetris.view.effects.giam_chuyen_dong() && ds.length > 0;
        nhan_moi = null;
        for (int k = 0; k < Math.min(3, ds.length); k++) {
            if (hang_moi == k + 1) nhan_moi = lbl_moi;
            if (!dong_dong) continue;
            java.util.List<java.awt.Component> nhom = new java.util.ArrayList<>(java.util.Arrays.asList(top[k]));
            if (hang_moi == k + 1) {
                nhom.add(lbl_moi);
                nhom.add(nen_moi);
            }
            int tre = new int[]{260, 130, 0}[k];
            javax.swing.Timer t = new javax.swing.Timer(tre, e -> {
                for (java.awt.Component c : nhom) tetris.view.effects.nay_ve(c, 0, 46, 460);
            });
            t.setRepeats(false);
            t.start();
            tetris.view.effects.dem_so((javax.swing.JLabel) top[k][4], Long.parseLong(ds[k][1].replaceAll("[^0-9]", "")), 900);
        }
        for (int k = 0; k < 7 && k + 3 < ds.length; k++) {
            if (hang_moi == k + 4) nhan_moi = dong[k][1];
            if (dong_dong) {
                tetris.view.effects.dem_so(dong[k][2], Long.parseLong(ds[k + 3][1].replaceAll("[^0-9]", "")), 700);
            }
        }
        if (nhan_moi != null && dong_dong) {
            lan_nhay = 0;
            nhay_moi.setInitialDelay(700);
            nhay_moi.restart();
        }
        repaint();
    }

    static {
        theme.nap_font();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lbl_1 = new javax.swing.JLabel();
        lbl_2 = new javax.swing.JLabel();
        lbl_trong = new javax.swing.JLabel();
        lbl_so_top_2 = new javax.swing.JLabel();
        lbl_ten_top_2 = new javax.swing.JLabel();
        lbl_diem_top_2 = new javax.swing.JLabel();
        lbl_phu_top_2 = new javax.swing.JLabel();
        lbl_so_top_1 = new javax.swing.JLabel();
        lbl_ten_top_1 = new javax.swing.JLabel();
        lbl_diem_top_1 = new javax.swing.JLabel();
        lbl_phu_top_1 = new javax.swing.JLabel();
        lbl_so_top_3 = new javax.swing.JLabel();
        lbl_ten_top_3 = new javax.swing.JLabel();
        lbl_diem_top_3 = new javax.swing.JLabel();
        lbl_phu_top_3 = new javax.swing.JLabel();
        lbl_moi = new javax.swing.JLabel();
        lbl_cot_0 = new javax.swing.JLabel();
        lbl_cot_1 = new javax.swing.JLabel();
        lbl_cot_2 = new javax.swing.JLabel();
        lbl_cot_3 = new javax.swing.JLabel();
        lbl_cot_4 = new javax.swing.JLabel();
        lbl_cot_5 = new javax.swing.JLabel();
        lbl_so_4 = new javax.swing.JLabel();
        lbl_ten_4 = new javax.swing.JLabel();
        lbl_diem_4 = new javax.swing.JLabel();
        lbl_level_4 = new javax.swing.JLabel();
        lbl_hang_4 = new javax.swing.JLabel();
        lbl_ngay_4 = new javax.swing.JLabel();
        lbl_so_5 = new javax.swing.JLabel();
        lbl_ten_5 = new javax.swing.JLabel();
        lbl_diem_5 = new javax.swing.JLabel();
        lbl_level_5 = new javax.swing.JLabel();
        lbl_hang_5 = new javax.swing.JLabel();
        lbl_ngay_5 = new javax.swing.JLabel();
        lbl_so_6 = new javax.swing.JLabel();
        lbl_ten_6 = new javax.swing.JLabel();
        lbl_diem_6 = new javax.swing.JLabel();
        lbl_level_6 = new javax.swing.JLabel();
        lbl_hang_6 = new javax.swing.JLabel();
        lbl_ngay_6 = new javax.swing.JLabel();
        lbl_so_7 = new javax.swing.JLabel();
        lbl_ten_7 = new javax.swing.JLabel();
        lbl_diem_7 = new javax.swing.JLabel();
        lbl_level_7 = new javax.swing.JLabel();
        lbl_hang_7 = new javax.swing.JLabel();
        lbl_ngay_7 = new javax.swing.JLabel();
        lbl_so_8 = new javax.swing.JLabel();
        lbl_ten_8 = new javax.swing.JLabel();
        lbl_diem_8 = new javax.swing.JLabel();
        lbl_level_8 = new javax.swing.JLabel();
        lbl_hang_8 = new javax.swing.JLabel();
        lbl_ngay_8 = new javax.swing.JLabel();
        lbl_so_9 = new javax.swing.JLabel();
        lbl_ten_9 = new javax.swing.JLabel();
        lbl_diem_9 = new javax.swing.JLabel();
        lbl_level_9 = new javax.swing.JLabel();
        lbl_hang_9 = new javax.swing.JLabel();
        lbl_ngay_9 = new javax.swing.JLabel();
        lbl_so_10 = new javax.swing.JLabel();
        lbl_ten_10 = new javax.swing.JLabel();
        lbl_diem_10 = new javax.swing.JLabel();
        lbl_level_10 = new javax.swing.JLabel();
        lbl_hang_10 = new javax.swing.JLabel();
        lbl_ngay_10 = new javax.swing.JLabel();
        lbl_3 = new javax.swing.JLabel();
        lbl_xoa_bang = new javax.swing.JLabel();
        lbl_4 = new javax.swing.JLabel();
        lbl_5 = new javax.swing.JLabel();
        key_1 = new tetris.view.key();
        lbl_6 = new javax.swing.JLabel();
        key_2 = new tetris.view.key();
        lbl_7 = new javax.swing.JLabel();
        key_3 = new tetris.view.key();
        lbl_vach_tieu_de = new javax.swing.JLabel();
        lbl_vach_4 = new javax.swing.JLabel();
        lbl_vach_5 = new javax.swing.JLabel();
        lbl_vach_6 = new javax.swing.JLabel();
        lbl_vach_7 = new javax.swing.JLabel();
        lbl_vach_8 = new javax.swing.JLabel();
        lbl_vach_9 = new javax.swing.JLabel();
        lbl_8 = new javax.swing.JLabel();
        nen_moi = new tetris.view.badge();
        huy_2 = new tetris.view.medal();
        huy_1 = new tetris.view.medal();
        huy_3 = new tetris.view.medal();
        the_2 = new tetris.view.card();
        the_1 = new tetris.view.card();
        the_3 = new tetris.view.card();

        setBackground(new java.awt.Color(6, 13, 31));
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_1.setFont(new java.awt.Font("Chakra Petch Bold", 0, 32)); // NOI18N
        lbl_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_1.setText("BẢNG XẾP HẠNG");
        add(lbl_1);
        lbl_1.setBounds(40, 34, 400, 47);

        lbl_2.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_2.setText("Top 10");
        add(lbl_2);
        lbl_2.setBounds(40, 75, 200, 29);

        lbl_trong.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_trong.setForeground(new java.awt.Color(110, 128, 168));
        lbl_trong.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_trong.setText("");
        add(lbl_trong);
        lbl_trong.setBounds(40, 294, 720, 33);

        lbl_so_top_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_so_top_2.setForeground(new java.awt.Color(6, 13, 31));
        lbl_so_top_2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_so_top_2.setText("2");
        add(lbl_so_top_2);
        lbl_so_top_2.setBounds(61, 170, 29, 26);

        lbl_ten_top_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_ten_top_2.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten_top_2.setText("Minh");
        add(lbl_ten_top_2);
        lbl_ten_top_2.setBounds(99, 164, 150, 38);

        lbl_diem_top_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_diem_top_2.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem_top_2.setText("184.200");
        add(lbl_diem_top_2);
        lbl_diem_top_2.setBounds(61, 226, 190, 36);

        lbl_phu_top_2.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_phu_top_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phu_top_2.setText("Level 9 · 18/12");
        add(lbl_phu_top_2);
        lbl_phu_top_2.setBounds(61, 256, 190, 29);

        lbl_so_top_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_so_top_1.setForeground(new java.awt.Color(6, 13, 31));
        lbl_so_top_1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_so_top_1.setText("1");
        add(lbl_so_top_1);
        lbl_so_top_1.setBounds(306, 142, 29, 26);

        lbl_ten_top_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_ten_top_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten_top_1.setText("thuy");
        add(lbl_ten_top_1);
        lbl_ten_top_1.setBounds(344, 136, 150, 38);

        lbl_diem_top_1.setFont(new java.awt.Font("Chakra Petch Bold", 0, 36)); // NOI18N
        lbl_diem_top_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem_top_1.setText("186.500");
        add(lbl_diem_top_1);
        lbl_diem_top_1.setBounds(306, 214, 190, 48);

        lbl_phu_top_1.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_phu_top_1.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phu_top_1.setText("Level 9 · hôm nay");
        add(lbl_phu_top_1);
        lbl_phu_top_1.setBounds(306, 256, 190, 29);

        lbl_so_top_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_so_top_3.setForeground(new java.awt.Color(6, 13, 31));
        lbl_so_top_3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_so_top_3.setText("3");
        add(lbl_so_top_3);
        lbl_so_top_3.setBounds(552, 182, 29, 26);

        lbl_ten_top_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_ten_top_3.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten_top_3.setText("ntdt");
        add(lbl_ten_top_3);
        lbl_ten_top_3.setBounds(590, 176, 150, 38);

        lbl_diem_top_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_diem_top_3.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem_top_3.setText("158.500");
        add(lbl_diem_top_3);
        lbl_diem_top_3.setBounds(552, 226, 190, 36);

        lbl_phu_top_3.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_phu_top_3.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phu_top_3.setText("Level 8 · 17/12");
        add(lbl_phu_top_3);
        lbl_phu_top_3.setBounds(552, 256, 190, 29);

        lbl_moi.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_moi.setForeground(new java.awt.Color(6, 13, 31));
        lbl_moi.setText("MỚI");
        add(lbl_moi);
        lbl_moi.setBounds(462, 142, 30, 26);

        lbl_cot_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_cot_0.setForeground(new java.awt.Color(110, 128, 168));
        lbl_cot_0.setText("HẠNG");
        add(lbl_cot_0);
        lbl_cot_0.setBounds(48, 324, 50, 26);

        lbl_cot_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_cot_1.setForeground(new java.awt.Color(110, 128, 168));
        lbl_cot_1.setText("NGƯỜI CHƠI");
        add(lbl_cot_1);
        lbl_cot_1.setBounds(104, 324, 150, 26);

        lbl_cot_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_cot_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_cot_2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_cot_2.setText("ĐIỂM");
        add(lbl_cot_2);
        lbl_cot_2.setBounds(430, 324, 100, 26);

        lbl_cot_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_cot_3.setForeground(new java.awt.Color(110, 128, 168));
        lbl_cot_3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_cot_3.setText("LEVEL");
        add(lbl_cot_3);
        lbl_cot_3.setBounds(537, 324, 72, 26);

        lbl_cot_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_cot_4.setForeground(new java.awt.Color(110, 128, 168));
        lbl_cot_4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_cot_4.setText("HÀNG");
        add(lbl_cot_4);
        lbl_cot_4.setBounds(609, 324, 72, 26);

        lbl_cot_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_cot_5.setForeground(new java.awt.Color(110, 128, 168));
        lbl_cot_5.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_cot_5.setText("NGÀY");
        add(lbl_cot_5);
        lbl_cot_5.setBounds(655, 324, 100, 26);

        lbl_so_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_so_4.setForeground(new java.awt.Color(110, 128, 168));
        lbl_so_4.setText("4");
        add(lbl_so_4);
        lbl_so_4.setBounds(48, 357, 40, 26);

        lbl_ten_4.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_ten_4.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten_4.setText("An");
        add(lbl_ten_4);
        lbl_ten_4.setBounds(104, 353, 300, 33);

        lbl_diem_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_diem_4.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem_4.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_diem_4.setText("133.000");
        add(lbl_diem_4);
        lbl_diem_4.setBounds(429, 357, 100, 26);

        lbl_level_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_level_4.setForeground(new java.awt.Color(163, 179, 214));
        lbl_level_4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_level_4.setText("8");
        add(lbl_level_4);
        lbl_level_4.setBounds(537, 357, 72, 26);

        lbl_hang_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_hang_4.setForeground(new java.awt.Color(163, 179, 214));
        lbl_hang_4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_hang_4.setText("74");
        add(lbl_hang_4);
        lbl_hang_4.setBounds(609, 357, 72, 26);

        lbl_ngay_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_ngay_4.setForeground(new java.awt.Color(110, 128, 168));
        lbl_ngay_4.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_ngay_4.setText("17/12");
        add(lbl_ngay_4);
        lbl_ngay_4.setBounds(653, 357, 100, 26);

        lbl_so_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_so_5.setForeground(new java.awt.Color(110, 128, 168));
        lbl_so_5.setText("5");
        add(lbl_so_5);
        lbl_so_5.setBounds(48, 393, 40, 26);

        lbl_ten_5.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_ten_5.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten_5.setText("Bình");
        add(lbl_ten_5);
        lbl_ten_5.setBounds(104, 389, 300, 33);

        lbl_diem_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_diem_5.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem_5.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_diem_5.setText("91.500");
        add(lbl_diem_5);
        lbl_diem_5.setBounds(429, 393, 100, 26);

        lbl_level_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_level_5.setForeground(new java.awt.Color(163, 179, 214));
        lbl_level_5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_level_5.setText("6");
        add(lbl_level_5);
        lbl_level_5.setBounds(537, 393, 72, 26);

        lbl_hang_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_hang_5.setForeground(new java.awt.Color(163, 179, 214));
        lbl_hang_5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_hang_5.setText("52");
        add(lbl_hang_5);
        lbl_hang_5.setBounds(609, 393, 72, 26);

        lbl_ngay_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_ngay_5.setForeground(new java.awt.Color(110, 128, 168));
        lbl_ngay_5.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_ngay_5.setText("16/12");
        add(lbl_ngay_5);
        lbl_ngay_5.setBounds(653, 393, 100, 26);

        lbl_so_6.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_so_6.setForeground(new java.awt.Color(110, 128, 168));
        lbl_so_6.setText("6");
        add(lbl_so_6);
        lbl_so_6.setBounds(48, 429, 40, 26);

        lbl_ten_6.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_ten_6.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten_6.setText("Chi");
        add(lbl_ten_6);
        lbl_ten_6.setBounds(104, 425, 300, 33);

        lbl_diem_6.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_diem_6.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem_6.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_diem_6.setText("76.000");
        add(lbl_diem_6);
        lbl_diem_6.setBounds(429, 429, 100, 26);

        lbl_level_6.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_level_6.setForeground(new java.awt.Color(163, 179, 214));
        lbl_level_6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_level_6.setText("6");
        add(lbl_level_6);
        lbl_level_6.setBounds(537, 429, 72, 26);

        lbl_hang_6.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_hang_6.setForeground(new java.awt.Color(163, 179, 214));
        lbl_hang_6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_hang_6.setText("48");
        add(lbl_hang_6);
        lbl_hang_6.setBounds(609, 429, 72, 26);

        lbl_ngay_6.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_ngay_6.setForeground(new java.awt.Color(110, 128, 168));
        lbl_ngay_6.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_ngay_6.setText("16/12");
        add(lbl_ngay_6);
        lbl_ngay_6.setBounds(653, 429, 100, 26);

        lbl_so_7.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_so_7.setForeground(new java.awt.Color(110, 128, 168));
        lbl_so_7.setText("7");
        add(lbl_so_7);
        lbl_so_7.setBounds(48, 465, 40, 26);

        lbl_ten_7.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_ten_7.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten_7.setText("Dũng");
        add(lbl_ten_7);
        lbl_ten_7.setBounds(104, 461, 300, 33);

        lbl_diem_7.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_diem_7.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem_7.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_diem_7.setText("62.000");
        add(lbl_diem_7);
        lbl_diem_7.setBounds(429, 465, 100, 26);

        lbl_level_7.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_level_7.setForeground(new java.awt.Color(163, 179, 214));
        lbl_level_7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_level_7.setText("5");
        add(lbl_level_7);
        lbl_level_7.setBounds(537, 465, 72, 26);

        lbl_hang_7.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_hang_7.setForeground(new java.awt.Color(163, 179, 214));
        lbl_hang_7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_hang_7.setText("41");
        add(lbl_hang_7);
        lbl_hang_7.setBounds(609, 465, 72, 26);

        lbl_ngay_7.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_ngay_7.setForeground(new java.awt.Color(110, 128, 168));
        lbl_ngay_7.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_ngay_7.setText("15/12");
        add(lbl_ngay_7);
        lbl_ngay_7.setBounds(653, 465, 100, 26);

        lbl_so_8.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_so_8.setForeground(new java.awt.Color(110, 128, 168));
        lbl_so_8.setText("8");
        add(lbl_so_8);
        lbl_so_8.setBounds(48, 501, 40, 26);

        lbl_ten_8.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_ten_8.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten_8.setText("Nhi");
        add(lbl_ten_8);
        lbl_ten_8.setBounds(104, 497, 300, 33);

        lbl_diem_8.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_diem_8.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem_8.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_diem_8.setText("54.500");
        add(lbl_diem_8);
        lbl_diem_8.setBounds(429, 501, 100, 26);

        lbl_level_8.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_level_8.setForeground(new java.awt.Color(163, 179, 214));
        lbl_level_8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_level_8.setText("5");
        add(lbl_level_8);
        lbl_level_8.setBounds(537, 501, 72, 26);

        lbl_hang_8.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_hang_8.setForeground(new java.awt.Color(163, 179, 214));
        lbl_hang_8.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_hang_8.setText("38");
        add(lbl_hang_8);
        lbl_hang_8.setBounds(609, 501, 72, 26);

        lbl_ngay_8.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_ngay_8.setForeground(new java.awt.Color(110, 128, 168));
        lbl_ngay_8.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_ngay_8.setText("15/12");
        add(lbl_ngay_8);
        lbl_ngay_8.setBounds(653, 501, 100, 26);

        lbl_so_9.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_so_9.setForeground(new java.awt.Color(110, 128, 168));
        lbl_so_9.setText("9");
        add(lbl_so_9);
        lbl_so_9.setBounds(48, 537, 40, 26);

        lbl_ten_9.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_ten_9.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten_9.setText("Nam");
        add(lbl_ten_9);
        lbl_ten_9.setBounds(104, 533, 300, 33);

        lbl_diem_9.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_diem_9.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem_9.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_diem_9.setText("49.000");
        add(lbl_diem_9);
        lbl_diem_9.setBounds(429, 537, 100, 26);

        lbl_level_9.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_level_9.setForeground(new java.awt.Color(163, 179, 214));
        lbl_level_9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_level_9.setText("4");
        add(lbl_level_9);
        lbl_level_9.setBounds(537, 537, 72, 26);

        lbl_hang_9.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_hang_9.setForeground(new java.awt.Color(163, 179, 214));
        lbl_hang_9.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_hang_9.setText("33");
        add(lbl_hang_9);
        lbl_hang_9.setBounds(609, 537, 72, 26);

        lbl_ngay_9.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_ngay_9.setForeground(new java.awt.Color(110, 128, 168));
        lbl_ngay_9.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_ngay_9.setText("14/12");
        add(lbl_ngay_9);
        lbl_ngay_9.setBounds(653, 537, 100, 26);

        lbl_so_10.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_so_10.setForeground(new java.awt.Color(110, 128, 168));
        lbl_so_10.setText("10");
        add(lbl_so_10);
        lbl_so_10.setBounds(48, 573, 40, 26);

        lbl_ten_10.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_ten_10.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten_10.setText("Hà");
        add(lbl_ten_10);
        lbl_ten_10.setBounds(104, 569, 300, 33);

        lbl_diem_10.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_diem_10.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem_10.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_diem_10.setText("2.950");
        add(lbl_diem_10);
        lbl_diem_10.setBounds(429, 573, 100, 26);

        lbl_level_10.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_level_10.setForeground(new java.awt.Color(163, 179, 214));
        lbl_level_10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_level_10.setText("1");
        add(lbl_level_10);
        lbl_level_10.setBounds(537, 573, 72, 26);

        lbl_hang_10.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_hang_10.setForeground(new java.awt.Color(163, 179, 214));
        lbl_hang_10.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_hang_10.setText("7");
        add(lbl_hang_10);
        lbl_hang_10.setBounds(609, 573, 72, 26);

        lbl_ngay_10.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_ngay_10.setForeground(new java.awt.Color(110, 128, 168));
        lbl_ngay_10.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_ngay_10.setText("13/12");
        add(lbl_ngay_10);
        lbl_ngay_10.setBounds(653, 573, 100, 26);

        lbl_3.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_3.setForeground(new java.awt.Color(110, 128, 168));
        lbl_3.setText("Chơi mới");
        add(lbl_3);
        lbl_3.setBounds(470, 669, 70, 29);

        lbl_xoa_bang.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_xoa_bang.setForeground(new java.awt.Color(110, 128, 168));
        lbl_xoa_bang.setText("Xóa bảng");
        add(lbl_xoa_bang);
        lbl_xoa_bang.setBounds(588, 669, 70, 29);

        lbl_4.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_4.setForeground(new java.awt.Color(110, 128, 168));
        lbl_4.setText("Quay lại");
        add(lbl_4);
        lbl_4.setBounds(711, 669, 70, 29);

        lbl_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_5.setForeground(new java.awt.Color(234, 240, 255));
        lbl_5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_5.setText("ENTER");
        add(lbl_5);
        lbl_5.setBounds(414, 669, 61, 26);

        add(key_1);
        key_1.setBounds(424, 670, 40, 26);

        lbl_6.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_6.setForeground(new java.awt.Color(234, 240, 255));
        lbl_6.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_6.setText("DEL");
        add(lbl_6);
        lbl_6.setBounds(532, 669, 61, 26);

        add(key_2);
        key_2.setBounds(542, 670, 40, 26);

        lbl_7.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_7.setForeground(new java.awt.Color(234, 240, 255));
        lbl_7.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_7.setText("ESC");
        add(lbl_7);
        lbl_7.setBounds(655, 669, 61, 26);

        add(key_3);
        key_3.setBounds(665, 670, 40, 26);

        lbl_vach_tieu_de.setBackground(new java.awt.Color(27, 48, 92));
        lbl_vach_tieu_de.setOpaque(true);
        add(lbl_vach_tieu_de);
        lbl_vach_tieu_de.setBounds(40, 351, 720, 1);

        lbl_vach_4.setBackground(new java.awt.Color(27, 48, 92));
        lbl_vach_4.setOpaque(true);
        add(lbl_vach_4);
        lbl_vach_4.setBounds(40, 387, 720, 1);

        lbl_vach_5.setBackground(new java.awt.Color(27, 48, 92));
        lbl_vach_5.setOpaque(true);
        add(lbl_vach_5);
        lbl_vach_5.setBounds(40, 423, 720, 1);

        lbl_vach_6.setBackground(new java.awt.Color(27, 48, 92));
        lbl_vach_6.setOpaque(true);
        add(lbl_vach_6);
        lbl_vach_6.setBounds(40, 459, 720, 1);

        lbl_vach_7.setBackground(new java.awt.Color(27, 48, 92));
        lbl_vach_7.setOpaque(true);
        add(lbl_vach_7);
        lbl_vach_7.setBounds(40, 495, 720, 1);

        lbl_vach_8.setBackground(new java.awt.Color(27, 48, 92));
        lbl_vach_8.setOpaque(true);
        add(lbl_vach_8);
        lbl_vach_8.setBounds(40, 531, 720, 1);

        lbl_vach_9.setBackground(new java.awt.Color(27, 48, 92));
        lbl_vach_9.setOpaque(true);
        add(lbl_vach_9);
        lbl_vach_9.setBounds(40, 567, 720, 1);

        lbl_8.setBackground(new java.awt.Color(27, 48, 92));
        lbl_8.setOpaque(true);
        add(lbl_8);
        lbl_8.setBounds(40, 653, 720, 1);

        nen_moi.setName("thanh_cong"); // NOI18N
        add(nen_moi);
        nen_moi.setBounds(454, 145, 40, 20);

        huy_2.setName("bac"); // NOI18N
        add(huy_2);
        huy_2.setBounds(61, 169, 28, 28);

        huy_1.setName("vang"); // NOI18N
        add(huy_1);
        huy_1.setBounds(306, 141, 28, 28);

        huy_3.setName("dong"); // NOI18N
        add(huy_3);
        huy_3.setBounds(552, 181, 28, 28);

        add(the_2);
        the_2.setBounds(40, 150, 229, 148);

        the_1.setName("vang"); // NOI18N
        add(the_1);
        the_1.setBounds(285, 122, 229, 176);

        add(the_3);
        the_3.setBounds(531, 162, 229, 136);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_1;
    private javax.swing.JLabel lbl_2;
    private javax.swing.JLabel lbl_trong;
    private javax.swing.JLabel lbl_so_top_2;
    private javax.swing.JLabel lbl_ten_top_2;
    private javax.swing.JLabel lbl_diem_top_2;
    private javax.swing.JLabel lbl_phu_top_2;
    private javax.swing.JLabel lbl_so_top_1;
    private javax.swing.JLabel lbl_ten_top_1;
    private javax.swing.JLabel lbl_diem_top_1;
    private javax.swing.JLabel lbl_phu_top_1;
    private javax.swing.JLabel lbl_so_top_3;
    private javax.swing.JLabel lbl_ten_top_3;
    private javax.swing.JLabel lbl_diem_top_3;
    private javax.swing.JLabel lbl_phu_top_3;
    private javax.swing.JLabel lbl_moi;
    private javax.swing.JLabel lbl_cot_0;
    private javax.swing.JLabel lbl_cot_1;
    private javax.swing.JLabel lbl_cot_2;
    private javax.swing.JLabel lbl_cot_3;
    private javax.swing.JLabel lbl_cot_4;
    private javax.swing.JLabel lbl_cot_5;
    private javax.swing.JLabel lbl_so_4;
    private javax.swing.JLabel lbl_ten_4;
    private javax.swing.JLabel lbl_diem_4;
    private javax.swing.JLabel lbl_level_4;
    private javax.swing.JLabel lbl_hang_4;
    private javax.swing.JLabel lbl_ngay_4;
    private javax.swing.JLabel lbl_so_5;
    private javax.swing.JLabel lbl_ten_5;
    private javax.swing.JLabel lbl_diem_5;
    private javax.swing.JLabel lbl_level_5;
    private javax.swing.JLabel lbl_hang_5;
    private javax.swing.JLabel lbl_ngay_5;
    private javax.swing.JLabel lbl_so_6;
    private javax.swing.JLabel lbl_ten_6;
    private javax.swing.JLabel lbl_diem_6;
    private javax.swing.JLabel lbl_level_6;
    private javax.swing.JLabel lbl_hang_6;
    private javax.swing.JLabel lbl_ngay_6;
    private javax.swing.JLabel lbl_so_7;
    private javax.swing.JLabel lbl_ten_7;
    private javax.swing.JLabel lbl_diem_7;
    private javax.swing.JLabel lbl_level_7;
    private javax.swing.JLabel lbl_hang_7;
    private javax.swing.JLabel lbl_ngay_7;
    private javax.swing.JLabel lbl_so_8;
    private javax.swing.JLabel lbl_ten_8;
    private javax.swing.JLabel lbl_diem_8;
    private javax.swing.JLabel lbl_level_8;
    private javax.swing.JLabel lbl_hang_8;
    private javax.swing.JLabel lbl_ngay_8;
    private javax.swing.JLabel lbl_so_9;
    private javax.swing.JLabel lbl_ten_9;
    private javax.swing.JLabel lbl_diem_9;
    private javax.swing.JLabel lbl_level_9;
    private javax.swing.JLabel lbl_hang_9;
    private javax.swing.JLabel lbl_ngay_9;
    private javax.swing.JLabel lbl_so_10;
    private javax.swing.JLabel lbl_ten_10;
    private javax.swing.JLabel lbl_diem_10;
    private javax.swing.JLabel lbl_level_10;
    private javax.swing.JLabel lbl_hang_10;
    private javax.swing.JLabel lbl_ngay_10;
    private javax.swing.JLabel lbl_3;
    private javax.swing.JLabel lbl_xoa_bang;
    private javax.swing.JLabel lbl_4;
    private javax.swing.JLabel lbl_5;
    private tetris.view.key key_1;
    private javax.swing.JLabel lbl_6;
    private tetris.view.key key_2;
    private javax.swing.JLabel lbl_7;
    private tetris.view.key key_3;
    private javax.swing.JLabel lbl_vach_tieu_de;
    private javax.swing.JLabel lbl_vach_4;
    private javax.swing.JLabel lbl_vach_5;
    private javax.swing.JLabel lbl_vach_6;
    private javax.swing.JLabel lbl_vach_7;
    private javax.swing.JLabel lbl_vach_8;
    private javax.swing.JLabel lbl_vach_9;
    private javax.swing.JLabel lbl_8;
    private tetris.view.badge nen_moi;
    private tetris.view.medal huy_2;
    private tetris.view.medal huy_1;
    private tetris.view.medal huy_3;
    private tetris.view.card the_2;
    private tetris.view.card the_1;
    private tetris.view.card the_3;
    // End of variables declaration//GEN-END:variables
}
