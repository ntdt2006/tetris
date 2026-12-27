package tetris.ui.screen;

import tetris.ui.theme.theme;

/**
 * M07 - Màn Cài đặt 11 dòng. hien_gia_tri(setting): hiện giá trị lên màn.
 * Các hàm bao_*: hiệu ứng báo đã đổi, chạm giới hạn, hủy. Giao diện sửa trong settings.form.
 */
public class settings extends javax.swing.JPanel {
    private static final int[] y_dong = {130, 172, 238, 280, 322, 364, 406, 472, 514, 556, 598};

    private final tetris.ui.animation.reveal hien = new tetris.ui.animation.reveal(this);
    private int chon = 0;
    private javax.swing.JLabel[] dong;

    public settings() {
        initComponents();
        theme.gian_chu(lbl_1, 1f);
        theme.gian_chu(lbl_3, 2.4f);
        theme.gian_chu(lbl_4, 2.4f);
        theme.gian_chu(lbl_5, 2.4f);
        for (javax.swing.JLabel l : new javax.swing.JLabel[]{lbl_nhac_nen, lbl_hieu_ung, lbl_do_kho, lbl_das, lbl_arr, lbl_phim,
            lbl_11, lbl_12, lbl_13}) {
            theme.gian_chu(l, 1f);
        }
        dong = new javax.swing.JLabel[]{lbl_dong_0, lbl_dong_1, lbl_dong_2, lbl_dong_3, lbl_dong_4, lbl_dong_5, lbl_dong_6,
            lbl_dong_7, lbl_dong_8, lbl_dong_9, lbl_dong_10};
    }

    @Override
    public void paint(java.awt.Graphics g) {
        if (!hien.ve(g, super::paint)) {
            super.paint(g);
        }
    }

    public void khi_hien() {
        khi_hien(0);
    }

    public void khi_hien(int dong_dau) {
        hien.chay();
        chon(dong_dau);
    }

    public int dang_chon() {
        return chon;
    }

    public void chon(int i) {
        chon = i;
        tetris.ui.animation.effects.chon_dong(khung_chon, 40, y_dong[i], dong, null, i, dong.length);
    }

    public void loe() {
        khung_chon.loe();
    }

    private javax.swing.JLabel nhan_gia_tri(int dong_so) {
        switch (dong_so) {
            case tetris.core.model.setting.dong_nhac_nen: return lbl_nhac_nen;
            case tetris.core.model.setting.dong_hieu_ung: return lbl_hieu_ung;
            case tetris.core.model.setting.dong_do_kho: return lbl_do_kho;
            case tetris.core.model.setting.dong_das: return lbl_das;
            case tetris.core.model.setting.dong_arr: return lbl_arr;
            case tetris.core.model.setting.dong_phim: return lbl_phim;
            default: return null;
        }
    }

    public void bao_doi(int dong_so, int huong, boolean da_doi) {
        if (dong_so == tetris.core.model.setting.dong_do_kho) (huong < 0 ? arrow_1 : arrow_2).nhan();
        if (dong_so == tetris.core.model.setting.dong_das) (huong < 0 ? arrow_3 : arrow_4).nhan();
        if (dong_so == tetris.core.model.setting.dong_arr) (huong < 0 ? arrow_5 : arrow_6).nhan();
        javax.swing.JLabel l = nhan_gia_tri(dong_so);
        if (l == null) {
            return;
        }
        if (!da_doi) {
            tetris.ui.animation.effects.rung(l, 3, 220);
            return;
        }
        tetris.ui.animation.effects.nhay_mau(l, theme.nhan_sang, 360);
        tetris.ui.animation.effects.nay_ve(l, huong * 6, 0, 160);
    }

    public void bao_mo_phim() {
        arrow_7.nhan();
        khung_chon.loe();
    }

    public void bao_mac_dinh() {
        khung_chon.loe();
        for (int i = 0; i < y_dong.length; i++) {
            if (nhan_gia_tri(i) != null) tetris.ui.animation.effects.nhay_mau(nhan_gia_tri(i), theme.nhan_sang, 500);
        }
    }

