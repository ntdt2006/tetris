package tetris.infrastructure.audio;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

// M08 - Hiệu ứng âm thanh nạp từ resources/sfx (/sfx/*.wav), nhạc nền nạp từ resources/music (/music/*.wav).
public final class sound {
    public static final String[] ten_tieng = {
        "move", "rotate", "hard_drop", "lock", "hold", "line_clear", "tetris", "level_up", "game_over",
        "countdown", "go", "pause", "resume", "new_record", "save_score",
        "menu_move", "menu_select", "menu_back", "dialog_open",
        "value_change", "value_limit", "reset", "type", "type_delete", "error", "clear_board"
    };
    public static final String nhac_menu = "title_screen", nhac_ket_qua = "cave_echo", nhac_choi = "puzzle_room",
            nhac_choi_nhanh = "overworld_trail", nhac_level_cao = "boss_rush";
    public static final String[] ten_nhac = {nhac_menu, nhac_ket_qua, nhac_choi, nhac_choi_nhanh, nhac_level_cao};
    private static final Map<String, Float> giam_nhac = Map.of(
            nhac_menu, -12f, nhac_ket_qua, -14f, nhac_choi, -9f, nhac_choi_nhanh, -12f, nhac_level_cao, -11.5f);
    private static final int chuyen_nhac_ms = 900, tam_nhac_ms = 250, dung_nhac_ms = 1200;

    private static final float tan_so = 44100f;
    private static final AudioFormat dinh_dang = new AudioFormat(tan_so, 16, 2, true, false);
    private static final int khung_moi_lan = 256, toi_da_mot_tieng = 3, toi_da_tieng = 24;

    private static final Map<String, short[]> kho = new HashMap<>();
    private static final Map<String, short[]> kho_nhac = new HashMap<>();
    private static final List<tieng> dang_phat = new ArrayList<>();
    private static final List<ban_nhac> nhac_tat_dan = new ArrayList<>();
    private static ban_nhac nhac_chinh;
    private static boolean nhac_tam;
    private static volatile int am_luong = 80, am_luong_nhac = 70;
    private static volatile boolean da_nap, tat_tieng;

    private static final class tieng {
        final String ten;
        final short[] du_lieu;
        int vi_tri;

        tieng(String ten, short[] du_lieu) {
            this.ten = ten;
            this.du_lieu = du_lieu;
        }
    }

    private static final class ban_nhac {
        final String ten;
        short[] du_lieu;
        int vi_tri;
        float muc, dich, buoc;

        ban_nhac(String ten) {
            this.ten = ten;
            this.du_lieu = kho_nhac.get(ten);
        }

        void doi_muc(float muc_moi, int ms) {
            dich = muc_moi;
            buoc = Math.abs(muc_moi - muc) / Math.max(1f, ms * tan_so / 1000f);
        }
    }

    private sound() {
    }

    public static void nap() {
        synchronized (sound.class) {
            if (da_nap) {
                return;
            }
            da_nap = true;
        }
        for (String ten : ten_tieng) {
            short[] d = doc("/sfx/" + ten + ".wav");
            if (d != null) {
                synchronized (sound.class) {
                    kho.put(ten, d);
                }
            }
        }
        SourceDataLine ra = mo_duong_ra();
        if (ra != null) {
            Thread t = new Thread(() -> chay(ra), "tron_am_thanh");
            t.setDaemon(true);
            t.setPriority(Thread.MAX_PRIORITY);
            t.start();
        }
        for (String ten : ten_nhac) {
            short[] d = doc("/music/" + ten + ".wav");
            if (d != null) {
                synchronized (sound.class) {
                    kho_nhac.put(ten, d);
                    if (nhac_chinh != null && nhac_chinh.ten.equals(ten) && nhac_chinh.du_lieu == null) {
                        nhac_chinh.du_lieu = d;
                        nhac_chinh.vi_tri = 0;
                    }
                }
            }
        }
    }

    private static short[] doc(String duong_dan) {
        try (InputStream in = sound.class.getResourceAsStream(duong_dan)) {
            if (in == null) {
                throw new IllegalStateException("không tìm thấy " + duong_dan);
            }
            try (AudioInputStream goc = AudioSystem.getAudioInputStream(new BufferedInputStream(in))) {
                AudioFormat f = goc.getFormat();
                int kenh = f.getChannels();
                AudioInputStream a = goc;
                AudioFormat pcm = new AudioFormat(f.getSampleRate(), 16, kenh, true, false);
                if (!f.matches(pcm)) {
                    a = AudioSystem.getAudioInputStream(pcm, a);
                }
                if (pcm.getSampleRate() != tan_so) {
                    a = AudioSystem.getAudioInputStream(new AudioFormat(tan_so, 16, kenh, true, false), a);
                }
                byte[] b = a.readAllBytes();
                int so_mau = b.length / 2;
                short[] s = new short[kenh == 1 ? so_mau * 2 : so_mau];
                for (int i = 0; i < so_mau; i++) {
                    short v = (short) ((b[2 * i] & 0xff) | (b[2 * i + 1] << 8));
                    if (kenh == 1) {
                        s[2 * i] = v;
                        s[2 * i + 1] = v;
                    } else {
                        s[i] = v;
                    }
                }
                return s;
            }
        } catch (Exception e) {
            System.err.println("[ÂM THANH] Không nạp được " + duong_dan + ": " + e.getMessage());
            return null;
        }
    }

