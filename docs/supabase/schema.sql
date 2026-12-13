-- ============================================================================
-- FOODGO - SCHEMA CO SO DU LIEU DUNG CHUNG CHUAN HOA TU CODE UI CA 3 NHANH
-- Nhom 9 - LTTDTDD:
--   * Nhanh android_app_nho   : Actor Khach hang (13 man) + Actor Admin (4 man)
--   * Nhanh android_app_men   : Dang nhap/Dang ky chung + Actor Chu quan (7 man)
--   * Nhanh android_app_duyen : Actor Tai xe (8 man + OpenStreetMap & GPS that)
--
-- Cach dung: Copy toan bo file nay vao Supabase -> SQL Editor -> Run.
-- An toan khi chay lai (su dung IF NOT EXISTS & ALTER TABLE ADD COLUMN IF NOT EXISTS).
-- ============================================================================

-- 1. Bang TAI_KHOAN (Dung chung cho ca 4 vai tro: KHACH_HANG, CHU_QUAN, TAI_XE, ADMIN)
create table if not exists public.tai_khoan (
    id text primary key,
    ho_ten text not null,
    so_dien_thoai text not null default '',
    email text, -- Khach hang dang ky chi can SDT (email co the de trong)
    mat_khau text not null,
    vai_tro text not null check (vai_tro in ('KHACH_HANG', 'CHU_QUAN', 'TAI_XE', 'ADMIN')),
    trang_thai text not null default 'HOAT_DONG'
        check (trang_thai in ('HOAT_DONG', 'BI_KHOA', 'CHO_DUYET')),
    -- Thong tin Khach hang (CaNhanActivity, TrangChuActivity, XacNhanDatHangActivity, DiemEcoActivity)
    dia_chi text not null default '',
    diem_eco integer not null default 0 check (diem_eco >= 0),
    -- Thong tin Tai xe (TrangChuActivity, TaiKhoanActivity, PhuongTienActivity, Admin TaiXeBanDoActivity)
    dang_truc_tuyen boolean not null default false,
    trang_thai_hoat_dong text not null default 'OFFLINE'
        check (trang_thai_hoat_dong in ('OFFLINE', 'ONLINE', 'DANG_LAY_HANG', 'DANG_GIAO')),
    vi_do double precision,
    kinh_do double precision,
    cap_nhat_vi_tri_luc timestamptz,
    danh_gia numeric(2,1) not null default 4.9,
    da_xac_minh boolean not null default true,
    loai_phuong_tien text not null default 'Xe máy',
    hang_xe text not null default 'Honda',
    dong_xe text not null default 'Wave Alpha',
    bien_so text not null default '',
    tao_luc timestamptz not null default now()
);

-- Bo sung cot an toan neu da chay ban schema v1 truoc do
alter table public.tai_khoan alter column email drop not null;
alter table public.tai_khoan drop constraint if exists tai_khoan_email_key;
alter table public.tai_khoan add column if not exists dia_chi text not null default '';
alter table public.tai_khoan add column if not exists trang_thai_hoat_dong text not null default 'OFFLINE';

create unique index if not exists uq_tai_khoan_email
    on public.tai_khoan (lower(email)) where email is not null and email <> '';
create unique index if not exists uq_tai_khoan_sdt
    on public.tai_khoan (so_dien_thoai) where so_dien_thoai <> '';

-- 2. Bang QUAN_AN (Chu quan chinh sua gio mo/dong, phi giao; Khach xem danh gia & don xanh; Tai xe lay hang)
create table if not exists public.quan_an (
    id text primary key,
    chu_quan_id text references public.tai_khoan(id) on delete set null,
    ten_quan text not null,
    dia_chi text not null,
    so_dien_thoai text not null default '',
    gio_mo text not null default '07:00',
    gio_dong text not null default '22:00',
    phi_giao_hang integer not null default 15000 check (phi_giao_hang >= 0),
    vi_do double precision not null default 16.0678,
    kinh_do double precision not null default 108.2208,
    anh_url text not null default '',
    mo_ta text not null default '',
    danh_gia numeric(2,1) not null default 4.8,
    so_luot_danh_gia integer not null default 0 check (so_luot_danh_gia >= 0),
    ho_tro_don_xanh boolean not null default true,
    dang_mo_cua boolean not null default true,
    trang_thai text not null default 'HOAT_DONG'
        check (trang_thai in ('HOAT_DONG', 'CHO_DUYET', 'TAM_KHOA')),
    tao_luc timestamptz not null default now()
);

