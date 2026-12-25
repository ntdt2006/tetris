package tetris.screen;

import tetris.app;
import tetris.view.theme;

public class settings extends javax.swing.JPanel {
    public static final String[] ten_do_kho = {"DỄ", "THƯỜNG", "KHÓ"};
    private static final int[] y_dong = {144, 192, 278, 326, 374, 460, 508, 556};

    public int nhac_nen = 70, hieu_ung = 80, do_kho = 1, das = 170;
    public boolean bong_khoi = true, luoi = true, giam_chuyen_dong = false, mu_mau = false;

    private app frame;
    private final tetris.view.reveal hien = new tetris.view.reveal(this);
    private boolean dang_luu;
    private int chon = 0;
    private int[] so_cu;
    private boolean[] bat_cu;
    private Runnable khi_luu;
    private javax.swing.JLabel[] dong;

    public settings() {
        initComponents();
        theme.gian_chu(lbl_1, 1f);
        theme.gian_chu(lbl_3, 2.4f);
        theme.gian_chu(lbl_4, 2.4f);
        theme.gian_chu(lbl_5, 2.4f);
        theme.gian_chu(lbl_nhac_nen, 1f);
        theme.gian_chu(lbl_hieu_ung, 1f);
        theme.gian_chu(lbl_do_kho, 1f);
        theme.gian_chu(lbl_das, 1f);
        theme.gian_chu(lbl_11, 1f);
        theme.gian_chu(lbl_12, 1f);
        theme.gian_chu(lbl_13, 1f);
        dong = new javax.swing.JLabel[]{lbl_dong_0, lbl_dong_1, lbl_dong_2, lbl_dong_3, lbl_dong_4, lbl_dong_5, lbl_dong_6, lbl_dong_7};
        theme.phim(this, "UP", () -> chon((chon + 7) % 8));
        theme.phim(this, "DOWN", () -> chon((chon + 1) % 8));
        theme.phim(this, "LEFT", () -> doi(-1));
        theme.phim(this, "RIGHT", () -> doi(1));
        theme.phim(this, "ENTER", () -> {
            if (dang_luu) return;
            if (khi_luu != null) khi_luu.run();
            if (tetris.view.effects.giam_chuyen_dong()) {
                frame.quay_lai();
                return;
            }
            dang_luu = true;
            khung_chon.loe();
            javax.swing.Timer t = new javax.swing.Timer(160, e -> {
                dang_luu = false;
                frame.quay_lai();
            });
            t.setRepeats(false);
            t.start();
        });
        theme.phim(this, "R", this::mac_dinh);
        theme.phim(this, "ESCAPE", () -> {
            if (dang_luu) return;
            int[] truoc = {nhac_nen, hieu_ung, do_kho, das};
            nhac_nen = so_cu[0]; hieu_ung = so_cu[1]; do_kho = so_cu[2]; das = so_cu[3];
            bong_khoi = bat_cu[0]; luoi = bat_cu[1]; giam_chuyen_dong = bat_cu[2]; mu_mau = bat_cu[3];
            cap_nhat();
            if (tetris.view.effects.giam_chuyen_dong()) {
                frame.quay_lai();
                return;
            }
            int[] dong_so = {0, 1, 2, 4};
            boolean co_doi = false;
            for (int k = 0; k < 4; k++) {
                if (truoc[k] != so_cu[k]) {
                    co_doi = true;
                    tetris.view.effects.nhay_mau(nhan_gia_tri(dong_so[k]), theme.canh_bao, 420);
                }
            }
            dang_luu = true;
            javax.swing.Timer t = new javax.swing.Timer(co_doi ? 260 : 120, e -> {
                dang_luu = false;
                frame.quay_lai();
            });
            t.setRepeats(false);
            t.start();
        });
    }

    public void dat_frame(app frame) {
        this.frame = frame;
    }

    public void khi_luu(Runnable viec) {
        khi_luu = viec;
    }

    @Override
    public void paint(java.awt.Graphics g) {
        if (!hien.ve(g, super::paint)) {
            super.paint(g);
        }
    }

