package tetris.controller;

import tetris.app;
import tetris.infrastructure.audio.sound;
import tetris.ui.screen.help;
import tetris.ui.theme.theme;

/**
 * M01: ESC hoặc Backspace quay lại màn trước.
 */
public class ctrl_help {
    private final help man;

    public ctrl_help(help man, ctrl_app dk) {
        this.man = man;
        theme.phim(man, "ESCAPE", () -> ve(dk));
        theme.phim(man, "BACK_SPACE", () -> ve(dk));
        for (String k : new String[]{"UP", "DOWN", "LEFT", "RIGHT", "Z", "SPACE", "C", "P"}) {
            theme.phim(man, k, () -> { });
        }
    }

    private static void ve(ctrl_app dk) {
        sound.phat("menu_back");
        dk.mo_man(app.man_menu);
    }

    public void khi_mo() {
        man.khi_hien();
    }
}