alter table public.quan_an add column if not exists gio_mo text not null default '07:00';
alter table public.quan_an add column if not exists gio_dong text not null default '22:00';
alter table public.quan_an add column if not exists phi_giao_hang integer not null default 15000;
alter table public.quan_an add column if not exists so_luot_danh_gia integer not null default 0;
alter table public.quan_an add column if not exists ho_tro_don_xanh boolean not null default true;

-- 3. Bang MON_AN (Chu quan FormMonAn/DanhSachMonAn; Khach ChiTietQuan/ChiTietMonAn/TimKiem)
create table if not exists public.mon_an (
    id text primary key,
    quan_id text not null references public.quan_an(id) on delete cascade,
    ten_mon text not null,
    gia integer not null check (gia >= 0),
    danh_muc text not null default 'Món chính',
    mo_ta text not null default '',
    anh_url text not null default '',
    con_mon boolean not null default true,
    tao_luc timestamptz not null default now()
);

-- 4. Bang GIO_HANG (Khach hang ChiTietMonAn -> GioHang -> XacNhanDatHang)
create table if not exists public.gio_hang (
    id bigserial primary key,
    khach_hang_id text not null references public.tai_khoan(id) on delete cascade,
    quan_id text not null references public.quan_an(id) on delete cascade,
    mon_an_id text references public.mon_an(id) on delete set null,
    ten_mon text not null,
    don_gia integer not null check (don_gia >= 0),
    so_luong integer not null default 1 check (so_luong > 0),
    ghi_chu text not null default '',
    tao_luc timestamptz not null default now()
);

-- 5. Bang UU_DAI_ECO (Khach hang DiemEcoActivity)
create table if not exists public.uu_dai_eco (
    id text primary key,
    tieu_de text not null,
    mo_ta text not null default '',
    diem_can_doi integer not null check (diem_can_doi > 0),
    giam_gia integer not null check (giam_gia >= 0),
    don_toi_thieu integer not null default 0 check (don_toi_thieu >= 0),
    con_hieu_luc boolean not null default true
);

alter table public.uu_dai_eco add column if not exists don_toi_thieu integer not null default 0;

-- 6. Bang CHUYEN_GIAO (Moi chuyen gom 1 don hoa toc hoac 2 don ghep cung quan)
create table if not exists public.chuyen_giao (
    id text primary key,
    ma_hien_thi text not null,
    tai_xe_id text references public.tai_khoan(id) on delete set null,
    quan_id text not null references public.quan_an(id) on delete restrict,
    la_chuyen_ghep boolean not null default false,
    duoc_admin_dieu_phoi boolean not null default false,
    buoc_giao text not null default 'DEN_QUAN'
        check (buoc_giao in ('CHO_NHAN', 'DEN_QUAN', 'LAY_HANG', 'GIAO_HANG', 'HOAN_THANH', 'DA_HUY')),
    tong_thu_nhap_tai_xe integer not null default 0,
    tong_tien_thu_ho integer not null default 0,
    nhan_luc timestamptz,
    den_quan_luc timestamptz,
    lay_hang_luc timestamptz,
    hoan_thanh_luc timestamptz,
    tao_luc timestamptz not null default now()
);

