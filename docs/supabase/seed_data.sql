-- ============================================================================
-- FOODGO - DU LIEU MAU (SEED DATA) CHUAN HOA CHO CA 4 ACTOR & 3 NHANH
-- Chay file nay trong Supabase -> SQL Editor SAU KHI da chay schema.sql
-- ============================================================================

-- 1. Tai khoan mau cho ca 4 actor (mat khau chung: 123456 de de test & demo)
-- Co them 1 tai khoan CHO_DUYET va 1 tai khoan BI_KHOA de Admin (Nho) test duyet/khoa/mo!
insert into public.tai_khoan (
    id, ho_ten, so_dien_thoai, email, mat_khau, vai_tro, trang_thai,
    dia_chi, diem_eco, dang_truc_tuyen, trang_thai_hoat_dong,
    vi_do, kinh_do, danh_gia, da_xac_minh,
    loai_phuong_tien, hang_xe, dong_xe, bien_so
) values
    ('ad_01', 'Quản trị viên Nhớ', '0901000001', 'admin@foodgo.vn', '123456', 'ADMIN', 'HOAT_DONG',
     'Hải Châu, Đà Nẵng', 0, false, 'OFFLINE', null, null, 5.0, true, '', '', '', ''),
    ('cq_01', 'Chủ quán Mến', '0902000002', 'chuquan@foodgo.vn', '123456', 'CHU_QUAN', 'HOAT_DONG',
     '25 Lê Duẩn, Hải Châu, Đà Nẵng', 0, false, 'OFFLINE', null, null, 4.9, true, '', '', '', ''),
    ('cq_02', 'Lê Quang', '0905222333', 'lequang@foodgo.vn', '123456', 'CHU_QUAN', 'CHO_DUYET',
     '48 Cao Thắng, Hải Châu, Đà Nẵng', 0, false, 'OFFLINE', null, null, 4.7, false, '', '', '', ''),
    ('kh_01', 'Võ Thị Lan', '0903555777', 'khach1@foodgo.vn', '123456', 'KHACH_HANG', 'HOAT_DONG',
     '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 120, false, 'OFFLINE', null, null, 4.9, true, '', '', '', ''),
    ('kh_02', 'Nguyễn Văn Minh', '0903555778', 'khach2@foodgo.vn', '123456', 'KHACH_HANG', 'HOAT_DONG',
     '80 Trần Phú, Hải Châu, Đà Nẵng', 80, false, 'OFFLINE', null, null, 4.8, true, '', '', '', ''),
    ('tx_01', 'Tài xế Hùng', '0912000111', 'taixe@foodgo.vn', '123456', 'TAI_XE', 'HOAT_DONG',
     'Hải Châu, Đà Nẵng', 0, true, 'ONLINE', 16.0715, 108.2155, 4.9, true, 'Xe máy', 'Honda', 'Wave Alpha', '43A-123.45'),
    ('tx_02', 'Phạm Tâm', '0905333444', 'phamtam@foodgo.vn', '123456', 'TAI_XE', 'BI_KHOA',
     'Thanh Khê, Đà Nẵng', 0, false, 'OFFLINE', 16.0650, 108.2020, 4.6, true, 'Xe máy', 'Yamaha', 'Sirius', '43C1-556.78')
on conflict (id) do update set
    ho_ten = excluded.ho_ten,
    so_dien_thoai = excluded.so_dien_thoai,
    dia_chi = excluded.dia_chi,
    bien_so = excluded.bien_so;

-- 2. Quan an mau tai trung tam Da Nang (co gio_mo, gio_dong, phi_giao_hang, toa do GPS that)
insert into public.quan_an (
    id, chu_quan_id, ten_quan, dia_chi, so_dien_thoai, gio_mo, gio_dong, phi_giao_hang,
    vi_do, kinh_do, mo_ta, danh_gia, so_luot_danh_gia, ho_tro_don_xanh, dang_mo_cua, trang_thai
) values
    ('quan_01', 'cq_01', 'Quán Ăn Ngon', '25 Lê Duẩn, Hải Châu, Đà Nẵng', '02363881122', '07:00', '22:00', 15000,
     16.0718, 108.2215, 'Cơm tấm sườn nướng, phở bò gân và món Việt truyền thống', 4.8, 240, true, true, 'HOAT_DONG'),
    ('quan_02', 'cq_01', 'Pizza Fresh', '12 Lê Duẩn, Hải Châu, Đà Nẵng', '02363883344', '09:00', '22:30', 15000,
     16.0724, 108.2236, 'Pizza nướng củi tươi nóng mỗi ngày', 4.9, 185, true, true, 'HOAT_DONG')
on conflict (id) do update set
    ten_quan = excluded.ten_quan,
    dia_chi = excluded.dia_chi,
    gio_mo = excluded.gio_mo,
    gio_dong = excluded.gio_dong,
    phi_giao_hang = excluded.phi_giao_hang,
    vi_do = excluded.vi_do,
    kinh_do = excluded.kinh_do;

-- 3. Mon an mau (khop ca UI Khach hang cua Nho & UI Chu quan cua Men)
insert into public.mon_an (id, quan_id, ten_mon, gia, danh_muc, mo_ta, con_mon) values
    ('mon_01', 'quan_01', 'Phở Bò Gân', 55000, 'Món chính', 'Nước dùng ninh xương đậm đà, gân bò giòn mềm', true),
    ('mon_02', 'quan_01', 'Chả Giò Giòn', 25000, 'Món phụ', 'Chả giò rế nhân thịt tôm giòn rụm', true),
    ('mon_03', 'quan_01', 'Cơm Tấm Sườn Nướng', 45000, 'Món chính', 'Sườn cốt lết nướng mật ong, chả trứng, dưa leo', true),
    ('mon_04', 'quan_02', 'Pizza Hải Sản', 80000, 'Pizza', 'Tôm mực tươi phô mai Mozzarella', true),
    ('mon_05', 'quan_02', 'Pizza Phô Mai', 60000, 'Pizza', '4 loại phô mai béo ngậy', true)
on conflict (id) do nothing;

-- 4. Voucher Eco mau (khop dung DiemEcoActivity cua Nho: 50 diem & 100 diem)
insert into public.uu_dai_eco (id, tieu_de, mo_ta, diem_can_doi, giam_gia, don_toi_thieu, con_hieu_luc) values
    ('eco_01', 'Voucher giảm 15.000đ phí giao', 'Áp dụng cho mọi đơn hàng FoodGo', 50, 15000, 0, true),
    ('eco_02', 'Voucher giảm 30.000đ đơn từ 80K', 'Áp dụng cho đơn từ 80.000đ trở lên', 100, 30000, 80000, true)
on conflict (id) do update set
    tieu_de = excluded.tieu_de,
    diem_can_doi = excluded.diem_can_doi,
    giam_gia = excluded.giam_gia,
    don_toi_thieu = excluded.don_toi_thieu;

-- 5. Don lich su da hoan thanh (de Thu nhap, Lich su Tai xe, Doanh thu Chu quan, Dashboard Admin co data that)
insert into public.chuyen_giao (
    id, ma_hien_thi, tai_xe_id, quan_id, la_chuyen_ghep, duoc_admin_dieu_phoi,
    buoc_giao, tong_thu_nhap_tai_xe, tong_tien_thu_ho,
    nhan_luc, den_quan_luc, lay_hang_luc, hoan_thanh_luc, tao_luc
) values
    ('CH_SEED_01', 'FG1010', 'tx_01', 'quan_01', false, false, 'HOAN_THANH', 15000, 100000,
     now() - interval '3 hours', now() - interval '2 hours 50 minutes', now() - interval '2 hours 40 minutes', now() - interval '2 hours 20 minutes', now() - interval '3 hours'),
    ('CH_SEED_02', 'GHEP1011', 'tx_01', 'quan_02', true, false, 'HOAN_THANH', 12000, 88000,
     now() - interval '1 day 2 hours', now() - interval '1 day 1 hour 50 minutes', now() - interval '1 day 1 hour 40 minutes', now() - interval '1 day 1 hour 15 minutes', now() - interval '1 day 2 hours'),
    ('CH_SEED_03', 'FG1008', 'tx_01', 'quan_01', false, false, 'HOAN_THANH', 15000, 0,
     now() - interval '2 days 4 hours', now() - interval '2 days 3 hours 50 minutes', now() - interval '2 days 3 hours 40 minutes', now() - interval '2 days 3 hours 20 minutes', now() - interval '2 days 4 hours')
on conflict (id) do nothing;

insert into public.don_hang (
    id, khach_hang_id, quan_id, tai_xe_id, chuyen_giao_id, thu_tu_giao,
    ten_khach, so_dien_thoai_khach, dia_chi_giao, vi_do_giao, kinh_do_giao,
    tien_mon, phi_giao, giam_gia, thu_nhap_tai_xe, phuong_thuc_giao,
    phuong_thuc_thanh_toan, da_thanh_toan, da_thu_tien_mat,
    khong_lay_nhua, diem_eco_cong, ghi_chu, chi_tiet_mon_tom_tat, trang_thai, da_lay_hang, giao_luc, tao_luc
) values
    ('FG1010', 'kh_01', 'quan_01', 'tx_01', 'CH_SEED_01', 1,
     'Võ Thị Lan', '0903555777', '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 16.0609, 108.2188,
     80000, 20000, 0, 15000, 'HOA_TOC', 'TIEN_MAT', false, true,
     true, 50, 'Gọi trước khi đến', E'1× Phở Bò Gân 55.000đ\n1× Chả Giò Giòn 25.000đ', 'HOAN_THANH', true, now() - interval '2 hours 20 minutes', now() - interval '3 hours'),
    ('FG1011', 'kh_01', 'quan_02', 'tx_01', 'CH_SEED_02', 1,
     'Võ Thị Lan', '0903555777', '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 16.0609, 108.2188,
     80000, 8000, 0, 6000, 'TIET_KIEM_GHEP', 'TIEN_MAT', false, true,
     true, 50, 'Không lấy tương ớt', '1× Pizza Hải Sản 80.000đ', 'HOAN_THANH', true, now() - interval '1 day 1 hour 25 minutes', now() - interval '1 day 2 hours'),
    ('FG1012', 'kh_02', 'quan_02', 'tx_01', 'CH_SEED_02', 2,
     'Nguyễn Văn Minh', '0903555778', '80 Trần Phú, Hải Châu, Đà Nẵng', 16.0686, 108.2242,
     60000, 8000, 0, 6000, 'TIET_KIEM_GHEP', 'CHUYEN_KHOAN', true, false,
     false, 10, 'Gửi bảo vệ tầng 1', '1× Pizza Phô Mai 60.000đ', 'HOAN_THANH', true, now() - interval '1 day 1 hour 15 minutes', now() - interval '1 day 2 hours'),
    ('FG1008', 'kh_02', 'quan_01', 'tx_01', 'CH_SEED_03', 1,
     'Nguyễn Văn Minh', '0903555778', '80 Trần Phú, Hải Châu, Đà Nẵng', 16.0686, 108.2242,
     55000, 20000, 0, 15000, 'HOA_TOC', 'VI_DIEN_TU', true, false,
     true, 50, '', '1× Phở Bò Gân 55.000đ', 'HOAN_THANH', true, now() - interval '2 days 3 hours 20 minutes', now() - interval '2 days 4 hours')
on conflict (id) do nothing;

-- 6. DON TEST CHO CAC ACTOR:
--    - FG2000 (CHO_XAC_NHAN)  -> De Chu quan (Men) test bam Xac nhan -> San sang (CHO_TAI_XE)
--    - FG2001 (CHO_TAI_XE, HOA_TOC) -> Don le cho Tai xe (15.000d)
--    - FG2002 (quan_01) + FG2003 (quan_02) (cung khach kh_01, [GHEP:GM2002]) -> Chuyen ghep da quan GrabMore (18.000d)
delete from public.don_hang where id in ('FG2000', 'FG2001', 'FG2002', 'FG2003');

insert into public.don_hang (
    id, khach_hang_id, quan_id, tai_xe_id, chuyen_giao_id, thu_tu_giao,
    ten_khach, so_dien_thoai_khach, dia_chi_giao, vi_do_giao, kinh_do_giao,
    tien_mon, phi_giao, giam_gia, thu_nhap_tai_xe, phuong_thuc_giao,
    phuong_thuc_thanh_toan, da_thanh_toan, da_thu_tien_mat,
    khong_lay_nhua, ghi_chu, chi_tiet_mon_tom_tat, trang_thai, da_lay_hang, tao_luc
) values
    ('FG2000', 'kh_01', 'quan_01', null, null, 1,
     'Võ Thị Lan', '0903555777', '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 16.0609, 108.2188,
     45000, 15000, 0, 15000, 'HOA_TOC', 'TIEN_MAT', false, false,
     true, 'Ít hành, thêm nước mắm', '1× Cơm Tấm Sườn Nướng 45.000đ', 'CHO_XAC_NHAN', false, now() - interval '3 minutes'),
    ('FG2001', 'kh_01', 'quan_01', null, null, 1,
     'Võ Thị Lan', '0903555777', '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 16.0609, 108.2188,
     80000, 20000, 0, 20000, 'HOA_TOC', 'TIEN_MAT', false, false,
     true, 'Gọi trước khi đến cổng', E'1× Phở Bò Gân 55.000đ\n1× Chả Giò Giòn 25.000đ', 'CHO_TAI_XE', false, now() - interval '2 minutes'),
    ('FG2002', 'kh_01', 'quan_01', null, null, 1,
     'Võ Thị Lan', '0903555777', '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 16.0609, 108.2188,
     45000, 9000, 0, 9000, 'TIET_KIEM_GHEP', 'TIEN_MAT', false, false,
     true, '[GHEP:GM2002] Không lấy muỗng nĩa nhựa', '1× Cơm Tấm Sườn Nướng 45.000đ', 'CHO_TAI_XE', false, now() - interval '1 minute'),
    ('FG2003', 'kh_01', 'quan_02', null, null, 2,
     'Võ Thị Lan', '0903555777', '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 16.0609, 108.2188,
     80000, 9000, 0, 9000, 'TIET_KIEM_GHEP', 'TIEN_MAT', false, false,
     true, '[GHEP:GM2002] Không lấy muỗng nĩa nhựa', '1× Pizza Hải Sản 80.000đ', 'CHO_TAI_XE', false, now() - interval '30 seconds');

insert into public.chi_tiet_don_hang (don_hang_id, mon_an_id, ten_mon, so_luong, don_gia, ghi_chu) values
    ('FG2000', 'mon_03', 'Cơm Tấm Sườn Nướng', 1, 45000, 'Ít hành'),
    ('FG2001', 'mon_01', 'Phở Bò Gân', 1, 55000, ''),
    ('FG2001', 'mon_02', 'Chả Giò Giòn', 1, 25000, ''),
    ('FG2002', 'mon_03', 'Cơm Tấm Sườn Nướng', 1, 45000, 'Không lấy nhựa'),
    ('FG2003', 'mon_04', 'Pizza Hải Sản', 1, 80000, 'Không lấy nhựa');

-- 7. Thong bao mau cho Tai xe & Khach hang
insert into public.thong_bao (id, tai_khoan_id, loai, tieu_de, noi_dung, ma_dich, da_doc, tao_luc) values
    ('tb_seed_01', 'tx_01', 'HOAN_THANH', 'Hoàn thành chuyến #FG1010', 'Bạn đã hoàn thành chuyến #FG1010 · Thu nhập 15.000đ', 'CH_SEED_01', false, now() - interval '2 hours 20 minutes'),
    ('tb_seed_02', 'tx_01', 'HOAN_THANH', 'Hoàn thành chuyến #FG1011 + #FG1012', 'Bạn đã hoàn thành chuyến #FG1011 + #FG1012 · Thu nhập 12.000đ', 'CH_SEED_02', true, now() - interval '1 day 1 hour 15 minutes'),
    ('tb_seed_kh_01', 'kh_01', 'UU_DAI', 'Ưu đãi FoodGo Xanh', 'Giảm 15.000đ phí giao khi đổi 50 điểm Eco!', '', false, now() - interval '1 hour')
on conflict (id) do nothing;