    public void bao_huy(int dong_so) {
        if (nhan_gia_tri(dong_so) != null) tetris.ui.animation.effects.nhay_mau(nhan_gia_tri(dong_so), theme.canh_bao, 420);
    }

    public void hien_gia_tri(tetris.core.model.setting m) {
        thanh_nhac_nen.dat_muc(m.nhac_nen);
        lbl_nhac_nen.setText(m.nhac_nen + " %");
        thanh_hieu_ung.dat_muc(m.hieu_ung);
        lbl_hieu_ung.setText(m.hieu_ung + " %");
        lbl_do_kho.setText(tetris.core.model.setting.ten_do_kho[m.do_kho]);
        lbl_das.setText(m.das + " MS");
        lbl_arr.setText(m.arr == 0 ? "TỨC THÌ" : m.arr + " MS");
        lbl_phim.setText(m.phim.giong(new tetris.core.model.keymap()) ? "MẶC ĐỊNH" : "ĐÃ TÙY CHỈNH");
        bat_bong_khoi.dat_bat(m.bong_khoi);
        bat_luoi.dat_bat(m.luoi);
        bat_toan_man_hinh.dat_bat(m.toan_man_hinh);
        bat_giam_chuyen_dong.dat_bat(m.giam_chuyen_dong);
        bat_mu_mau.dat_bat(m.mu_mau);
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
        lbl_dong_8 = new javax.swing.JLabel();
        lbl_dong_9 = new javax.swing.JLabel();
        lbl_dong_10 = new javax.swing.JLabel();
        lbl_nhac_nen = new javax.swing.JLabel();
        lbl_hieu_ung = new javax.swing.JLabel();
        lbl_do_kho = new javax.swing.JLabel();
        lbl_das = new javax.swing.JLabel();
        lbl_arr = new javax.swing.JLabel();
        lbl_phim = new javax.swing.JLabel();
        lbl_6 = new javax.swing.JLabel();
        lbl_7 = new javax.swing.JLabel();
        lbl_8 = new javax.swing.JLabel();
        lbl_9 = new javax.swing.JLabel();
        lbl_10 = new javax.swing.JLabel();
        key_1 = new tetris.ui.component.key();
        key_2 = new tetris.ui.component.key();
        key_3 = new tetris.ui.component.key();
        key_4 = new tetris.ui.component.key();
        lbl_11 = new javax.swing.JLabel();
        key_5 = new tetris.ui.component.key();
        lbl_12 = new javax.swing.JLabel();
        key_6 = new tetris.ui.component.key();
        lbl_13 = new javax.swing.JLabel();
        key_7 = new tetris.ui.component.key();
        thanh_nhac_nen = new tetris.ui.component.volume();
        thanh_hieu_ung = new tetris.ui.component.volume();
        arrow_1 = new tetris.ui.component.arrow();
        arrow_2 = new tetris.ui.component.arrow();
        arrow_3 = new tetris.ui.component.arrow();
        arrow_4 = new tetris.ui.component.arrow();
        arrow_5 = new tetris.ui.component.arrow();
        arrow_6 = new tetris.ui.component.arrow();
        arrow_7 = new tetris.ui.component.arrow();
        bat_bong_khoi = new tetris.ui.component.toggle();
        bat_luoi = new tetris.ui.component.toggle();
        bat_toan_man_hinh = new tetris.ui.component.toggle();
        bat_giam_chuyen_dong = new tetris.ui.component.toggle();
        bat_mu_mau = new tetris.ui.component.toggle();
        khung_chon = new tetris.ui.component.highlight();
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
        lbl_2.setText("Xem trước ngay, ENTER để lưu");
        add(lbl_2);
        lbl_2.setBounds(40, 75, 250, 29);

        lbl_3.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_3.setForeground(new java.awt.Color(143, 211, 255));
        lbl_3.setText("ÂM THANH");
        add(lbl_3);
        lbl_3.setBounds(40, 106, 150, 26);

        lbl_4.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_4.setForeground(new java.awt.Color(143, 211, 255));
        lbl_4.setText("TRÒ CHƠI");
        add(lbl_4);
        lbl_4.setBounds(40, 214, 150, 26);

        lbl_5.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_5.setForeground(new java.awt.Color(143, 211, 255));
        lbl_5.setText("HIỂN THỊ VÀ TRỢ NĂNG");
        add(lbl_5);
        lbl_5.setBounds(40, 448, 250, 26);

        lbl_dong_0.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_dong_0.setText("Nhạc nền");
        add(lbl_dong_0);
        lbl_dong_0.setBounds(83, 134, 400, 33);

        lbl_dong_1.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_1.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_1.setText("Hiệu ứng âm thanh");
        add(lbl_dong_1);
        lbl_dong_1.setBounds(83, 176, 400, 33);

        lbl_dong_2.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_2.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_2.setText("Độ khó khi bắt đầu");
        add(lbl_dong_2);
        lbl_dong_2.setBounds(83, 242, 400, 33);

        lbl_dong_3.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_3.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_3.setText("Bóng khối");
        add(lbl_dong_3);
        lbl_dong_3.setBounds(83, 284, 400, 33);

        lbl_dong_4.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_4.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_4.setText("Độ trễ giữ phím (DAS)");
        add(lbl_dong_4);
        lbl_dong_4.setBounds(83, 326, 400, 33);

        lbl_dong_5.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_5.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_5.setText("Độ lặp khi giữ phím (ARR)");
        add(lbl_dong_5);
        lbl_dong_5.setBounds(83, 368, 400, 33);

        lbl_dong_6.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_6.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_6.setText("Thiết lập bàn phím");
        add(lbl_dong_6);
        lbl_dong_6.setBounds(83, 410, 400, 33);

        lbl_dong_7.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_7.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_7.setText("Lưới trong giếng");
        add(lbl_dong_7);
        lbl_dong_7.setBounds(83, 476, 400, 33);

        lbl_dong_8.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_8.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_8.setText("Toàn màn hình");
        add(lbl_dong_8);
        lbl_dong_8.setBounds(83, 518, 400, 33);

        lbl_dong_9.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_9.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_9.setText("Giảm chuyển động");
        add(lbl_dong_9);
        lbl_dong_9.setBounds(83, 560, 400, 33);

        lbl_dong_10.setFont(new java.awt.Font("Be Vietnam Pro SemiBold", 0, 14)); // NOI18N
        lbl_dong_10.setForeground(new java.awt.Color(163, 179, 214));
        lbl_dong_10.setText("Ký hiệu trên khối (mù màu)");
        add(lbl_dong_10);
        lbl_dong_10.setBounds(83, 602, 400, 33);

        lbl_nhac_nen.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_nhac_nen.setForeground(new java.awt.Color(234, 240, 255));
        lbl_nhac_nen.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_nhac_nen.setText("70 %");
        add(lbl_nhac_nen);
        lbl_nhac_nen.setBounds(692, 137, 50, 26);

        lbl_hieu_ung.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_hieu_ung.setForeground(new java.awt.Color(234, 240, 255));
        lbl_hieu_ung.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_hieu_ung.setText("80 %");
        add(lbl_hieu_ung);
        lbl_hieu_ung.setBounds(692, 179, 50, 26);

        lbl_do_kho.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_do_kho.setForeground(new java.awt.Color(234, 240, 255));
        lbl_do_kho.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_do_kho.setText("THƯỜNG");
        add(lbl_do_kho);
        lbl_do_kho.setBounds(636, 245, 86, 26);

        lbl_das.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_das.setForeground(new java.awt.Color(234, 240, 255));
        lbl_das.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_das.setText("170 MS");
        add(lbl_das);
        lbl_das.setBounds(636, 329, 86, 26);

        lbl_arr.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_arr.setForeground(new java.awt.Color(234, 240, 255));
        lbl_arr.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_arr.setText("50 MS");
        add(lbl_arr);
        lbl_arr.setBounds(636, 371, 86, 26);

        lbl_phim.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim.setForeground(new java.awt.Color(234, 240, 255));
        lbl_phim.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim.setText("TÙY CHỈNH");
        add(lbl_phim);
        lbl_phim.setBounds(560, 413, 162, 26);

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
        thanh_nhac_nen.setBounds(522, 145, 167, 10);

        thanh_hieu_ung.setName("80"); // NOI18N
        add(thanh_hieu_ung);
        thanh_hieu_ung.setBounds(522, 187, 167, 10);

        arrow_1.setName("trai"); // NOI18N
        add(arrow_1);
        arrow_1.setBounds(615, 255, 5, 6);

        arrow_2.setName("phai"); // NOI18N
        add(arrow_2);
        arrow_2.setBounds(737, 255, 5, 6);

        arrow_3.setName("trai"); // NOI18N
        add(arrow_3);
        arrow_3.setBounds(615, 339, 5, 6);

        arrow_4.setName("phai"); // NOI18N
        add(arrow_4);
        arrow_4.setBounds(737, 339, 5, 6);

        arrow_5.setName("trai"); // NOI18N
        add(arrow_5);
        arrow_5.setBounds(615, 381, 5, 6);

        arrow_6.setName("phai"); // NOI18N
        add(arrow_6);
        arrow_6.setBounds(737, 381, 5, 6);

        arrow_7.setName("phai"); // NOI18N
        add(arrow_7);
        arrow_7.setBounds(737, 423, 5, 6);

        bat_bong_khoi.setName("bat"); // NOI18N
        add(bat_bong_khoi);
        bat_bong_khoi.setBounds(696, 288, 46, 24);

        bat_luoi.setName("bat"); // NOI18N
        add(bat_luoi);
        bat_luoi.setBounds(696, 480, 46, 24);

        bat_toan_man_hinh.setName("tat"); // NOI18N
        add(bat_toan_man_hinh);
        bat_toan_man_hinh.setBounds(696, 522, 46, 24);

        bat_giam_chuyen_dong.setName("tat"); // NOI18N
        add(bat_giam_chuyen_dong);
        bat_giam_chuyen_dong.setBounds(696, 564, 46, 24);

        bat_mu_mau.setName("tat"); // NOI18N
        add(bat_mu_mau);
        bat_mu_mau.setBounds(696, 606, 46, 24);

        khung_chon.setName("dong"); // NOI18N
        add(khung_chon);
        khung_chon.setBounds(40, 130, 720, 40);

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
    private javax.swing.JLabel lbl_dong_8;
    private javax.swing.JLabel lbl_dong_9;
    private javax.swing.JLabel lbl_dong_10;
    private javax.swing.JLabel lbl_nhac_nen;
    private javax.swing.JLabel lbl_hieu_ung;
    private javax.swing.JLabel lbl_do_kho;
    private javax.swing.JLabel lbl_das;
    private javax.swing.JLabel lbl_arr;
    private javax.swing.JLabel lbl_phim;
    private javax.swing.JLabel lbl_6;
    private javax.swing.JLabel lbl_7;
    private javax.swing.JLabel lbl_8;
    private javax.swing.JLabel lbl_9;
    private javax.swing.JLabel lbl_10;
    private tetris.ui.component.key key_1;
    private tetris.ui.component.key key_2;
    private tetris.ui.component.key key_3;
    private tetris.ui.component.key key_4;
    private javax.swing.JLabel lbl_11;
    private tetris.ui.component.key key_5;
    private javax.swing.JLabel lbl_12;
    private tetris.ui.component.key key_6;
    private javax.swing.JLabel lbl_13;
    private tetris.ui.component.key key_7;
    private tetris.ui.component.volume thanh_nhac_nen;
    private tetris.ui.component.volume thanh_hieu_ung;
    private tetris.ui.component.arrow arrow_1;
    private tetris.ui.component.arrow arrow_2;
    private tetris.ui.component.arrow arrow_3;
    private tetris.ui.component.arrow arrow_4;
    private tetris.ui.component.arrow arrow_5;
    private tetris.ui.component.arrow arrow_6;
    private tetris.ui.component.arrow arrow_7;
    private tetris.ui.component.toggle bat_bong_khoi;
    private tetris.ui.component.toggle bat_luoi;
    private tetris.ui.component.toggle bat_toan_man_hinh;
    private tetris.ui.component.toggle bat_giam_chuyen_dong;
    private tetris.ui.component.toggle bat_mu_mau;
    private tetris.ui.component.highlight khung_chon;
    private javax.swing.JLabel lbl_14;
    // End of variables declaration//GEN-END:variables
}