-- 7. Bang DON_HANG (Bang trung tam ket noi xuyen suot ca 4 actor)
-- Vong doi trang_thai:
--   CHO_XAC_NHAN   -> Khach vua dat (XacNhanDatHangActivity)
--   DANG_CHUAN_BI  -> Chu quan da nhan va dang nau (QuanLyDonHangActivity)
--   CHO_TAI_XE     -> Chu quan bam "San sang" (hien tren TrangChu Tai xe & Admin DieuPhoiActivity)
--   DA_NHAN_CHUYEN -> Tai xe da nhan chuyen (dang den quan)
--   DANG_LAY_HANG  -> Tai xe da den quan, dang kiem tra/lay hang
--   DANG_GIAO      -> Tai xe da lay hang, dang di giao cho khach
--   HOAN_THANH     -> Tai xe giao thanh cong (cap nhat doanh thu, thu nhap, diem Eco)
--   DA_HUY         -> Khach huy (HuyDonHangActivity) hoac Chu quan tu choi (ly_do_huy + nguoi_huy)
create table if not exists public.don_hang (
    id text primary key,
    khach_hang_id text references public.tai_khoan(id) on delete set null,
    quan_id text not null references public.quan_an(id) on delete restrict,
    tai_xe_id text references public.tai_khoan(id) on delete set null,
    chuyen_giao_id text references public.chuyen_giao(id) on delete set null,
    thu_tu_giao integer not null default 1,
    ten_khach text not null,
    so_dien_thoai_khach text not null default '',
    dia_chi_giao text not null,
    vi_do_giao double precision not null default 16.0600,
    kinh_do_giao double precision not null default 108.2150,
    tien_mon integer not null default 0 check (tien_mon >= 0),
    phi_giao integer not null default 15000 check (phi_giao >= 0),
    giam_gia integer not null default 0 check (giam_gia >= 0),
    thu_nhap_tai_xe integer not null default 15000 check (thu_nhap_tai_xe >= 0),
    phuong_thuc_giao text not null default 'HOA_TOC'
        check (phuong_thuc_giao in ('HOA_TOC', 'TIET_KIEM_GHEP')),
    phuong_thuc_thanh_toan text not null default 'TIEN_MAT'
        check (phuong_thuc_thanh_toan in ('TIEN_MAT', 'CHUYEN_KHOAN', 'VI_DIEN_TU')),
    da_thanh_toan boolean not null default false,
    da_thu_tien_mat boolean not null default false,
    khong_lay_nhua boolean not null default false,
    diem_eco_cong integer not null default 0 check (diem_eco_cong >= 0),
    ghi_chu text not null default '',
    chi_tiet_mon_tom_tat text not null default '',
    trang_thai text not null default 'CHO_XAC_NHAN'
        check (trang_thai in (
            'CHO_XAC_NHAN', 'DANG_CHUAN_BI', 'CHO_TAI_XE',
            'DA_NHAN_CHUYEN', 'DANG_LAY_HANG', 'DANG_GIAO',
            'HOAN_THANH', 'DA_HUY'
        )),
    da_lay_hang boolean not null default false,
    ly_do_huy text not null default '',
    nguoi_huy text not null default ''
        check (nguoi_huy in ('', 'KHACH_HANG', 'CHU_QUAN', 'ADMIN')),
    giao_luc timestamptz,
    tao_luc timestamptz not null default now(),
    cap_nhat_luc timestamptz not null default now()
);

alter table public.don_hang add column if not exists giam_gia integer not null default 0;
alter table public.don_hang add column if not exists phuong_thuc_giao text not null default 'HOA_TOC';
alter table public.don_hang add column if not exists diem_eco_cong integer not null default 0;
alter table public.don_hang add column if not exists nguoi_huy text not null default '';

-- 8. Bang VOUCHER_KHACH_HANG (Vi uu dai sau khi Khach doi diem Eco o DoiUuDaiThanhCongActivity)
create table if not exists public.voucher_khach_hang (
    id text primary key,
    khach_hang_id text not null references public.tai_khoan(id) on delete cascade,
    uu_dai_id text references public.uu_dai_eco(id) on delete set null,
    ma_voucher text unique not null,
    tieu_de text not null,
    giam_gia integer not null check (giam_gia >= 0),
    don_toi_thieu integer not null default 0,
    da_su_dung boolean not null default false,
    don_hang_id text references public.don_hang(id) on delete set null,
    doi_luc timestamptz not null default now()
);

