package tetris.ui.dialog;

import tetris.ui.theme.theme;

/**
 * M04/M06 - Hộp Game Over: điểm, level, hàng, thời gian, số Tetris.
 * Nếu vào top 10 thì hiện ô nhập tên và mục Lưu điểm. dat_du_lieu: đưa số liệu vào hộp.
 * Ô nhập tên là JTextField (o_go) đặt đè lên lbl_ten để gõ được tiếng Việt qua bộ gõ của hệ điều hành;
 * chỉ nhận chữ, số, khoảng trắng, _ và -, tối đa 12 ký tự. khi_go: báo cho controller để phát âm thanh.
 * Giao diện sửa trong game_over_dialog.form.
 */
public class game_over_dialog extends javax.swing.JPanel {
    public static final int toi_da_ten = 12;
    private int y_muc_dau = 424, hang_xep = 1;
    private boolean ky_luc = true;
    private final javax.swing.JTextField o_go = new javax.swing.JTextField();
    private Runnable khi_them = () -> { }, khi_xoa = () -> { }, khi_loi = () -> { };
    private javax.swing.JComponent[] phan_tren;
    private final java.util.Map<javax.swing.JComponent, java.awt.Point> vi_tri_goc = new java.util.HashMap<>();

    public game_over_dialog() {
        initComponents();
        theme.gian_chu(lbl_game_over, 1f);
        theme.gian_chu(lbl_ky_luc, 1f);
        theme.gian_chu(lbl_nhan_level, 2.4f);
        theme.gian_chu(lbl_nhan_hang, 2.4f);
        theme.gian_chu(lbl_nhan_thoi_gian, 2.4f);
        theme.gian_chu(lbl_nhan_tetris, 2.4f);
        theme.gian_chu(lbl_nhan_ten, 2.4f);
        theme.gian_chu(lbl_ten, 1f);
        theme.gian_chu(lbl_dem_chu, 1f);
        theme.gian_chu(lbl_muc_0, 1f);
        theme.gian_chu(lbl_phim_muc_0, 1f);
        theme.gian_chu(lbl_muc_1, 1f);
        theme.gian_chu(lbl_phim_muc_1, 1f);
        theme.gian_chu(lbl_muc_2, 1f);
        theme.gian_chu(lbl_phim_muc_2, 1f);
        muc = new javax.swing.JLabel[]{lbl_muc_0, lbl_muc_1, lbl_muc_2};
        phim_muc = new javax.swing.JLabel[]{lbl_phim_muc_0, lbl_phim_muc_1, lbl_phim_muc_2};
        phan_tren = new javax.swing.JComponent[]{lbl_ly_do, lbl_game_over, lbl_diem, lbl_nhan_level, lbl_level, lbl_nhan_hang,
            lbl_hang, lbl_nhan_thoi_gian, lbl_thoi_gian, lbl_nhan_tetris, lbl_tetris, lbl_vach_0, lbl_vach_1, lbl_vach_2};
        for (javax.swing.JComponent l : phan_tren) vi_tri_goc.put(l, l.getLocation());
        for (javax.swing.JLabel l : muc) vi_tri_goc.put(l, l.getLocation());
        for (javax.swing.JLabel l : phim_muc) vi_tri_goc.put(l, l.getLocation());
        tao_o_go();
    }

