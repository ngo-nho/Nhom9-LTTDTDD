-- ============================================================================
-- FOODGO - DU LIEU MAU (SEED DATA) DE 3 THANH VIEN TEST DOC LAP & DEMO END-TO-END
-- Chay file nay trong Supabase -> SQL Editor SAU KHI da chay schema.sql
-- Co the chay lai bat cu luc nao de reset don cho tai xe test lai tu dau!
-- ============================================================================

-- 1. Tai khoan mau cho ca 4 actor (mat khau chung: 123456 de de demo)
insert into public.tai_khoan (
    id, ho_ten, so_dien_thoai, email, mat_khau, vai_tro, trang_thai,
    diem_eco, dang_truc_tuyen, vi_do, kinh_do, danh_gia, da_xac_minh,
    loai_phuong_tien, hang_xe, dong_xe, bien_so
) values
    ('ad_01', 'Quản trị viên Nhớ', '0901000001', 'admin@foodgo.vn', '123456', 'ADMIN', 'HOAT_DONG',
     0, false, null, null, 5.0, true, '', '', '', ''),
    ('cq_01', 'Chủ quán Mến', '0902000002', 'chuquan@foodgo.vn', '123456', 'CHU_QUAN', 'HOAT_DONG',
     0, false, null, null, 4.9, true, '', '', '', ''),
    ('kh_01', 'Võ Thị Lan', '0903555777', 'khach1@foodgo.vn', '123456', 'KHACH_HANG', 'HOAT_DONG',
     150, false, null, null, 4.9, true, '', '', '', ''),
    ('kh_02', 'Nguyễn Văn Minh', '0903555778', 'khach2@foodgo.vn', '123456', 'KHACH_HANG', 'HOAT_DONG',
     80, false, null, null, 4.8, true, '', '', '', ''),
    ('tx_01', 'Tài xế Hùng', '0912000111', 'taixe@foodgo.vn', '123456', 'TAI_XE', 'HOAT_DONG',
     0, true, 16.0715, 108.2155, 4.9, true, 'Xe máy', 'Honda', 'Wave Alpha', '43A-123.45')
on conflict (id) do update set
    ho_ten = excluded.ho_ten,
    so_dien_thoai = excluded.so_dien_thoai,
    bien_so = excluded.bien_so;

-- 2. Quan an mau tai trung tam Da Nang (toa do GPS that cho OpenStreetMap!)
insert into public.quan_an (id, chu_quan_id, ten_quan, dia_chi, so_dien_thoai, vi_do, kinh_do, mo_ta, danh_gia, dang_mo_cua, trang_thai) values
    ('quan_01', 'cq_01', 'Quán Ăn Ngon', '25 Lê Duẩn, Hải Châu, Đà Nẵng', '02363881122', 16.0718, 108.2215, 'Phở bò, bún chả và các món Việt truyền thống', 4.8, true, 'HOAT_DONG'),
    ('quan_02', 'cq_01', 'Pizza Fresh', '12 Lê Duẩn, Hải Châu, Đà Nẵng', '02363883344', 16.0724, 108.2236, 'Pizza nướng củi tươi nóng mỗi ngày', 4.9, true, 'HOAT_DONG')
on conflict (id) do update set
    ten_quan = excluded.ten_quan,
    dia_chi = excluded.dia_chi,
    vi_do = excluded.vi_do,
    kinh_do = excluded.kinh_do;

-- 3. Mon an mau
insert into public.mon_an (id, quan_id, ten_mon, gia, danh_muc, mo_ta, con_mon) values
    ('mon_01', 'quan_01', 'Phở Bò Gân', 55000, 'Món chính', 'Nước dùng hầm xương 12 tiếng', true),
    ('mon_02', 'quan_01', 'Chả Giò Giòn', 25000, 'Món phụ', 'Chả giò rế nhân thịt tôm', true),
    ('mon_03', 'quan_02', 'Pizza Hải Sản', 80000, 'Pizza', 'Tôm mực tươi phô mai Mozzarella', true),
    ('mon_04', 'quan_02', 'Pizza Phô Mai', 60000, 'Pizza', '4 loại phô mai béo ngậy', true)
on conflict (id) do nothing;

-- 4. Voucher Eco mau cho Khach hang
insert into public.uu_dai_eco (id, tieu_de, mo_ta, diem_can_doi, giam_gia, con_hieu_luc) values
    ('eco_01', 'Giảm 10.000đ phí giao hàng', 'Đổi bằng 100 điểm Eco khi đặt món xanh', 100, 10000, true),
    ('eco_02', 'Giảm 25.000đ đơn từ 80.000đ', 'Đổi bằng 250 điểm Eco', 250, 25000, true)
on conflict (id) do nothing;