    public void khi_hien() {
        hien.chay();
        dang_luu = false;
        so_cu = new int[]{nhac_nen, hieu_ung, do_kho, das};
        bat_cu = new boolean[]{bong_khoi, luoi, giam_chuyen_dong, mu_mau};
        chon(0);
        cap_nhat();
    }

    public void chon(int i) {
        chon = i;
        tetris.view.effects.chon_dong(khung_chon, 40, y_dong[i], dong, null, i, dong.length);
    }

    public void mac_dinh() {
        nhac_nen = 70;
        hieu_ung = 80;
        do_kho = 1;
        das = 170;
        bong_khoi = true;
        luoi = true;
        giam_chuyen_dong = false;
        mu_mau = false;
        cap_nhat();
        khung_chon.loe();
        for (int i : new int[]{0, 1, 2, 4}) {
            tetris.view.effects.nhay_mau(nhan_gia_tri(i), theme.nhan_sang, 500);
        }
    }

    private javax.swing.JLabel nhan_gia_tri(int dong_so) {
        switch (dong_so) {
            case 0: return lbl_nhac_nen;
            case 1: return lbl_hieu_ung;
            case 2: return lbl_do_kho;
            case 4: return lbl_das;
            default: return null;
        }
    }

    private void doi(int huong) {
        int[] truoc = {nhac_nen, hieu_ung, do_kho, das};
        switch (chon) {
            case 0: nhac_nen = Math.max(0, Math.min(100, nhac_nen + huong * 10)); break;
            case 1: hieu_ung = Math.max(0, Math.min(100, hieu_ung + huong * 10)); break;
            case 2: do_kho = Math.max(0, Math.min(2, do_kho + huong)); break;
            case 3: bong_khoi = !bong_khoi; break;
            case 4: das = Math.max(100, Math.min(300, das + huong * 10)); break;
            case 5: luoi = !luoi; break;
            case 6: giam_chuyen_dong = !giam_chuyen_dong; break;
            default: mu_mau = !mu_mau;
        }
        cap_nhat();
        if (chon == 2) (huong < 0 ? arrow_1 : arrow_2).nhan();
        if (chon == 4) (huong < 0 ? arrow_3 : arrow_4).nhan();
        boolean dung_bien = (chon == 0 && truoc[0] == nhac_nen) || (chon == 1 && truoc[1] == hieu_ung)
                || (chon == 2 && truoc[2] == do_kho) || (chon == 4 && truoc[3] == das);
        if (dung_bien) {
            tetris.view.effects.rung(nhan_gia_tri(chon), 3, 220);
            return;
        }
        tetris.view.effects.nhay_mau(nhan_gia_tri(chon), theme.nhan_sang, 360);
        tetris.view.effects.nay_ve(nhan_gia_tri(chon), huong * 6, 0, 160);
    }

    public void cap_nhat() {
        thanh_nhac_nen.dat_muc(nhac_nen);
        lbl_nhac_nen.setText(nhac_nen + " %");
        thanh_hieu_ung.dat_muc(hieu_ung);
        lbl_hieu_ung.setText(hieu_ung + " %");
        lbl_do_kho.setText(ten_do_kho[do_kho]);
        lbl_das.setText(das + " MS");
        bat_bong_khoi.dat_bat(bong_khoi);
        bat_luoi.dat_bat(luoi);
        bat_giam_chuyen_dong.dat_bat(giam_chuyen_dong);
        bat_mu_mau.dat_bat(mu_mau);
    }