    private static SourceDataLine mo_duong_ra() {
        try {
            SourceDataLine ra = AudioSystem.getSourceDataLine(dinh_dang);
            ra.open(dinh_dang, khung_moi_lan * 4 * 8);
            ra.start();
            return ra;
        } catch (Exception e) {
            System.err.println("[ÂM THANH] Không mở được thiết bị âm thanh: " + e.getMessage());
            return null;
        }
    }

    private static void chay(SourceDataLine ra) {
        byte[] b = new byte[khung_moi_lan * 4];
        while (true) {
            tron(b, khung_moi_lan);
            ra.write(b, 0, b.length);
        }
    }

    static void tron(byte[] ra, int so_khung) {
        int n = so_khung * 2;
        float[] cong = new float[n];
        synchronized (sound.class) {
            float g = tat_tieng ? 0f : am_luong / 100f;
            for (int k = dang_phat.size() - 1; k >= 0; k--) {
                tieng t = dang_phat.get(k);
                int so = Math.min(n, t.du_lieu.length - t.vi_tri);
                for (int i = 0; i < so; i++) {
                    cong[i] += t.du_lieu[t.vi_tri + i] * g;
                }
                t.vi_tri += so;
                if (t.vi_tri >= t.du_lieu.length) {
                    dang_phat.remove(k);
                }
            }
            float gn = tat_tieng ? 0f : am_luong_nhac / 100f;
            for (int k = nhac_tat_dan.size() - 1; k >= 0; k--) {
                if (tron_nhac(nhac_tat_dan.get(k), cong, n, gn)) nhac_tat_dan.remove(k);
            }
            if (nhac_chinh != null && (!nhac_tam || nhac_chinh.muc > 0f)) {
                tron_nhac(nhac_chinh, cong, n, gn);
            }
        }
        for (int i = 0; i < n; i++) {
            int v = Math.round(Math.max(-32768f, Math.min(32767f, cong[i])));
            ra[2 * i] = (byte) v;
            ra[2 * i + 1] = (byte) (v >> 8);
        }
    }

    private static boolean tron_nhac(ban_nhac b, float[] cong, int n, float gn) {
        if (b.du_lieu == null) {
            return b.dich <= 0f;
        }
        float g = gn * (float) Math.pow(10, giam_nhac.getOrDefault(b.ten, 0f) / 20f);
        for (int i = 0; i < n; i += 2) {
            if (b.muc < b.dich) b.muc = Math.min(b.dich, b.muc + b.buoc);
            else if (b.muc > b.dich) b.muc = Math.max(b.dich, b.muc - b.buoc);
            float m = g * b.muc;
            cong[i] += b.du_lieu[b.vi_tri] * m;
            cong[i + 1] += b.du_lieu[b.vi_tri + 1] * m;
            b.vi_tri += 2;
            if (b.vi_tri >= b.du_lieu.length) b.vi_tri = 0;
        }
        return b.dich <= 0f && b.muc <= 0f;
    }

    public static synchronized void phat(String ten) {
        if (am_luong <= 0 || tat_tieng) {
            return;
        }
        short[] d = kho.get(ten);
        if (d == null) {
            return;
        }
        int cung = 0, cu_nhat = -1;
        for (int k = 0; k < dang_phat.size(); k++) {
            if (dang_phat.get(k).ten.equals(ten)) {
                cung++;
                if (cu_nhat < 0) cu_nhat = k;
            }
        }
        if (cung >= toi_da_mot_tieng) {
            dang_phat.remove(cu_nhat);
        } else if (dang_phat.size() >= toi_da_tieng) {
            dang_phat.remove(0);
        }
        dang_phat.add(new tieng(ten, d));
    }

    public static synchronized void dat_am_luong(int phan_tram) {
        am_luong = Math.max(0, Math.min(100, phan_tram));
    }

    public static synchronized void nhac(String ten) {
        if (nhac_chinh != null && nhac_chinh.ten.equals(ten)) {
            if (nhac_tam || nhac_chinh.dich < 1f) {
                nhac_tam = false;
                nhac_chinh.doi_muc(1f, tam_nhac_ms);
            }
            return;
        }
        if (nhac_chinh != null) {
            if (nhac_tam) {
                nhac_chinh.muc = 0f;
            }
            nhac_chinh.doi_muc(0f, chuyen_nhac_ms);
            nhac_tat_dan.add(nhac_chinh);
        }
        nhac_tam = false;
        nhac_chinh = new ban_nhac(ten);
        nhac_chinh.doi_muc(1f, nhac_tat_dan.isEmpty() ? tam_nhac_ms : chuyen_nhac_ms);
    }

    public static synchronized void tam_nhac() {
        if (nhac_chinh != null) {
            nhac_tam = true;
            nhac_chinh.doi_muc(0f, tam_nhac_ms);
        }
    }

    public static synchronized void tiep_nhac() {
        if (nhac_chinh != null && nhac_tam) {
            nhac(nhac_chinh.ten);
        }
    }

    public static synchronized void dung_nhac() {
        if (nhac_chinh != null) {
            if (!nhac_tam) {
                nhac_chinh.doi_muc(0f, dung_nhac_ms);
                nhac_tat_dan.add(nhac_chinh);
            }
            nhac_chinh = null;
        }
        nhac_tam = false;
    }

    public static synchronized void dat_am_luong_nhac(int phan_tram) {
        am_luong_nhac = Math.max(0, Math.min(100, phan_tram));
    }

    public static synchronized void dat_tat_tieng(boolean tat) {
        tat_tieng = tat;
    }

    public static boolean dang_tat_tieng() {
        return tat_tieng;
    }
}