-- 9. Bang CHI_TIET_DON_HANG (Tung mon + ghi chu rieng tung mon)
create table if not exists public.chi_tiet_don_hang (
    id bigserial primary key,
    don_hang_id text not null references public.don_hang(id) on delete cascade,
    mon_an_id text references public.mon_an(id) on delete set null,
    ten_mon text not null,
    so_luong integer not null check (so_luong > 0),
    don_gia integer not null check (don_gia >= 0),
    ghi_chu text not null default ''
);

alter table public.chi_tiet_don_hang add column if not exists ghi_chu text not null default '';

-- 10. Bang BAO_CAO_SU_CO (Tai xe gui su co, Admin theo doi xu ly)
create table if not exists public.bao_cao_su_co (
    id bigserial primary key,
    chuyen_giao_id text references public.chuyen_giao(id) on delete set null,
    tai_xe_id text not null references public.tai_khoan(id) on delete cascade,
    pham_vi text not null,
    cac_don_anh_huong text[] not null default '{}',
    buoc_giao text not null,
    ly_do text not null,
    ghi_chu text not null default '',
    trang_thai text not null default 'CHO_XU_LY'
        check (trang_thai in ('CHO_XU_LY', 'DANG_XU_LY', 'DA_XU_LY')),
    tao_luc timestamptz not null default now()
);

-- 11. Bang THONG_BAO (Dung chung cho ca 4 actor, co tieu_de + noi_dung + loai UU_DAI)
create table if not exists public.thong_bao (
    id text primary key,
    tai_khoan_id text not null references public.tai_khoan(id) on delete cascade,
    loai text not null check (loai in ('DE_NGHI', 'DANG_GIAO', 'HOAN_THANH', 'HUY', 'UU_DAI', 'HE_THONG')),
    tieu_de text not null default '',
    noi_dung text not null,
    ma_dich text not null default '',
    da_doc boolean not null default false,
    tao_luc timestamptz not null default now()
);

alter table public.thong_bao add column if not exists tieu_de text not null default '';
alter table public.thong_bao drop constraint if exists thong_bao_loai_check;
alter table public.thong_bao add constraint thong_bao_loai_check
    check (loai in ('DE_NGHI', 'DANG_GIAO', 'HOAN_THANH', 'HUY', 'UU_DAI', 'HE_THONG'));

-- Chi muc tang toc truy van cho app Android
create index if not exists idx_gio_hang_khach on public.gio_hang (khach_hang_id);
create index if not exists idx_voucher_khach on public.voucher_khach_hang (khach_hang_id, da_su_dung);
create index if not exists idx_don_hang_trang_thai on public.don_hang (trang_thai);
create index if not exists idx_don_hang_tai_xe on public.don_hang (tai_xe_id, trang_thai);
create index if not exists idx_don_hang_chuyen on public.don_hang (chuyen_giao_id);
create index if not exists idx_don_hang_quan on public.don_hang (quan_id, trang_thai);
create index if not exists idx_don_hang_khach on public.don_hang (khach_hang_id, tao_luc desc);
create index if not exists idx_chuyen_giao_tai_xe on public.chuyen_giao (tai_xe_id, tao_luc desc);
create index if not exists idx_thong_bao_user on public.thong_bao (tai_khoan_id, tao_luc desc);

-- ============================================================================
-- CAC HAM RPC DONG BO AN TOAN GIUA 4 ACTOR
-- ============================================================================

-- RPC 1: Tai xe nhan chuyen (don le 1 don hoac chuyen ghep 2 don cung quan)
create or replace function public.tai_xe_nhan_chuyen(
    p_tai_xe_id text,
    p_don_ids text[]
) returns text
language plpgsql
security definer
as $$
declare
    v_so_don integer;
    v_quan_id text;
    v_so_quan integer;
    v_dang_co_chuyen boolean;
    v_chuyen_id text;
    v_ma_hien_thi text;
    v_la_ghep boolean;
    v_thu_nhap_moi_don integer;
    v_tong_thu_nhap integer;
    v_duoc_dieu_phoi boolean;
    v_don_id text;
    v_thu_tu integer := 1;
