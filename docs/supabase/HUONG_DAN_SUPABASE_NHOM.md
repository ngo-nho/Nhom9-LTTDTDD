# Hướng dẫn dùng chung Supabase cho Nhóm 9 (FoodGo)

Bộ CSDL [schema.sql](./schema.sql) và [seed_data.sql](./seed_data.sql) đã được **đối chiếu trực tiếp với toàn bộ code UI trên cả 3 nhánh cá nhân**:
- `android_app_nho`: Khách hàng (13 màn) + Admin (4 màn)
- `android_app_men`: Đăng nhập / Đăng ký chung + Chủ quán (7 màn)
- `android_app_duyen`: Tài xế (8 màn + OpenStreetMap & GPS thật)

---

## 1. Cài đặt 1 lần duy nhất trên Supabase Dashboard

1. Vào **Supabase Dashboard → SQL Editor** → copy toàn bộ [schema.sql](./schema.sql) → bấm **Run**.
2. Tạo tab SQL mới → copy toàn bộ [seed_data.sql](./seed_data.sql) → bấm **Run**.
3. Dán 2 dòng `SUPABASE_URL` và `SUPABASE_PUBLISHABLE_KEY` vào `local.properties` trên máy từng thành viên (không commit lên Git) rồi **Sync Gradle**.

---

## 2. Bản đồ đối chiếu 11 bảng với 4 Actor

| Bảng | Actor sử dụng chính | Các cột quan trọng đã đối chiếu từ UI 3 nhánh |
| --- | --- | --- |
| `tai_khoan` | Cả 4 actor | `email` (nullable cho Khách đăng ký bằng SĐT), `so_dien_thoai`, `vai_tro` (`KHACH_HANG`/`CHU_QUAN`/`TAI_XE`/`ADMIN`), `trang_thai` (`HOAT_DONG`/`BI_KHOA`/`CHO_DUYET`), `dia_chi`, `diem_eco`, `dang_truc_tuyen`, `trang_thai_hoat_dong` (`OFFLINE`/`ONLINE`/`DANG_LAY_HANG`/`DANG_GIAO`), `vi_do`, `kinh_do`, `loai_phuong_tien`, `hang_xe`, `dong_xe`, `bien_so` |
| `quan_an` | Chủ quán, Khách, Admin, Tài xế | `ten_quan`, `dia_chi`, `so_dien_thoai`, `gio_mo`, `gio_dong`, `phi_giao_hang`, `vi_do`, `kinh_do`, `danh_gia`, `so_luot_danh_gia`, `ho_tro_don_xanh`, `dang_mo_cua`, `trang_thai` |
| `mon_an` | Chủ quán, Khách | `quan_id`, `ten_mon`, `gia`, `danh_muc`, `mo_ta`, `anh_url`, `con_mon` |
| `gio_hang` | Khách hàng | `khach_hang_id`, `quan_id`, `mon_an_id`, `ten_mon`, `don_gia`, `so_luong`, `ghi_chu` |
| `uu_dai_eco` | Khách hàng | `tieu_de`, `diem_can_doi` (50 / 100 điểm), `giam_gia`, `don_toi_thieu`, `con_hieu_luc` |
| `voucher_khach_hang` | Khách hàng | `ma_voucher` (`ECO...`), `tieu_de`, `giam_gia`, `don_toi_thieu`, `da_su_dung`, `don_hang_id` |
| `chuyen_giao` | Tài xế, Admin | `ma_hien_thi`, `tai_xe_id`, `quan_id`, `la_chuyen_ghep`, `duoc_admin_dieu_phoi`, `buoc_giao`, `tong_thu_nhap_tai_xe`, `tong_tien_thu_ho` |
| `don_hang` | Cả 4 actor | `phuong_thuc_giao` (`HOA_TOC` / `TIET_KIEM_GHEP`), `phuong_thuc_thanh_toan`, `giam_gia`, `khong_lay_nhua`, `diem_eco_cong`, `trang_thai`, `ly_do_huy`, `nguoi_huy` (`KHACH_HANG`/`CHU_QUAN`/`ADMIN`), `chi_tiet_mon_tom_tat` |
| `chi_tiet_don_hang` | Khách, Chủ quán | `don_hang_id`, `mon_an_id`, `ten_mon`, `so_luong`, `don_gia`, `ghi_chu` |
| `bao_cao_su_co` | Tài xế, Admin | `chuyen_giao_id`, `tai_xe_id`, `pham_vi`, `cac_don_anh_huong`, `buoc_giao`, `ly_do`, `ghi_chu`, `trang_thai` |
| `thong_bao` | Cả 4 actor | `tai_khoan_id`, `loai` (`DE_NGHI`/`DANG_GIAO`/`HOAN_THANH`/`HUY`/`UU_DAI`/`HE_THONG`), `tieu_de`, `noi_dung`, `ma_dich`, `da_doc` |

---

## 3. Tài khoản mẫu có sẵn (Mật khẩu chung: `123456`)

| Vai trò | ID | SĐT | Email | Trạng thái |
| --- | --- | --- | --- | --- |
| `ADMIN` | `ad_01` | `0901000001` | `admin@foodgo.vn` | `HOAT_DONG` |
| `CHU_QUAN` | `cq_01` | `0902000002` | `chuquan@foodgo.vn` | `HOAT_DONG` (chủ `quan_01`, `quan_02`) |
| `CHU_QUAN` | `cq_02` | `0905222333` | `lequang@foodgo.vn` | `CHO_DUYET` (cho Admin test duyệt) |
| `KHACH_HANG` | `kh_01` | `0903555777` | `khach1@foodgo.vn` | `HOAT_DONG` (120 điểm Eco) |
| `KHACH_HANG` | `kh_02` | `0903555778` | `khach2@foodgo.vn` | `HOAT_DONG` (80 điểm Eco) |
| `TAI_XE` | `tx_01` | `0912000111` | `taixe@foodgo.vn` | `HOAT_DONG` (`ONLINE`, `43A-123.45`) |
| `TAI_XE` | `tx_02` | `0905333444` | `phamtam@foodgo.vn` | `BI_KHOA` (cho Admin test mở khóa) |

---

## 4. Quy ước bắt buộc để không xung đột khi code song song

1. **Vòng đời `don_hang.trang_thai` (giữ đúng 8 chuỗi):**
   `CHO_XAC_NHAN` → `DANG_CHUAN_BI` → `CHO_TAI_XE` → `DA_NHAN_CHUYEN` → `DANG_LAY_HANG` → `DANG_GIAO` → `HOAN_THANH` (hoặc `DA_HUY`).
2. **Phiên đăng nhập chung:** Lưu `tai_khoan.id` vào `SharedPreferences("foodgo_phien")` với key `"tai_khoan_id"`.
3. **3 hàm RPC có sẵn trên server:**
   - `tai_xe_nhan_chuyen(p_tai_xe_id, p_don_ids)` — Tài xế nhận đơn lẻ/ghép chống trùng.
   - `tai_xe_giao_don(p_tai_xe_id, p_chuyen_giao_id, p_don_hang_id, p_da_thu_tien_mat)` — Tài xế giao xong, tự cộng điểm Eco & gửi thông báo cho khách.
   - `khach_doi_uu_dai_eco(p_khach_hang_id, p_uu_dai_id)` — Khách đổi điểm Eco lấy mã voucher (`ECO...`) lưu vào `voucher_khach_hang`.
4. **Khi cần mở rộng DB về sau:** Chỉ **thêm bảng mới** hoặc **thêm cột mới có `default`**; không đổi tên hay xóa cột đã chốt.
