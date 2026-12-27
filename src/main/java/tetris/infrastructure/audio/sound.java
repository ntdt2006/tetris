package tetris.infrastructure.audio;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/**
 * M08 - Hiệu ứng âm thanh, nạp từ thư mục resources/sfx (/sfx/*.wav trên classpath).
 * nap(): nạp sẵn mọi tiếng trong ten_tieng khi mở game. phat(ten): phát một tiếng theo tên file.
 * Tiếng hay lặp nhanh (trong tieng_lap) có 3 bản để phát chồng nhau, tiếng khác có 1 bản.
 * dat_am_luong(0-100): âm lượng lấy từ mục Hiệu ứng trong Cài đặt.
 * Máy không có thiết bị âm thanh thì game vẫn chạy bình thường, chỉ không có tiếng.
 * Danh sách tiếng và nguồn gốc: resources/sfx/NGUON-VA-GIAY-PHEP.txt
 */
public final class sound {
    public static final String[] ten_tieng = {
        "move", "rotate", "hard_drop", "lock", "hold", "line_clear", "tetris", "level_up", "game_over",
        "countdown", "go", "pause", "resume", "new_record", "save_score",
        "menu_move", "menu_select", "menu_back", "dialog_open",
        "value_change", "value_limit", "reset", "type", "type_delete", "error", "clear_board"
    };
    private static final java.util.Set<String> tieng_lap = java.util.Set.of(
            "move", "rotate", "hard_drop", "lock", "menu_move", "value_change", "type", "type_delete");

    private static final Map<String, Clip[]> kho = new HashMap<>();
    private static final Map<String, Integer> luot = new HashMap<>();
    private static volatile int am_luong = 80;
    private static volatile boolean da_nap;

    private sound() {
    }

    public static void nap() {
        synchronized (sound.class) {
            if (da_nap) {
                return;
            }
            da_nap = true;
        }
        Map<String, Clip[]> moi = new HashMap<>();
        for (String ten : ten_tieng) {
            try {
                Clip[] ds = new Clip[tieng_lap.contains(ten) ? 3 : 1];
                for (int i = 0; i < ds.length; i++) {
                    ds[i] = mo(ten);
                }
                moi.put(ten, ds);
            } catch (Exception e) {
                System.err.println("[ÂM THANH] Không nạp được " + ten + ".wav: " + e.getMessage());
            }
        }
        synchronized (sound.class) {
            kho.putAll(moi);
            for (String ten : moi.keySet()) {
                luot.put(ten, 0);
            }
            dat_am_luong(am_luong);
        }
    }

    private static Clip mo(String ten) throws Exception {
        InputStream in = sound.class.getResourceAsStream("/sfx/" + ten + ".wav");
        if (in == null) {
            throw new IllegalStateException("không tìm thấy /sfx/" + ten + ".wav");
        }
        try (AudioInputStream a = AudioSystem.getAudioInputStream(new BufferedInputStream(in))) {
            Clip c = AudioSystem.getClip();
            c.open(a);
            return c;
        }
    }

    public static synchronized void phat(String ten) {
        if (am_luong <= 0) {
            return;
        }
        Clip[] ds = kho.get(ten);
        if (ds == null) {
            return;
        }
        int i = luot.get(ten);
        luot.put(ten, (i + 1) % ds.length);
        Clip c = ds[i];
        c.stop();
        c.setFramePosition(0);
        c.start();
    }

    public static synchronized void dat_am_luong(int phan_tram) {
        am_luong = Math.max(0, Math.min(100, phan_tram));
        for (Clip[] ds : kho.values()) {
            for (Clip c : ds) {
                dat_do_lon(c, am_luong);
            }
        }
    }

    private static void dat_do_lon(Clip c, int phan_tram) {
        if (!c.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl g = (FloatControl) c.getControl(FloatControl.Type.MASTER_GAIN);
        float db = phan_tram <= 0 ? g.getMinimum() : (float) (20 * Math.log10(phan_tram / 100.0));
        g.setValue(Math.max(g.getMinimum(), Math.min(g.getMaximum(), db)));
    }
}
