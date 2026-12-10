# Hướng dẫn dùng chung Supabase cho Nhóm 9 (FoodGo)

Tài liệu này dùng chung cho cả 3 thành viên (**Nhớ** – Khách hàng & Admin, **Mến** – Chủ quán & Đăng nhập chung, **Duyên** – Tài xế) để nối vào **1 Database Supabase duy nhất** mà không xung đột code.

---

## 1. Cài đặt 1 lần duy nhất trên Supabase Dashboard

1. Vào [Supabase Dashboard](https://supabase.com/dashboard) → chọn project FoodGo chung của nhóm.
2. Mở **SQL Editor** → tạo query mới → copy toàn bộ file `docs/supabase/schema.sql` → bấm **Run**.
3. Tạo query mới → copy toàn bộ file `docs/supabase/seed_data.sql` → bấm **Run** để nạp sẵn tài khoản mẫu 4 vai trò, quán ăn, món ăn và 3 đơn chờ tài xế (`FG2001`, `FG2002`, `FG2003`).
   - *Mẹo test:* Sau khi Tài xế giao xong 3 đơn test, muốn có đơn mới để test lại chỉ cần chạy lại mục 6 trong `seed_data.sql` (hoặc đặt đơn thật từ máy Khách hàng → Chủ quán xác nhận!).

---

## 2. Cấu hình trên máy của từng thành viên (2 phút)

Mở file `local.properties` ở thư mục gốc project (file này **không commit lên Git**) và thêm 2 dòng:

```properties
SUPABASE_URL=https://<project-ref>.supabase.co
SUPABASE_PUBLISHABLE_KEY=sb_publishable_...
```

Sau đó bấm **Sync Project with Gradle Files** trong Android Studio. Trong Kotlin gọi client chung:

```kotlin
val supabase = com.ute.foodgo.common.SupabaseClient.client
```

---

## 3. Tài khoản mẫu dùng chung khi test & demo

| Vai trò (`vai_tro`) | ID (`tai_khoan.id`) | Email | Mật khẩu | Ghi chú |
| --- | --- | --- | --- | --- |
| `ADMIN` | `ad_01` | `admin@foodgo.vn` | `123456` | Quản trị viên Nhớ |
| `CHU_QUAN` | `cq_01` | `chuquan@foodgo.vn` | `123456` | Chủ quán Mến (sở hữu `quan_01`, `quan_02`) |
| `KHACH_HANG` | `kh_01` | `khach1@foodgo.vn` | `123456` | Võ Thị Lan (150 điểm Eco) |
| `KHACH_HANG` | `kh_02` | `khach2@foodgo.vn` | `123456` | Nguyễn Văn Minh (80 điểm Eco) |
| `TAI_XE` | `tx_01` | `taixe@foodgo.vn` | `123456` | Tài xế Hùng (Honda Wave Alpha `43A-123.45`) |

---

## 4. Vòng đời trạng thái đơn hàng (`don_hang.trang_thai`)

Cả 3 bạn **bắt buộc dùng đúng các chuỗi trạng thái sau** để 4 actor tự ăn khớp khi chạy End-to-End:

1. **`CHO_XAC_NHAN`**: Khách hàng (Nhớ) vừa bấm Đặt hàng (`insert` vào `don_hang` + `chi_tiet_don_hang`).
2. **`DANG_CHUAN_BI`**: Chủ quán (Mến) bấm Nhận đơn.
3. **`CHO_TAI_XE`**: Chủ quán (Mến) bấm Sẵn sàng / Tìm tài xế → **Đơn tự động xuất hiện trên màn Trang chủ Tài xế** (và màn Điều phối của Admin).
   - *Admin điều phối gán tay (tùy chọn):* Admin chỉ cần `update don_hang set tai_xe_id = 'tx_01' where id = '...' and trang_thai = 'CHO_TAI_XE'`. Khi đó đơn sẽ gắn nhãn ưu tiên trên máy Tài xế `tx_01`.
4. **`DA_NHAN_CHUYEN`**: Tài xế (Duyên) gọi RPC `tai_xe_nhan_chuyen` → tự tạo bản ghi `chuyen_giao`, khóa đơn chống nhận trùng.
5. **`DANG_LAY_HANG`**: Tài xế bấm "Đã đến quán".
6. **`DANG_GIAO`**: Tài xế kiểm tra đủ hàng và bấm "Đã lấy hàng".
7. **`HOAN_THANH`**: Tài xế gọi RPC `tai_xe_giao_don` → hoàn tất đơn, ghi nhận thu nhập tài xế, tự động cộng `+50` điểm Eco vào `tai_khoan.diem_eco` của khách nếu `khong_lay_nhua = true`, và gửi thông báo cho khách.
8. **`DA_HUY`**: Khách hàng hoặc Chủ quán hủy đơn (lưu lý do vào `ly_do_huy`).

---

## 5. Quy ước phiên đăng nhập dùng chung

- Khi đăng nhập thành công (`DangNhapActivity` của Mến), lưu `tai_khoan.id` vào:
  - `SharedPreferences` tên: `"foodgo_phien"`
  - Key: `"tai_khoan_id"`
- Module Tài xế đã tự động đọc đúng key `"tai_khoan_id"` này (và fallback sang `"tx_01"` khi chạy độc lập trên nhánh `android_app_duyen`).
- Khi Admin xem bản đồ tài xế (`TaiXeBanDoActivity`), chỉ cần đọc các cột `vi_do`, `kinh_do`, `dang_truc_tuyen`, `cap_nhat_vi_tri_luc` trong bảng `tai_khoan` (được app Tài xế tự động cập nhật bằng GPS thật!).