begin
    if p_don_ids is null or array_length(p_don_ids, 1) is null or array_length(p_don_ids, 1) < 1 or array_length(p_don_ids, 1) > 2 then
        raise exception 'SO_DON_KHONG_HOP_LE';
    end if;

    select exists(
        select 1 from public.chuyen_giao
        where tai_xe_id = p_tai_xe_id
          and buoc_giao in ('DEN_QUAN', 'LAY_HANG', 'GIAO_HANG')
    ) into v_dang_co_chuyen;

    if v_dang_co_chuyen then
        raise exception 'TAI_XE_DANG_CO_CHUYEN';
    end if;

    perform 1 from public.don_hang
    where id = any(p_don_ids)
      and trang_thai = 'CHO_TAI_XE'
      and chuyen_giao_id is null
      and (tai_xe_id is null or tai_xe_id = p_tai_xe_id)
    for update;

    select count(*), count(distinct quan_id), min(quan_id), bool_or(tai_xe_id = p_tai_xe_id)
    into v_so_don, v_so_quan, v_quan_id, v_duoc_dieu_phoi
    from public.don_hang
    where id = any(p_don_ids)
      and trang_thai = 'CHO_TAI_XE'
      and chuyen_giao_id is null
      and (tai_xe_id is null or tai_xe_id = p_tai_xe_id);

    if v_so_don <> array_length(p_don_ids, 1) then
        raise exception 'DON_KHONG_CON_KHA_DUNG';
    end if;

    if v_so_quan <> 1 then
        raise exception 'DON_GHEP_PHAI_CUNG_QUAN';
    end if;

    v_la_ghep := v_so_don > 1;
    v_thu_nhap_moi_don := case when v_la_ghep then 6000 else 15000 end;
    v_tong_thu_nhap := v_thu_nhap_moi_don * v_so_don;
    v_chuyen_id := 'CH_' || to_char(clock_timestamp(), 'YYYYMMDDHH24MISSMS');
    v_ma_hien_thi := case when v_la_ghep then 'GHEP' || right(p_don_ids[1], 4) else p_don_ids[1] end;

    insert into public.chuyen_giao (
        id, ma_hien_thi, tai_xe_id, quan_id, la_chuyen_ghep,
        duoc_admin_dieu_phoi, buoc_giao, tong_thu_nhap_tai_xe, nhan_luc
    ) values (
        v_chuyen_id, v_ma_hien_thi, p_tai_xe_id, v_quan_id, v_la_ghep,
        coalesce(v_duoc_dieu_phoi, false), 'DEN_QUAN', v_tong_thu_nhap, now()
    );

    foreach v_don_id in array p_don_ids loop
        update public.don_hang
        set tai_xe_id = p_tai_xe_id,
            chuyen_giao_id = v_chuyen_id,
            thu_tu_giao = v_thu_tu,
            thu_nhap_tai_xe = v_thu_nhap_moi_don,
            trang_thai = 'DA_NHAN_CHUYEN',
            da_lay_hang = false,
            da_thu_tien_mat = false,
            cap_nhat_luc = now()
        where id = v_don_id;
        v_thu_tu := v_thu_tu + 1;
    end loop;

    -- Dong bo trang thai tai xe cho man Admin TaiXeBanDoActivity
    update public.tai_khoan
    set trang_thai_hoat_dong = 'DANG_LAY_HANG',
        dang_truc_tuyen = true
    where id = p_tai_xe_id;

    insert into public.thong_bao (id, tai_khoan_id, loai, tieu_de, noi_dung, ma_dich)
    values (
        'tb_nhan_' || v_chuyen_id,
        p_tai_xe_id,
        'DANG_GIAO',
        'Đã nhận chuyến #' || v_ma_hien_thi,
        'Bạn đã nhận chuyến #' || v_ma_hien_thi || '. Hãy đến quán lấy hàng.',
        v_chuyen_id
    );

    return v_chuyen_id;
