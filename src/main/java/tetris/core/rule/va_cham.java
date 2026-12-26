package tetris.core.rule;

/**
 * M02/M03 - Luật va chạm trên lưới (ô trống là '.').
 * dat_duoc: khối có đặt được ở vị trí x, y không. cham_day: khối có chạm đáy không.
 * y_tha_thang: hàng thấp nhất khối rơi tới (dùng cho SPACE và bóng khối).
 */
public final class va_cham {
    private va_cham() {
    }

    public static boolean dat_duoc(char[][] luoi, int[][] o_khoi, int x, int y) {
        int so_hang = luoi.length, so_cot = luoi[0].length;
        for (int[] o : o_khoi) {
            int c = x + o[0], r = y + o[1];
            if (c < 0 || c >= so_cot || r >= so_hang) {
                return false;
            }
            if (r >= 0 && luoi[r][c] != '.') {
                return false;
            }
        }
        return true;
    }

    public static boolean cham_day(char[][] luoi, int[][] o_khoi, int x, int y) {
        return !dat_duoc(luoi, o_khoi, x, y + 1);
    }

    public static int y_tha_thang(char[][] luoi, int[][] o_khoi, int x, int y) {
        int yy = y;
        while (dat_duoc(luoi, o_khoi, x, yy + 1)) {
            yy++;
        }
        return yy;
    }
}