-- 5. Don lich su da hoan thanh (de man Thu nhap & Lich su cua Tai xe co du lieu that ngay)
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
    tien_mon, phi_giao, thu_nhap_tai_xe, phuong_thuc_thanh_toan, da_thanh_toan, da_thu_tien_mat,
    khong_lay_nhua, ghi_chu, chi_tiet_mon_tom_tat, trang_thai, da_lay_hang, giao_luc, tao_luc
) values
    ('FG1010', 'kh_01', 'quan_01', 'tx_01', 'CH_SEED_01', 1,
     'Võ Thị Lan', '0903555777', '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 16.0609, 108.2188,
     80000, 20000, 15000, 'TIEN_MAT', false, true,
     true, 'Gọi trước khi đến', E'1× Phở Bò Gân 55.000đ\n1× Chả Giò Giòn 25.000đ', 'HOAN_THANH', true, now() - interval '2 hours 20 minutes', now() - interval '3 hours'),
    ('FG1011', 'kh_01', 'quan_02', 'tx_01', 'CH_SEED_02', 1,
     'Võ Thị Lan', '0903555777', '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 16.0609, 108.2188,
     80000, 8000, 6000, 'TIEN_MAT', false, true,
     true, 'Không lấy tương ớt', '1× Pizza Hải Sản 80.000đ', 'HOAN_THANH', true, now() - interval '1 day 1 hour 25 minutes', now() - interval '1 day 2 hours'),
    ('FG1012', 'kh_02', 'quan_02', 'tx_01', 'CH_SEED_02', 2,
     'Nguyễn Văn Minh', '0903555778', '80 Trần Phú, Hải Châu, Đà Nẵng', 16.0686, 108.2242,
     60000, 8000, 6000, 'CHUYEN_KHOAN', true, false,
     false, 'Gửi bảo vệ tầng 1', '1× Pizza Phô Mai 60.000đ', 'HOAN_THANH', true, now() - interval '1 day 1 hour 15 minutes', now() - interval '1 day 2 hours'),
    ('FG1008', 'kh_02', 'quan_01', 'tx_01', 'CH_SEED_03', 1,
     'Nguyễn Văn Minh', '0903555778', '80 Trần Phú, Hải Châu, Đà Nẵng', 16.0686, 108.2242,
     55000, 20000, 15000, 'VI_DIEN_TU', true, false,
     true, '', '1× Phở Bò Gân 55.000đ', 'HOAN_THANH', true, now() - interval '2 days 3 hours 20 minutes', now() - interval '2 days 4 hours')
on conflict (id) do nothing;

-- 6. 3 DON DANG CHO TAI XE (CHO_TAI_XE) DE TEST NGAY:
--    - FG2001 (Quan An Ngon) -> Don le hoa toc (15.000d)
--    - FG2002 + FG2003 (cung quan Pizza Fresh) -> Tu dong gom thanh Chuyen ghep 2 don (12.000d)
delete from public.don_hang where id in ('FG2001', 'FG2002', 'FG2003');

insert into public.don_hang (
    id, khach_hang_id, quan_id, tai_xe_id, chuyen_giao_id, thu_tu_giao,
    ten_khach, so_dien_thoai_khach, dia_chi_giao, vi_do_giao, kinh_do_giao,
    tien_mon, phi_giao, thu_nhap_tai_xe, phuong_thuc_thanh_toan, da_thanh_toan, da_thu_tien_mat,
    khong_lay_nhua, ghi_chu, chi_tiet_mon_tom_tat, trang_thai, da_lay_hang, tao_luc
) values
    ('FG2001', 'kh_01', 'quan_01', null, null, 1,
     'Võ Thị Lan', '0903555777', '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 16.0609, 108.2188,
     80000, 20000, 15000, 'TIEN_MAT', false, false,
     true, 'Gọi trước khi đến cổng', E'1× Phở Bò Gân 55.000đ\n1× Chả Giò Giòn 25.000đ', 'CHO_TAI_XE', false, now() - interval '2 minutes'),
    ('FG2002', 'kh_01', 'quan_02', null, null, 1,
     'Võ Thị Lan', '0903555777', '45 Nguyễn Văn Linh, Hải Châu, Đà Nẵng', 16.0609, 108.2188,
     80000, 8000, 6000, 'TIEN_MAT', false, false,
     true, 'Không lấy muỗng nĩa nhựa', '1× Pizza Hải Sản 80.000đ', 'CHO_TAI_XE', false, now() - interval '1 minute'),
    ('FG2003', 'kh_02', 'quan_02', null, null, 2,
     'Nguyễn Văn Minh', '0903555778', '80 Trần Phú, Hải Châu, Đà Nẵng', 16.0686, 108.2242,
     60000, 8000, 6000, 'CHUYEN_KHOAN', true, false,
     false, 'Giao tại sảnh văn phòng', '1× Pizza Phô Mai 60.000đ', 'CHO_TAI_XE', false, now() - interval '30 seconds');

-- 7. Thong bao mau cho Tai xe
insert into public.thong_bao (id, tai_khoan_id, loai, noi_dung, ma_dich, da_doc, tao_luc) values
    ('tb_seed_01', 'tx_01', 'HOAN_THANH', 'Bạn đã hoàn thành chuyến #FG1010 · Thu nhập 15.000đ', 'CH_SEED_01', false, now() - interval '2 hours 20 minutes'),
    ('tb_seed_02', 'tx_01', 'HOAN_THANH', 'Bạn đã hoàn thành chuyến #FG1011 + #FG1012 · Thu nhập 12.000đ', 'CH_SEED_02', true, now() - interval '1 day 1 hour 15 minutes')
on conflict (id) do nothing;