end;
$$;

-- RPC 2: Tai xe xac nhan giao thanh cong 1 don trong chuyen
-- Tu dong cong diem Eco cho khach (+50 neu khong lay nhua hoac +10 neu giao ghep xanh),
-- cap nhat trang_thai_hoat_dong tai xe ve ONLINE khi xong chuyen.
create or replace function public.tai_xe_giao_don(
    p_tai_xe_id text,
    p_chuyen_giao_id text,
    p_don_hang_id text,
    p_da_thu_tien_mat boolean
) returns boolean
language plpgsql
security definer
as $$
declare
    v_don record;
    v_diem_eco integer := 0;
    v_con_chua_giao integer;
    v_tong_thu_ho integer;
    v_tong_thu_nhap integer;
    v_ma_cac_don text;
    v_hoan_thanh_chuyen boolean := false;
    v_dang_truc_tuyen boolean := true;
begin
    select * into v_don
    from public.don_hang
    where id = p_don_hang_id
      and chuyen_giao_id = p_chuyen_giao_id
      and tai_xe_id = p_tai_xe_id
      and trang_thai = 'DANG_GIAO'
    for update;

    if not found then
        raise exception 'DON_KHONG_HOP_LE';
    end if;

    if (not v_don.da_thanh_toan) and (not p_da_thu_tien_mat) then
        raise exception 'CHUA_XAC_NHAN_THU_TIEN_MAT';
    end if;

    v_diem_eco := case
        when v_don.khong_lay_nhua then 50
        when v_don.phuong_thuc_giao = 'TIET_KIEM_GHEP' then 10
        else 0
    end;

    update public.don_hang
    set trang_thai = 'HOAN_THANH',
        da_thu_tien_mat = case when da_thanh_toan then false else p_da_thu_tien_mat end,
        diem_eco_cong = v_diem_eco,
        giao_luc = now(),
        cap_nhat_luc = now()
    where id = p_don_hang_id;

    if v_diem_eco > 0 and v_don.khach_hang_id is not null then
        update public.tai_khoan
        set diem_eco = diem_eco + v_diem_eco
        where id = v_don.khach_hang_id;
    end if;

    if v_don.khach_hang_id is not null then
        insert into public.thong_bao (id, tai_khoan_id, loai, tieu_de, noi_dung, ma_dich)
        values (
            'tb_kh_xong_' || p_don_hang_id || '_' || extract(epoch from clock_timestamp())::bigint,
            v_don.khach_hang_id,
            'HOAN_THANH',
            'Đơn #' || p_don_hang_id || ' đã giao thành công',
            'Cảm ơn bạn đã đặt món trên FoodGo!' ||
                case when v_diem_eco > 0 then ' Bạn nhận được +' || v_diem_eco || ' điểm Đơn hàng Xanh (Eco).' else '' end,
            p_don_hang_id
        );
    end if;

    select count(*) into v_con_chua_giao
    from public.don_hang
    where chuyen_giao_id = p_chuyen_giao_id
      and trang_thai <> 'HOAN_THANH';

    select
        coalesce(sum(case when da_thu_tien_mat and not da_thanh_toan then greatest(tien_mon + phi_giao - giam_gia, 0) else 0 end), 0),
        coalesce(sum(case when trang_thai = 'HOAN_THANH' then thu_nhap_tai_xe else 0 end), 0),
        string_agg('#' || id, ' + ' order by thu_tu_giao)
    into v_tong_thu_ho, v_tong_thu_nhap, v_ma_cac_don
    from public.don_hang
    where chuyen_giao_id = p_chuyen_giao_id;

    if v_con_chua_giao = 0 then
        v_hoan_thanh_chuyen := true;
        update public.chuyen_giao
        set buoc_giao = 'HOAN_THANH',
            tong_tien_thu_ho = v_tong_thu_ho,
            tong_thu_nhap_tai_xe = v_tong_thu_nhap,
            hoan_thanh_luc = now()
        where id = p_chuyen_giao_id;

        select dang_truc_tuyen into v_dang_truc_tuyen from public.tai_khoan where id = p_tai_xe_id;
        update public.tai_khoan
        set trang_thai_hoat_dong = case when coalesce(v_dang_truc_tuyen, false) then 'ONLINE' else 'OFFLINE' end
        where id = p_tai_xe_id;

        insert into public.thong_bao (id, tai_khoan_id, loai, tieu_de, noi_dung, ma_dich)
        values (
            'tb_tx_xong_' || p_chuyen_giao_id,
            p_tai_xe_id,
            'HOAN_THANH',
            'Hoàn thành chuyến ' || coalesce(v_ma_cac_don, p_chuyen_giao_id),
            'Bạn đã hoàn thành chuyến ' || coalesce(v_ma_cac_don, p_chuyen_giao_id) ||
                ' · Thu nhập ' || v_tong_thu_nhap || 'đ',
            p_chuyen_giao_id
        );
    else
        update public.chuyen_giao
        set tong_tien_thu_ho = v_tong_thu_ho
        where id = p_chuyen_giao_id;
    end if;

    return v_hoan_thanh_chuyen;