    static {
        theme.nap_font();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lbl_1 = new javax.swing.JLabel();
        lbl_2 = new javax.swing.JLabel();
        lbl_3 = new javax.swing.JLabel();
        lbl_4 = new javax.swing.JLabel();
        lbl_5 = new javax.swing.JLabel();
        lbl_dong_0 = new javax.swing.JLabel();
        lbl_dong_1 = new javax.swing.JLabel();
        lbl_dong_2 = new javax.swing.JLabel();
        lbl_dong_3 = new javax.swing.JLabel();
        lbl_dong_4 = new javax.swing.JLabel();
        lbl_dong_5 = new javax.swing.JLabel();
        lbl_dong_6 = new javax.swing.JLabel();
        lbl_dong_7 = new javax.swing.JLabel();
        lbl_nhac_nen = new javax.swing.JLabel();
        lbl_hieu_ung = new javax.swing.JLabel();
        lbl_do_kho = new javax.swing.JLabel();
        lbl_das = new javax.swing.JLabel();
        lbl_6 = new javax.swing.JLabel();
        lbl_7 = new javax.swing.JLabel();
        lbl_8 = new javax.swing.JLabel();
        lbl_9 = new javax.swing.JLabel();
        lbl_10 = new javax.swing.JLabel();
        key_1 = new tetris.view.key();
        key_2 = new tetris.view.key();
        key_3 = new tetris.view.key();
        key_4 = new tetris.view.key();
        lbl_11 = new javax.swing.JLabel();
        key_5 = new tetris.view.key();
        lbl_12 = new javax.swing.JLabel();
        key_6 = new tetris.view.key();
        lbl_13 = new javax.swing.JLabel();
        key_7 = new tetris.view.key();
        thanh_nhac_nen = new tetris.view.volume();
        thanh_hieu_ung = new tetris.view.volume();
        arrow_1 = new tetris.view.arrow();
        arrow_2 = new tetris.view.arrow();
        arrow_3 = new tetris.view.arrow();
        arrow_4 = new tetris.view.arrow();
        bat_bong_khoi = new tetris.view.toggle();
        bat_luoi = new tetris.view.toggle();
        bat_giam_chuyen_dong = new tetris.view.toggle();
        bat_mu_mau = new tetris.view.toggle();
        khung_chon = new tetris.view.highlight();
        lbl_14 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(6, 13, 31));
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_1.setFont(new java.awt.Font("Chakra Petch Bold", 0, 32)); // NOI18N
        lbl_1.setForeground(new java.awt.Color(234, 240, 255));
        lbl_1.setText("CÀI ĐẶT");
        add(lbl_1);
        lbl_1.setBounds(40, 34, 300, 47);

        lbl_2.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_2.setText("Thay đổi được áp dụng ngay");
        add(lbl_2);
        lbl_2.setBounds(40, 75, 250, 29);

        lbl_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_3.setForeground(new java.awt.Color(143, 211, 255));
        lbl_3.setText("ÂM THANH");
        add(lbl_3);
        lbl_3.setBounds(40, 116, 150, 26);

        lbl_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_4.setForeground(new java.awt.Color(143, 211, 255));
        lbl_4.setText("TRÒ CHƠI");
        add(lbl_4);
        lbl_4.setBounds(40, 250, 150, 26);

        lbl_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_5.setForeground(new java.awt.Color(143, 211, 255));
        lbl_5.setText("HIỂN THỊ VÀ TRỢ NĂNG");
        add(lbl_5);
        lbl_5.setBounds(40, 432, 250, 26);

        lbl_dong_0.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_dong_0.setText("Nhạc nền");
        add(lbl_dong_0);
        lbl_dong_0.setBounds(83, 151, 400, 33);

        lbl_dong_1.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_1.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_1.setText("Hiệu ứng âm thanh");
        add(lbl_dong_1);
        lbl_dong_1.setBounds(83, 199, 400, 33);

        lbl_dong_2.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_2.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_2.setText("Độ khó khi bắt đầu");
        add(lbl_dong_2);
        lbl_dong_2.setBounds(83, 285, 400, 33);

        lbl_dong_3.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_3.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_3.setText("Bóng khối");
        add(lbl_dong_3);
        lbl_dong_3.setBounds(83, 333, 400, 33);

        lbl_dong_4.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_4.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_4.setText("Độ trễ giữ phím (DAS)");
        add(lbl_dong_4);
        lbl_dong_4.setBounds(83, 381, 400, 33);

        lbl_dong_5.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_5.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_5.setText("Lưới trong giếng");
        add(lbl_dong_5);
        lbl_dong_5.setBounds(83, 467, 400, 33);