    private void tao_o_go() {
        o_go.setFont(lbl_ten.getFont());
        o_go.setForeground(lbl_ten.getForeground());
        o_go.setCaretColor(lbl_con_tro.getBackground());
        o_go.setSelectionColor(tetris.ui.theme.gfx.alpha(lbl_con_tro.getBackground(), 0.35));
        o_go.setSelectedTextColor(lbl_ten.getForeground());
        o_go.setOpaque(false);
        o_go.setBorder(null);
        o_go.setFocusTraversalKeysEnabled(false);
        o_go.setBounds(lbl_ten.getX(), lbl_ten.getY(), lbl_dem_chu.getX() - lbl_ten.getX() - 8, lbl_ten.getHeight());
        ((javax.swing.text.AbstractDocument) o_go.getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int vi_tri, String chu, javax.swing.text.AttributeSet a)
                    throws javax.swing.text.BadLocationException {
                replace(fb, vi_tri, 0, chu, a);
            }

            @Override
            public void replace(FilterBypass fb, int vi_tri, int dai, String chu, javax.swing.text.AttributeSet a)
                    throws javax.swing.text.BadLocationException {
                String moi = chu == null ? "" : java.text.Normalizer.normalize(chu, java.text.Normalizer.Form.NFC);
                boolean hop_le = moi.codePoints().allMatch(c -> Character.isLetterOrDigit(c) || c == ' ' || c == '_' || c == '-');
                if (!hop_le || fb.getDocument().getLength() - dai + moi.length() > toi_da_ten) {
                    bao_qua_dai();
                    return;
                }
                fb.replace(vi_tri, dai, moi, a);
            }
        });
        o_go.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                cap_nhat_ten();
                o_nhap.loe();
                khi_them.run();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                cap_nhat_ten();
                khi_xoa.run();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
            }
        });
        lbl_ten.setVisible(false);
        lbl_con_tro.setVisible(false);
        add(o_go, 0);
    }

    public void khi_go(Runnable them, Runnable xoa, Runnable loi) {
        khi_them = them;
        khi_xoa = xoa;
        khi_loi = loi;
    }

    public boolean dang_go() {
        return ky_luc && isVisible() && o_go.isFocusOwner();
    }

    private void bao_qua_dai() {
        khi_loi.run();
        tetris.ui.animation.effects.nhay_mau(lbl_dem_chu, theme.nguy_hiem, 520);
        tetris.ui.animation.effects.rung(lbl_dem_chu, 3, 220);
    }

    int so_muc() {
        return ky_luc ? 3 : 2;
    }

    public void bao_thieu_ten() {
        o_nhap.bao_loi();
        tetris.ui.animation.effects.rung(o_nhap, 6, 320);
        tetris.ui.animation.effects.rung(o_go, 6, 320);
        tetris.ui.animation.effects.nhay_mau(lbl_nhan_ten, theme.nguy_hiem, 620);
    }

    public boolean la_ky_luc() {
        return ky_luc;
    }

    public int hang_xep() {
        return hang_xep;
    }

    public String ten() {
        return o_go.getText().trim();
    }

    public int so_ky_tu() {
        return o_go.getDocument().getLength();
    }

    public String muc_dang_chon() {
        return muc[dang_chon()].getText();
    }

    public void dat_du_lieu(int hang_xep, String diem, int level, int hang, String thoi_gian, int so_tetris,
            long thieu, long diem_so, String ten_goi_y) {
        this.hang_xep = hang_xep;
        ky_luc = hang_xep > 0;
        int lech = ky_luc ? 0 : 51;
        for (javax.swing.JComponent l : phan_tren) {
            java.awt.Point p = vi_tri_goc.get(l);
            l.setLocation(p.x, p.y + lech);
        }
        for (javax.swing.JComponent c : new javax.swing.JComponent[]{lbl_ky_luc, nen_ky_luc, lbl_nhan_ten, o_nhap,
            o_go, lbl_dem_chu, lbl_muc_2, lbl_phim_muc_2}) {
            c.setVisible(ky_luc);
        }
        lbl_diem.setText(diem);
        lbl_level.setText(String.valueOf(level));
        lbl_hang.setText(String.valueOf(hang));
        lbl_thoi_gian.setText(thoi_gian);
        lbl_tetris.setText(String.valueOf(so_tetris));
        if (ky_luc) {
            lbl_ky_luc.setText(hang_xep == 1 ? "KỶ LỤC MỚI · HẠNG 1" : "TOP 10 · HẠNG " + hang_xep);
            int rong = lbl_diem.getFontMetrics(lbl_diem.getFont()).stringWidth(diem);
            nen_ky_luc.setLocation(209 + rong + 12, nen_ky_luc.getY());
            lbl_ky_luc.setLocation(nen_ky_luc.getX() + 10, lbl_ky_luc.getY());
            hop.dat_mau("thanh_cong");
            hop.setBounds(80, -5, 640, 730);
            lbl_muc_0.setText("Lưu điểm"); lbl_phim_muc_0.setText("ENTER");
            lbl_muc_1.setText("Chơi lại"); lbl_phim_muc_1.setText("R");
            lbl_muc_2.setText("Về menu"); lbl_phim_muc_2.setText("ESC");
            lbl_thieu.setText("");
            thanh_top.setVisible(false);
            nen_thanh_top.setVisible(false);
            Runnable them = khi_them, xoa = khi_xoa;
            khi_them = () -> { };
            khi_xoa = () -> { };
            o_go.setText(ten_goi_y == null ? "" : ten_goi_y);
            khi_them = them;
            khi_xoa = xoa;
            cap_nhat_ten();
            y_muc_dau = 424;
        } else {
            hop.dat_mau("nguy_hiem");
            hop.setBounds(80, 46, 640, 629);
            lbl_muc_0.setText("Chơi lại"); lbl_phim_muc_0.setText("R");
            lbl_muc_1.setText("Về menu"); lbl_phim_muc_1.setText("ESC");
            lbl_thieu.setText("Cần thêm " + String.format("%,d", thieu).replace(',', '.') + " điểm để vào top 10");
            thanh_top.setVisible(true);
            thanh_top.setSize((int) Math.round(382.0 * diem_so / Math.max(1, diem_so + thieu)), 4);
            nen_thanh_top.setVisible(true);
            y_muc_dau = 434;
        }
        for (javax.swing.JLabel l : muc) {
            java.awt.Point p = vi_tri_goc.get(l);
            l.setLocation(p.x, p.y + y_muc_dau - 424);
        }
        for (javax.swing.JLabel l : phim_muc) {
            java.awt.Point p = vi_tri_goc.get(l);
            l.setLocation(p.x, p.y + y_muc_dau - 424);
        }
        repaint();
    }

    public void bao_khong_luu() {
        lbl_thieu.setText("Chưa kết nối được SQL Server, ván này không được lưu");
        thanh_top.setVisible(false);
        nen_thanh_top.setVisible(false);
    }

    public void go_chu(char c) {
        o_go.setCaretPosition(so_ky_tu());
        o_go.replaceSelection(String.valueOf(c));
    }

    public void xoa_chu() {
        if (ky_luc && so_ky_tu() > 0) {
            try {
                o_go.getDocument().remove(so_ky_tu() - 1, 1);
            } catch (javax.swing.text.BadLocationException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    private void cap_nhat_ten() {
        lbl_dem_chu.setText(so_ky_tu() + "/" + toi_da_ten);
        lbl_muc_0.setForeground(ten().isEmpty() ? theme.chu_3 : (dang_chon() == 0 ? theme.chu_1 : theme.chu_2));
    }

    private int chon = 0;
    private javax.swing.JLabel[] muc, phim_muc;

    public int dang_chon() {
        return chon;
    }

    private double tien_do = 1;
    private float do_hien = 1f;
    private long mo_luc;
    private final javax.swing.Timer hien_dan = new javax.swing.Timer(15, e -> {
        tien_do = Math.min(1, (System.currentTimeMillis() - mo_luc) / 480.0);
        do_hien = (float) tetris.ui.animation.effects.cham_dan(Math.min(1, tien_do * 1.4));
        if (tien_do < 1) do_hien = Math.min(do_hien, 0.999f);
        if (do_hien >= 1f) {
            ((javax.swing.Timer) e.getSource()).stop();
        }
        repaint();
    });

    @Override
    protected void paintChildren(java.awt.Graphics g) {
        if (do_hien >= 1f) {
            super.paintChildren(g);
        } else {
            tetris.ui.animation.effects.ve_bat_ra(this, g, overlay_1, hop, tien_do);
        }
    }

    @Override
    public void paint(java.awt.Graphics g) {
        if (do_hien >= 1f) {
            super.paint(g);
            return;
        }
        java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
        g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, Math.max(0f, do_hien)));
        super.paint(g2);
        g2.dispose();
    }

    public void mo() {
        chon(0);
        setVisible(true);
        if (ky_luc) javax.swing.SwingUtilities.invokeLater(o_go::requestFocusInWindow);
        if (!tetris.ui.animation.effects.giam_chuyen_dong()) {
            mo_luc = System.currentTimeMillis();
            do_hien = 0f;
            hien_dan.restart();
            tien_do = 0;
            javax.swing.Timer loe = new javax.swing.Timer(480, e -> khung_chon.loe());
            loe.setRepeats(false);
            loe.start();
            javax.swing.Timer rung = new javax.swing.Timer(280, e -> tetris.ui.animation.effects.rung(lbl_game_over, 5, 360));
            rung.setRepeats(false);
            rung.start();
            String so = lbl_diem.getText().replaceAll("[^0-9]", "");
            if (!so.isEmpty()) {
                tetris.ui.animation.effects.dem_so(lbl_diem, Long.parseLong(so), 900);
            }
            if (ky_luc) {
                int[] lan = {0};
                javax.swing.Timer nhay = new javax.swing.Timer(500, null);
                nhay.addActionListener(e -> {
                    if (lan[0]++ >= 4 || !isVisible()) {
                        nhay.stop();
                        return;
                    }
                    tetris.ui.animation.effects.nhay_mau(lbl_ky_luc, java.awt.Color.WHITE, 460);
                });
                nhay.setInitialDelay(600);
                nhay.start();
            }
        }
    }

    public void len() {
        chon((chon + so_muc() - 1) % so_muc());
    }

    public void xuong() {
        chon((chon + 1) % so_muc());
    }

    public void chon(int i) {
        chon = i;
        tetris.ui.animation.effects.chon_dong(khung_chon, khung_chon.getX(), y_muc_dau - 30 + i * 60, muc, phim_muc, i, muc.length);
    }

    static {
        theme.nap_font();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        lbl_ly_do = new javax.swing.JLabel();
        lbl_game_over = new javax.swing.JLabel();
        lbl_diem = new javax.swing.JLabel();
        lbl_ky_luc = new javax.swing.JLabel();
        lbl_nhan_level = new javax.swing.JLabel();
        lbl_level = new javax.swing.JLabel();
        lbl_nhan_hang = new javax.swing.JLabel();
        lbl_hang = new javax.swing.JLabel();
        lbl_nhan_thoi_gian = new javax.swing.JLabel();
        lbl_thoi_gian = new javax.swing.JLabel();
        lbl_nhan_tetris = new javax.swing.JLabel();
        lbl_tetris = new javax.swing.JLabel();
        lbl_nhan_ten = new javax.swing.JLabel();
        lbl_ten = new javax.swing.JLabel();
        lbl_dem_chu = new javax.swing.JLabel();
        lbl_thieu = new javax.swing.JLabel();
        lbl_muc_0 = new javax.swing.JLabel();
        lbl_phim_muc_0 = new javax.swing.JLabel();
        lbl_muc_1 = new javax.swing.JLabel();
        lbl_phim_muc_1 = new javax.swing.JLabel();
        lbl_muc_2 = new javax.swing.JLabel();
        lbl_phim_muc_2 = new javax.swing.JLabel();
        lbl_con_tro = new javax.swing.JLabel();
        khung_chon = new tetris.ui.component.highlight();
        nen_ky_luc = new tetris.ui.component.badge();
        o_nhap = new tetris.ui.component.input();
        thanh_top = new tetris.ui.component.bar();
        nen_thanh_top = new tetris.ui.component.bar();
        lbl_vach_0 = new javax.swing.JLabel();
        lbl_vach_1 = new javax.swing.JLabel();
        lbl_vach_2 = new javax.swing.JLabel();
        hop = new tetris.ui.component.box();
        overlay_1 = new tetris.ui.component.overlay();

        setOpaque(false);
        setPreferredSize(new java.awt.Dimension(800, 720));
        setLayout(null);

        lbl_ly_do.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 12)); // NOI18N
        lbl_ly_do.setForeground(new java.awt.Color(255, 107, 107));
        lbl_ly_do.setText("Khối mới đã chạm đỉnh");
        add(lbl_ly_do);
        lbl_ly_do.setBounds(209, 118, 200, 29);

        lbl_game_over.setFont(new java.awt.Font("Chakra Petch Bold", 0, 32)); // NOI18N
        lbl_game_over.setForeground(new java.awt.Color(234, 240, 255));
        lbl_game_over.setText("GAME OVER");
        add(lbl_game_over);
        lbl_game_over.setBounds(209, 139, 300, 47);

        lbl_diem.setFont(new java.awt.Font("Chakra Petch Bold", 0, 48)); // NOI18N
        lbl_diem.setForeground(new java.awt.Color(234, 240, 255));
        lbl_diem.setText("186.500");
        add(lbl_diem);
        lbl_diem.setBounds(209, 194, 260, 60);

        lbl_ky_luc.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_ky_luc.setForeground(new java.awt.Color(6, 13, 31));
        lbl_ky_luc.setText("KỶ LỤC MỚI · HẠNG 1");
        add(lbl_ky_luc);
        lbl_ky_luc.setBounds(412, 211, 140, 26);

        lbl_nhan_level.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_nhan_level.setForeground(new java.awt.Color(110, 128, 168));
        lbl_nhan_level.setText("LEVEL");
        add(lbl_nhan_level);
        lbl_nhan_level.setBounds(209, 262, 80, 26);

        lbl_level.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_level.setForeground(new java.awt.Color(234, 240, 255));
        lbl_level.setText("9");
        add(lbl_level);
        lbl_level.setBounds(209, 280, 80, 36);

        lbl_nhan_hang.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_nhan_hang.setForeground(new java.awt.Color(110, 128, 168));
        lbl_nhan_hang.setText("HÀNG");
        add(lbl_nhan_hang);
        lbl_nhan_hang.setBounds(308, 262, 80, 26);

        lbl_hang.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_hang.setForeground(new java.awt.Color(234, 240, 255));
        lbl_hang.setText("87");
        add(lbl_hang);
        lbl_hang.setBounds(308, 280, 80, 36);

        lbl_nhan_thoi_gian.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_nhan_thoi_gian.setForeground(new java.awt.Color(110, 128, 168));
        lbl_nhan_thoi_gian.setText("THỜI GIAN");
        add(lbl_nhan_thoi_gian);
        lbl_nhan_thoi_gian.setBounds(408, 262, 84, 26);

        lbl_thoi_gian.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_thoi_gian.setForeground(new java.awt.Color(234, 240, 255));
        lbl_thoi_gian.setText("12:05");
        add(lbl_thoi_gian);
        lbl_thoi_gian.setBounds(408, 280, 80, 36);

        lbl_nhan_tetris.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_nhan_tetris.setForeground(new java.awt.Color(110, 128, 168));
        lbl_nhan_tetris.setText("TETRIS");
        add(lbl_nhan_tetris);
        lbl_nhan_tetris.setBounds(507, 262, 80, 26);

        lbl_tetris.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_tetris.setForeground(new java.awt.Color(234, 240, 255));
        lbl_tetris.setText("6");
        add(lbl_tetris);
        lbl_tetris.setBounds(507, 280, 80, 36);

        lbl_nhan_ten.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_nhan_ten.setForeground(new java.awt.Color(143, 211, 255));
        lbl_nhan_ten.setText("TÊN CỦA BẠN");
        add(lbl_nhan_ten);
        lbl_nhan_ten.setBounds(209, 324, 200, 26);

        lbl_ten.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_ten.setForeground(new java.awt.Color(234, 240, 255));
        lbl_ten.setText("thuy");
        add(lbl_ten);
        lbl_ten.setBounds(227, 359, 300, 38);

        lbl_dem_chu.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_dem_chu.setForeground(new java.awt.Color(110, 128, 168));
        lbl_dem_chu.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_dem_chu.setText("4/12");
        add(lbl_dem_chu);
        lbl_dem_chu.setBounds(513, 365, 60, 26);

        lbl_thieu.setFont(new java.awt.Font("Be Vietnam Pro Regular", 0, 14)); // NOI18N
        lbl_thieu.setForeground(new java.awt.Color(163, 179, 214));
        lbl_thieu.setText("");
        add(lbl_thieu);
        lbl_thieu.setBounds(209, 375, 382, 33);

        lbl_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_0.setForeground(new java.awt.Color(234, 240, 255));
        lbl_muc_0.setText("Lưu điểm");
        add(lbl_muc_0);
        lbl_muc_0.setBounds(254, 433, 220, 38);

        lbl_phim_muc_0.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_0.setForeground(new java.awt.Color(143, 211, 255));
        lbl_phim_muc_0.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_0.setText("ENTER");
        add(lbl_phim_muc_0);
        lbl_phim_muc_0.setBounds(473, 439, 100, 26);

        lbl_muc_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_1.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_1.setText("Chơi lại");
        add(lbl_muc_1);
        lbl_muc_1.setBounds(254, 493, 220, 38);

        lbl_phim_muc_1.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_1.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_1.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_1.setText("R");
        add(lbl_phim_muc_1);
        lbl_phim_muc_1.setBounds(473, 499, 100, 26);

        lbl_muc_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 22)); // NOI18N
        lbl_muc_2.setForeground(new java.awt.Color(163, 179, 214));
        lbl_muc_2.setText("Về menu");
        add(lbl_muc_2);
        lbl_muc_2.setBounds(254, 553, 220, 38);

        lbl_phim_muc_2.setFont(new java.awt.Font("Chakra Petch SemiBold", 0, 12)); // NOI18N
        lbl_phim_muc_2.setForeground(new java.awt.Color(110, 128, 168));
        lbl_phim_muc_2.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lbl_phim_muc_2.setText("ESC");
        add(lbl_phim_muc_2);
        lbl_phim_muc_2.setBounds(473, 559, 100, 26);

        lbl_con_tro.setBackground(new java.awt.Color(108, 156, 255));
        lbl_con_tro.setOpaque(true);
        add(lbl_con_tro);
        lbl_con_tro.setBounds(278, 366, 2, 24);

        add(khung_chon);
        khung_chon.setBounds(179, 394, 442, 116);

        nen_ky_luc.setName("thanh_cong"); // NOI18N
        add(nen_ky_luc);
        nen_ky_luc.setBounds(402, 212, 153, 24);

        add(o_nhap);
        o_nhap.setBounds(209, 352, 382, 52);

        thanh_top.setName("canh_bao"); // NOI18N
        add(thanh_top);
        thanh_top.setBounds(209, 410, 312, 4);

        add(nen_thanh_top);
        nen_thanh_top.setBounds(209, 410, 382, 4);

        lbl_vach_0.setBackground(new java.awt.Color(27, 48, 92));
        lbl_vach_0.setOpaque(true);
        add(lbl_vach_0);
        lbl_vach_0.setBounds(293, 268, 1, 42);

        lbl_vach_1.setBackground(new java.awt.Color(27, 48, 92));
        lbl_vach_1.setOpaque(true);
        add(lbl_vach_1);
        lbl_vach_1.setBounds(393, 268, 1, 42);

        lbl_vach_2.setBackground(new java.awt.Color(27, 48, 92));
        lbl_vach_2.setOpaque(true);
        add(lbl_vach_2);
        lbl_vach_2.setBounds(492, 268, 1, 42);

        hop.setName("thanh_cong"); // NOI18N
        add(hop);
        hop.setBounds(80, -5, 640, 730);

        overlay_1.setName("78"); // NOI18N
        add(overlay_1);
        overlay_1.setBounds(0, 0, 800, 720);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lbl_ly_do;
    private javax.swing.JLabel lbl_game_over;
    private javax.swing.JLabel lbl_diem;
    private javax.swing.JLabel lbl_ky_luc;
    private javax.swing.JLabel lbl_nhan_level;
    private javax.swing.JLabel lbl_level;
    private javax.swing.JLabel lbl_nhan_hang;
    private javax.swing.JLabel lbl_hang;
    private javax.swing.JLabel lbl_nhan_thoi_gian;
    private javax.swing.JLabel lbl_thoi_gian;
    private javax.swing.JLabel lbl_nhan_tetris;
    private javax.swing.JLabel lbl_tetris;
    private javax.swing.JLabel lbl_nhan_ten;
    private javax.swing.JLabel lbl_ten;
    private javax.swing.JLabel lbl_dem_chu;
    private javax.swing.JLabel lbl_thieu;
    private javax.swing.JLabel lbl_muc_0;
    private javax.swing.JLabel lbl_phim_muc_0;
    private javax.swing.JLabel lbl_muc_1;
    private javax.swing.JLabel lbl_phim_muc_1;
    private javax.swing.JLabel lbl_muc_2;
    private javax.swing.JLabel lbl_phim_muc_2;
    private javax.swing.JLabel lbl_con_tro;
    private tetris.ui.component.highlight khung_chon;
    private tetris.ui.component.badge nen_ky_luc;
    private tetris.ui.component.input o_nhap;
    private tetris.ui.component.bar thanh_top;
    private tetris.ui.component.bar nen_thanh_top;
    private javax.swing.JLabel lbl_vach_0;
    private javax.swing.JLabel lbl_vach_1;
    private javax.swing.JLabel lbl_vach_2;
    private tetris.ui.component.box hop;
    private tetris.ui.component.overlay overlay_1;
    // End of variables declaration//GEN-END:variables
}