end;
$$;

-- RPC 3: Khach hang doi diem Eco lay voucher (cho man DiemEcoActivity cua Nho)
create or replace function public.khach_doi_uu_dai_eco(
    p_khach_hang_id text,
    p_uu_dai_id text
) returns text
language plpgsql
security definer
as $$
declare
    v_diem_hien_tai integer;
    v_uu_dai record;
    v_ma_voucher text;
    v_voucher_id text;
begin
    select diem_eco into v_diem_hien_tai
    from public.tai_khoan
    where id = p_khach_hang_id
    for update;

    if not found then
        raise exception 'KHONG_TIM_THAY_TAI_KHOAN';
    end if;

    select * into v_uu_dai
    from public.uu_dai_eco
    where id = p_uu_dai_id and con_hieu_luc = true;

    if not found then
        raise exception 'UU_DAI_KHONG_TON_TAI';
    end if;

    if v_diem_hien_tai < v_uu_dai.diem_can_doi then
        raise exception 'KHONG_DU_DIEM_ECO';
    end if;

    update public.tai_khoan
    set diem_eco = diem_eco - v_uu_dai.diem_can_doi
    where id = p_khach_hang_id;

    v_ma_voucher := 'ECO' || to_char(clock_timestamp(), 'MMDDHH24MISS');
    v_voucher_id := 'vc_' || v_ma_voucher;

    insert into public.voucher_khach_hang (
        id, khach_hang_id, uu_dai_id, ma_voucher, tieu_de, giam_gia, don_toi_thieu
    ) values (
        v_voucher_id, p_khach_hang_id, p_uu_dai_id, v_ma_voucher,
        v_uu_dai.tieu_de, v_uu_dai.giam_gia, v_uu_dai.don_toi_thieu
    );

    return v_ma_voucher;
end;
$$;

-- ============================================================================
-- PHAN QUYEN TRUY CAP CHO DO AN MON HOC (AN TOAN DE 3 THANH VIEN TEST NGAY)
-- ============================================================================
alter table public.tai_khoan disable row level security;
alter table public.quan_an disable row level security;
alter table public.mon_an disable row level security;
alter table public.gio_hang disable row level security;
alter table public.uu_dai_eco disable row level security;
alter table public.chuyen_giao disable row level security;
alter table public.don_hang disable row level security;
alter table public.voucher_khach_hang disable row level security;
alter table public.chi_tiet_don_hang disable row level security;
alter table public.bao_cao_su_co disable row level security;
alter table public.thong_bao disable row level security;

grant usage on schema public to anon, authenticated;
grant all on all tables in schema public to anon, authenticated;
grant all on all sequences in schema public to anon, authenticated;
grant execute on function public.tai_xe_nhan_chuyen(text, text[]) to anon, authenticated;
grant execute on function public.tai_xe_giao_don(text, text, text, boolean) to anon, authenticated;
grant execute on function public.khach_doi_uu_dai_eco(text, text) to anon, authenticated;