        lbl_dong_6.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_6.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_6.setText("Giảm chuyển động");
        add(lbl_dong_6);
        lbl_dong_6.setBounds(83, 515, 400, 33);

        lbl_dong_7.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_7.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_7.setText("Ký hiệu trên khối (mù màu)");
        add(lbl_dong_7);
        lbl_dong_7.setBounds(83, 563, 400, 33);

        lbl_nhac_nen.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_nhac_nen.setForeground(new java.awt.Color(234, 240, 255));
        lbl_nhac_nen.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_nhac_nen.setText("70 %");
        add(lbl_nhac_nen);
        lbl_nhac_nen.setBounds(692, 154, 50, 26);

        lbl_hieu_ung.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_hieu_ung.setForeground(new java.awt.Color(234, 240, 255));
        lbl_hieu_ung.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_hieu_ung.setText("80 %");
        add(lbl_hieu_ung);
        lbl_hieu_ung.setBounds(692, 202, 50, 26);

        lbl_do_kho.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_do_kho.setForeground(new java.awt.Color(234, 240, 255));
        lbl_do_kho.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_do_kho.setText("THƯỜNG");
        add(lbl_do_kho);
        lbl_do_kho.setBounds(636, 288, 86, 26);

        lbl_das.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_das.setForeground(new java.awt.Color(234, 240, 255));
        lbl_das.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_das.setText("170 MS");
        add(lbl_das);
        lbl_das.setBounds(636, 384, 86, 26);

        lbl_6.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_6.setForeground(new java.awt.Color(110, 128, 168));
        lbl_6.setText("Chọn");
        add(lbl_6);
        lbl_6.setBounds(298, 667, 50, 29);

        lbl_7.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_7.setForeground(new java.awt.Color(110, 128, 168));
        lbl_7.setText("Đổi");
        add(lbl_7);
        lbl_7.setBounds(442, 667, 40, 29);

        lbl_8.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_8.setForeground(new java.awt.Color(110, 128, 168));
        lbl_8.setText("Lưu");
        add(lbl_8);
        lbl_8.setBounds(529, 667, 40, 29);

        lbl_9.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_9.setForeground(new java.awt.Color(110, 128, 168));
        lbl_9.setText("Mặc định");
        add(lbl_9);
        lbl_9.setBounds(617, 667, 70, 29);

        lbl_10.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_10.setForeground(new java.awt.Color(110, 128, 168));
        lbl_10.setText("Hủy");
        add(lbl_10);
        lbl_10.setBounds(737, 667, 40, 29);

        key_1.setName("len"); // NOI18N
        add(key_1);
        key_1.setBounds(206, 668, 40, 26);

        key_2.setName("xuong"); // NOI18N
        add(key_2);
        key_2.setBounds(252, 668, 40, 26);

        key_3.setName("trai"); // NOI18N
        add(key_3);
        key_3.setBounds(350, 668, 40, 26);

        key_4.setName("phai"); // NOI18N
        add(key_4);
        key_4.setBounds(396, 668, 40, 26);

        lbl_11.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_11.setForeground(new java.awt.Color(234, 240, 255));
        lbl_11.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_11.setText("ENTER");
        add(lbl_11);
        lbl_11.setBounds(473, 667, 61, 26);

        add(key_5);
        key_5.setBounds(483, 668, 40, 26);

        lbl_12.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_12.setForeground(new java.awt.Color(234, 240, 255));
        lbl_12.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_12.setText("R");
        add(lbl_12);
        lbl_12.setBounds(561, 667, 61, 26);

        add(key_6);
        key_6.setBounds(571, 668, 40, 26);

        lbl_13.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_13.setForeground(new java.awt.Color(234, 240, 255));
        lbl_13.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_13.setText("ESC");
        add(lbl_13);
        lbl_13.setBounds(681, 667, 61, 26);

        add(key_7);
        key_7.setBounds(691, 668, 40, 26);

