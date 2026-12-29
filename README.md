# Tetris – Nhóm 16

Game xếp khối trên máy tính, viết bằng **Java Swing** (NetBeans GUI Builder, Maven). Game chơi hoàn toàn bằng bàn phím, giao diện vẽ bằng code (không dùng ảnh). Điểm và cài đặt được lưu vào **SQL Server**.

## Mục lục

1. [Tính năng](#tính-năng)
2. [Yêu cầu](#yêu-cầu)
3. [Điều khiển](#điều-khiển)
4. [Lưu dữ liệu](#lưu-dữ-liệu)
5. [Cấu trúc project](#cấu-trúc-project)
6. [Kiểm thử](#kiểm-thử)
7. [Tài nguyên và giấy phép](#tài-nguyên-và-giấy-phép)
8. [Nhật ký thay đổi](#nhật-ký-thay-đổi)

## Tính năng

**Lối chơi**
- Bàn 10 × 20, túi 7 khối, xoay theo SRS có đá tường, giữ khối (mỗi khối một lần), xem trước 3 khối, bóng khối.
- Lock delay 500 ms, đặt lại tối đa 15 lần khi di chuyển hoặc xoay.
- Thua khi khối mới không có chỗ xuất hiện, hoặc khi khối bị khóa còn ô nằm phía trên mép bàn.

**Tính điểm**

| Hành động | Điểm |
|---|---|
| Xóa 1 / 2 / 3 / 4 hàng | 100 / 300 / 500 / 800 × level |
| Tetris liền nhau (back-to-back) | × 1,5 |
| Combo | 50 × số combo × level |
| Rơi nhanh / thả thẳng | 1 / 2 điểm mỗi ô |

Cứ 10 hàng lên 1 level. Tốc độ rơi bắt đầu từ 800 ms, mỗi level nhanh hơn 70 ms, nhanh nhất 100 ms.

**Độ khó:** Dễ bắt đầu ở level 1, Thường ở level 3, Khó ở level 6.

**Giao diện và âm thanh**
- 6 màn hình: Menu, Chơi, Bảng xếp hạng, Hướng dẫn, Cài đặt, Thiết lập bàn phím.
- 5 hộp thoại: Tạm dừng, Xác nhận về menu, Game Over, Thoát game, Xóa bảng xếp hạng.
- 26 tiếng hiệu ứng và 5 bản nhạc nền. Nhạc đổi theo màn và theo level, có crossfade. Phím **N** tắt/mở tiếng ở mọi màn.

**Cài đặt**

| Mục | Giá trị | Mặc định |
|---|---|---|
| Nhạc nền, hiệu ứng | 0–100 | 70, 80 |
| Độ khó | Dễ, Thường, Khó | Thường |
| DAS | 100–300 ms | 170 ms |
| ARR | 0–100 ms | 50 ms |
| Bóng khối, lưới | Bật / tắt | Bật |
| Toàn màn hình, giảm chuyển động, chế độ mù màu | Bật / tắt | Tắt |
| Thiết lập bàn phím | 7 thao tác, mỗi thao tác 2 phím | Xem [Điều khiển](#điều-khiển) |

## Yêu cầu

| Thành phần | Phiên bản |
|---|---|
| JDK | 17 trở lên |
| NetBeans | Apache NetBeans (project làm trên bản 31) |
| SQL Server | 2016 SP1 trở lên, vì script dùng `create or alter` (có thể chạy bằng Docker) |
| Thư viện | `mssql-jdbc` 12.8.1, Maven tự tải theo `pom.xml` |

## Điều khiển

| Màn | Phím |
|---|---|
| Menu | `↑` `↓` / `W` `S` chọn · `ENTER` mở · `H` Bảng xếp hạng · `F1` Hướng dẫn · `O` Cài đặt · `ESC` Thoát |
| Chơi | `←` `→` / `A` `D` dịch · `↑` / `X` xoay phải · `Z` / `CTRL` xoay trái · `↓` / `S` rơi nhanh · `SPACE` / `W` thả thẳng · `C` / `SHIFT` giữ khối · `ESC` / `P` tạm dừng |
| Tạm dừng | `↑` `↓` / `W` `S` chọn · `ESC` tiếp tục · `R` chơi lại · `O` cài đặt · `M` về menu |
| Game Over | `↑` `↓` chọn · `ENTER` thực hiện · gõ tên khi lọt top 10 · `R` chơi lại (khi không có ô nhập tên) · `ESC` về menu |
| Cài đặt | `↑` `↓` / `W` `S` chọn dòng · `←` `→` / `A` `D` đổi giá trị · `ENTER` lưu · `ESC` hủy · `R` mặc định |
| Thiết lập bàn phím | `↑` `↓` `←` `→` / `W` `A` `S` `D` chọn ô · `ENTER` gán phím mới · `DELETE` xóa · `R` mặc định · `ESC` quay lại |
| Bảng xếp hạng | `ENTER` chơi mới · `DELETE` xóa bảng · `ESC` về menu |

Các phím trong lúc chơi đổi được ở màn Thiết lập bàn phím. Các phím `ESC`, `ENTER`, `P`, `F1`, `N` được giữ riêng, không gán được.

## Lưu dữ liệu

**Điểm (M06)**
1. Khi Game Over, ván được ghi ngay vào bảng `game` bằng `sp_save_game`, chạy ở luồng nền.
2. Nếu điểm lọt top 10, người chơi nhập tên rồi chọn **Lưu điểm**. Lúc này `sp_save_score` gắn tên vào ván và trả về hạng.
3. Nếu bước 1 lỗi (mất kết nối), bước 2 ghi cả ván và tên trong một giao dịch. Lỗi ở bất kỳ bước nào thì dữ liệu được hoàn tác.

**Cài đặt (M07)**
- Bấm `ENTER` ở màn Cài đặt sẽ lưu vào bảng `setting` bằng `sp_save_setting`, đồng thời ghi tệp dự phòng `settings.properties`:
  - macOS, Linux: `~/.config/TetrisNhom16`
  - Windows: `%LOCALAPPDATA%\TetrisNhom16`
- Khi mở game, cài đặt trong tệp được nạp ngay. Sau đó game đọc bảng `setting` ở luồng nền và dùng bản nào mới hơn.
- Bảng `setting` không phân biệt người chơi. Nếu cả nhóm dùng chung một SQL Server qua LAN, cài đặt lưu sau cùng sẽ áp dụng cho mọi máy.

**Khi không có SQL Server**
- Game vẫn chơi được. Điểm không được lưu, cài đặt chỉ lưu vào tệp.
- Bảng xếp hạng và hộp Game Over báo *Chưa kết nối được SQL Server*; Game Over không mời nhập tên.
- Cứ sau 15 giây, game tự thử kết nối lại.

## Cấu trúc project

```
tetris/
├── db.properties.example          mẫu cấu hình kết nối
├── font-cai-dat/                  font cài vào máy cho NetBeans
├── pom.xml
└── src/
    ├── main/java/tetris/
    │   ├── app.java               cửa sổ chính, chứa 6 màn
    │   ├── controller/            nối giao diện với luật chơi
    │   ├── core/
    │   │   ├── model/             matrix, score, setting, keymap
    │   │   └── rule/              loop, va_cham
    │   ├── infrastructure/
    │   │   ├── audio/             sound
    │   │   └── persistence/       db, result, setting_store, setting_file
    │   └── ui/                    animation, component, dialog, screen, theme
    ├── main/resources/            db (tetris.sql), fonts, music, sfx
    └── test/java/tetris/          test.java và các bài kiểm tra tự động
```

**Các module**

| Module | Nội dung | Tệp chính |
|---|---|---|
| M01 | Menu, Hướng dẫn | `ctrl_menu`, `ctrl_help`, `ui/screen/menu`, `ui/screen/help` |
| M02 | Bàn chơi: lưới, túi 7 khối, va chạm, xóa hàng, giữ khối, bóng khối | `core/model/matrix`, `core/rule/va_cham`, `ui/component/board` |
| M03 | Điều khiển: phím, DAS, ARR, lock delay, đá tường SRS, đổi phím | `controller/controller`, `ctrl_controls`, `core/model/keymap` |
| M04 | Vòng đời ván: đếm ngược, tạm dừng, Game Over, các hộp thoại | `core/rule/loop`, `ctrl_game`, `ui/screen/game` |
| M05 | Tính điểm, combo, level, tốc độ rơi | `core/model/score` |
| M06 | Lưu điểm, bảng xếp hạng | `ctrl_score`, `ctrl_leaderboard`, `persistence/db`, `persistence/result` |
| M07 | Cài đặt và lưu cài đặt | `ctrl_settings`, `core/model/setting`, `persistence/setting_store`, `persistence/setting_file` |
| M08 | Âm thanh, nhạc nền | `infrastructure/audio/sound` |

`ctrl_app` là controller gốc. Nó tạo controller cho từng màn, gắn `matrix` (M02) và `score` (M05) vào `loop` (M04), nạp và áp dụng cài đặt, và chuyển màn.

## Kiểm thử

Trong NetBeans, chuột phải vào tệp trong **Test Packages** rồi chọn **Run File**.

| Tệp | Nội dung kiểm tra |
|---|---|
| `core/model/matrix_test.java` | M02: sinh khối, va chạm, xóa hàng, giữ khối, bóng khối |
| `core/model/score_test.java` | M05: điểm, combo, back-to-back, level, tốc độ |
| `setting_test.java` | M07: ghi và đọc tệp cài đặt, chặn giá trị hỏng |
| `save_test.java` | M06: từ chối tên sai. Thêm một tham số để thử ghi vào cơ sở dữ liệu `tetris_test_*` |
| `play_test.java` | Cả game: vào ván, chơi tới Game Over, lưu điểm, giữ cài đặt cho lần mở sau |
| `test.java` | Chạy thử giao diện qua mọi màn với dữ liệu mẫu |

## Tài nguyên và giấy phép

| Loại | Nguồn | Giấy phép | Chi tiết |
|---|---|---|---|
| Hiệu ứng âm thanh | 512 Sound Effects (8-bit style), Juhani Junkala | CC0 1.0 | `src/main/resources/sfx/NGUON-VA-GIAY-PHEP.txt` |
| Nhạc nền | Byte Lanterns Chiptune Loops, Sheetwise Studio | CC0 1.0 | `src/main/resources/music/README.md` |
| Font | Be Vietnam Pro, Chakra Petch | SIL Open Font License 1.1 | `src/main/resources/fonts` |

## Nhật ký thay đổi

### 28/12/2026: Hoàn thiện M02, M05, M06, M07

<details>
<summary><b>1. Phím WASD và phím tắt Cài đặt</b></summary>

| Thành phần | Trước | Sau | Lý do |
|---|---|---|---|
| Menu, hộp Thoát | `↑` `↓` | Thêm `W` `S` | Người quen đặt tay trái trên WASD không phải đổi tay |
| Cài đặt | `↑` `↓` chọn dòng, `←` `→` đổi giá trị | Thêm `W` `S`, `A` `D` | Như trên |
| Thiết lập bàn phím | `↑` `↓` `←` `→` | Thêm `W` `A` `S` `D` | Như trên |
| Bảng xếp hạng (hộp hỏi xóa) | `↑` `↓` | Thêm `W` `S` | Như trên |
| Tạm dừng, Xác nhận, Game Over | `↑` `↓` | Thêm `W` `S`. Khi đang gõ tên ở Game Over, `W` `S` vẫn là chữ | Như trên, không làm hỏng ô nhập tên |
| Phím tắt Cài đặt (Menu, Tạm dừng) | `S` | `O` (Options) | `S` đã thành phím đi xuống |
| `ui/theme/theme.java` | Chỉ có `phim(...)` | Thêm `phim_huong(...)`: gán phím mũi tên và phím WASD tương ứng trong một lần gọi | Không phải gán lặp mỗi phím hai lần ở 5 controller |
| `controller/ctrl_game.java` | Hai đoạn xử lý riêng cho `UP` và `DOWN` | Gộp vào `chon_trong_hop(...)`, thêm `W` `S` `O` vào `phim_man_xu_ly` | Trong hộp thoại, `W` `S` dùng để chọn; ngoài hộp thoại vẫn là thả thẳng và rơi nhanh |

</details>

<details>
<summary><b>2. Gắn các module vào game</b></summary>

| Thành phần | Trước | Sau | Lý do |
|---|---|---|---|
| Gắn `matrix`, `score` vào `loop` | Trong hàm khởi tạo `ctrl_settings` | Trong hàm khởi tạo `ctrl_app` | `ctrl_settings` chỉ lo màn Cài đặt; ghép module là việc của controller gốc |
| Vẽ lại bóng khối khi đổi cài đặt | `ctrl_settings.dong_sau()` | `ctrl_app.ap_dung_cai_dat()` | Áp dụng mọi cài đặt ở một chỗ |
| Nạp cài đặt khi mở game | Hàm khởi tạo `ctrl_settings` | Hàm khởi tạo `ctrl_app` | Cài đặt phải có trước khi tạo các màn |

</details>

<details>
<summary><b>3. Lưu điểm (M06)</b></summary>

| Thành phần | Trước | Sau | Lý do |
|---|---|---|---|
| `ENTER` ở Game Over | `ctrl_luu_diem` lấy hành động `ENTER` của `ctrl_game` rồi thay bằng hành động của mình | `ctrl_game.chon_muc()` gọi thẳng `ctrl_score.luu(ten)` | Phím của màn chơi nằm ở một chỗ, dễ đọc, dễ sửa |
| Thời điểm ghi ván | Chỉ ghi khi chọn Lưu điểm; ván ngoài top 10 không được ghi | Ghi ván lúc Game Over (`sp_save_game`); Lưu điểm chỉ gắn tên (`sp_save_score`) | Đúng thiết kế trong `tetris.sql`: mọi ván đều có trong thống kê |
| Độ khó ghi vào cơ sở dữ liệu | Suy ngược từ level bắt đầu (3 → Thường, 6 → Khó) | Lấy từ `loop.do_kho()` (hàm mới) | Không ghi sai khi sau này đổi level bắt đầu |
| `persistence/db.java` | Một hàm `luu_diem(...)` | `luu_van`, `luu_ten`, `luu_diem`; tách thêm `ten_hop_le`, `mo_de_ghi`, `da_ghi_duoc` | Ghi được theo hai bước, không lặp code |

</details>

<details>
<summary><b>4. Lưu cài đặt (M07)</b></summary>

| Thành phần | Trước | Sau | Lý do |
|---|---|---|---|
| Nơi lưu | Chỉ tệp `settings.properties`; bảng `setting` và `sp_save_setting` không được dùng | SQL Server (`sp_save_setting`), kèm tệp dự phòng | Đúng thiết kế cơ sở dữ liệu; máy không có SQL Server vẫn giữ được cài đặt |
| Nạp khi mở game | Đọc tệp | Đọc tệp ngay, đọc SQL Server ở luồng nền, dùng bản mới hơn | Mở game không bị chờ 5 giây khi SQL Server chưa bật |
| `persistence/setting_store.java` | Không có | Tệp mới: `nap_tep`, `nap_db`, `luu` | Gom việc chọn nơi lưu vào một lớp |
| `persistence/db.java` | Không đọc, không ghi cài đặt | Thêm `doc_cai_dat`, `ghi_cai_dat` | Phục vụ mục trên |
| `persistence/setting_file.java` | Không biết tệp được sửa lúc nào | Thêm `luc_sua()` | So sánh tệp với bản trong SQL Server |
| `tetris.sql`: cột `setting.value`, tham số `@value` | `nvarchar(50)` | `nvarchar(500)`, kèm `alter table` cho cơ sở dữ liệu đã tạo trước đó | Chuỗi bảng phím mặc định đã dài 106 ký tự, nên `sp_save_setting` báo lỗi cắt chuỗi ngay lần lưu đầu. Nếu gán phím có tên dài nhất, chuỗi dài tới 417 ký tự |

</details>

<details>
<summary><b>5. Sửa lỗi</b></summary>

| Thành phần | Trước | Sau | Lý do |
|---|---|---|---|
| `loop.giu()` | Giữ khối mà khối mới không có chỗ thì ván bị treo: không có khối, không Game Over | Kết thúc ván | Tránh treo game |
| `score.java` | Khi đổi tên hằng số sang chữ thường, hằng `diem_combo` trùng tên biến cục bộ | Đổi hằng thành `diem_moi_combo` | Tránh điểm combo luôn bằng 0 |
| `db.properties.example` | `dang_nhap_windows`, `tai_khoan`, `mat_khau` xuất hiện 2 lần; dòng sau (`sa`, mật khẩu trống) đè lên `nhom16`; `may_chu=<IP>` | Mỗi khóa một dòng, `localhost`, tài khoản `nhom16` | Sao chép mẫu là kết nối được ngay |
| Bảng xếp hạng khi mất kết nối | Hiện "Chưa có điểm nào" | Hiện "Chưa kết nối được SQL Server, kiểm tra db.properties" | Người chơi không tưởng nhầm là bảng bị xóa |
| `db.dung_db()` | Lỗi kết nối một lần thì không đọc cơ sở dữ liệu cho đến hết phiên | Tự thử lại sau 15 giây | Bật SQL Server sau khi mở game vẫn dùng được |
| Game Over khi mất kết nối | Coi như bảng xếp hạng trống: ván nào cũng hiện "KỶ LỤC MỚI · HẠNG 1" và mời nhập tên, rồi báo lỗi khi lưu | Hiện "Chưa kết nối được SQL Server, ván này không được lưu", chỉ còn Chơi lại và Về menu (`db.diem_top()` trả `null` khi mất kết nối, thêm `game_over_dialog.bao_khong_luu()`) | Không hứa lưu điểm khi biết chắc không lưu được |

</details>

<details>
<summary><b>6. Đặt tên, ghi chú, dọn code</b></summary>

Tên tệp đổi sang tiếng Anh ngắn theo quy tắc của nhóm. Tên lớp đổi theo tên tệp.

| Trước | Sau |
|---|---|
| `core/model/ban_choi.java` | `core/model/matrix.java` |
| `core/model/bang_diem.java` | `core/model/score.java` |
| `controller/ctrl_luu_diem.java` | `controller/ctrl_score.java` |
| `persistence/ket_qua_van.java` | `persistence/result.java` |
| `persistence/tep_cai_dat.java` | `persistence/setting_file.java` |
| `core/model/ban_choi_test.java` | `core/model/matrix_test.java` |
| `core/model/bang_diem_test.java` | `core/model/score_test.java` |
| `kiem_tra_cai_dat.java` | `setting_test.java` |
| `kiem_tra_luu_diem.java` | `save_test.java` |
| `kiem_tra_van_choi.java` | `play_test.java` |

`matrix` là tên chuẩn của bàn chơi trong luật Tetris. Tên này cũng không trùng với `ui/component/board` (lớp vẽ) và `loop.ban_choi` (interface).

| Thành phần | Trước | Sau |
|---|---|---|
| Hằng số trong `score.java` | Viết hoa (`DIEM_XOA_HANG`, `HANG_MOI_LEVEL`…) | Chữ thường (`diem_xoa_hang`, `hang_moi_level`…) |
| Comment thừa | 3 dòng trong `ctrl_settings`, `ctrl_luu_diem`, `save_test` | Bỏ |
| Ghi chú đầu tệp | Thiếu ở `result`, `setting_file`, `ctrl_app` và 4 tệp kiểm tra | Bổ sung. Ghi chú của `score` ghi đủ công thức tính điểm |
| Code không dùng | 2 hàm khởi tạo của `matrix`; `leaderboard.danh_dau_moi`, `board.dat_o`, `effects.tuyen_tinh`, `keymap.tat_ca`; `import tetris.app` ở 4 hộp thoại | Xóa |

</details>