        thanh_nhac_nen.setName("70"); // NOI18N
        add(thanh_nhac_nen);
        thanh_nhac_nen.setBounds(522, 162, 167, 10);

        thanh_hieu_ung.setName("80"); // NOI18N
        add(thanh_hieu_ung);
        thanh_hieu_ung.setBounds(522, 210, 167, 10);

        arrow_1.setName("trai"); // NOI18N
        add(arrow_1);
        arrow_1.setBounds(615, 298, 5, 6);

        arrow_2.setName("phai"); // NOI18N
        add(arrow_2);
        arrow_2.setBounds(737, 298, 5, 6);

        arrow_3.setName("trai"); // NOI18N
        add(arrow_3);
        arrow_3.setBounds(615, 394, 5, 6);

        arrow_4.setName("phai"); // NOI18N
        add(arrow_4);
        arrow_4.setBounds(737, 394, 5, 6);

        bat_bong_khoi.setName("bat"); // NOI18N
        add(bat_bong_khoi);
        bat_bong_khoi.setBounds(696, 337, 46, 24);

        bat_luoi.setName("bat"); // NOI18N
        add(bat_luoi);
        bat_luoi.setBounds(696, 471, 46, 24);

        bat_giam_chuyen_dong.setName("tat"); // NOI18N
        add(bat_giam_chuyen_dong);
        bat_giam_chuyen_dong.setBounds(696, 519, 46, 24);

        bat_mu_mau.setName("tat"); // NOI18N
        add(bat_mu_mau);
        bat_mu_mau.setBounds(696, 567, 46, 24);

        khung_chon.setName("dong"); // NOI18N
        add(khung_chon);
        khung_chon.setBounds(40, 144, 720, 46);

        lbl_14.setBackground(new java.awt.Color(27, 48, 92));
        lbl_14.setOpaque(true);
        add(lbl_14);
        lbl_14.setBounds(40, 651, 720, 1);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_1;
    private javax.swing.JLabel lbl_2;
    private javax.swing.JLabel lbl_3;
    private javax.swing.JLabel lbl_4;
    private javax.swing.JLabel lbl_5;
    private javax.swing.JLabel lbl_dong_0;
    private javax.swing.JLabel lbl_dong_1;
    private javax.swing.JLabel lbl_dong_2;
    private javax.swing.JLabel lbl_dong_3;
    private javax.swing.JLabel lbl_dong_4;
    private javax.swing.JLabel lbl_dong_5;
    private javax.swing.JLabel lbl_dong_6;
    private javax.swing.JLabel lbl_dong_7;
    private javax.swing.JLabel lbl_nhac_nen;
    private javax.swing.JLabel lbl_hieu_ung;
    private javax.swing.JLabel lbl_do_kho;
    private javax.swing.JLabel lbl_das;
    private javax.swing.JLabel lbl_6;
    private javax.swing.JLabel lbl_7;
    private javax.swing.JLabel lbl_8;
    private javax.swing.JLabel lbl_9;
    private javax.swing.JLabel lbl_10;
    private tetris.view.key key_1;
    private tetris.view.key key_2;
    private tetris.view.key key_3;
    private tetris.view.key key_4;
    private javax.swing.JLabel lbl_11;
    private tetris.view.key key_5;
    private javax.swing.JLabel lbl_12;
    private tetris.view.key key_6;
    private javax.swing.JLabel lbl_13;
    private tetris.view.key key_7;
    private tetris.view.volume thanh_nhac_nen;
    private tetris.view.volume thanh_hieu_ung;
    private tetris.view.arrow arrow_1;
    private tetris.view.arrow arrow_2;
    private tetris.view.arrow arrow_3;
    private tetris.view.arrow arrow_4;
    private tetris.view.toggle bat_bong_khoi;
    private tetris.view.toggle bat_luoi;
    private tetris.view.toggle bat_giam_chuyen_dong;
    private tetris.view.toggle bat_mu_mau;
    private tetris.view.highlight khung_chon;
    private javax.swing.JLabel lbl_14;
    // End of variables declaration//GEN-END:variables
}
