-- ============================================================================
-- FOODGO - SCHEMA CO SO DU LIEU DUNG CHUNG CHO CA 4 ACTOR (SUPABASE / POSTGRESQL)
-- Nhom 9 - LTTDTDD: Khach hang (Nho), Admin (Nho), Chu quan (Men), Tai xe (Duyen)
-- Cach dung: Copy toan bo file nay vao Supabase -> SQL Editor -> Run (1 lan duy nhat)
-- ============================================================================

-- 1. Bang TAI_KHOAN (dung chung cho ca 4 vai tro: KHACH_HANG, CHU_QUAN, TAI_XE, ADMIN)
create table if not exists public.tai_khoan (
    id text primary key,
    ho_ten text not null,
    so_dien_thoai text not null default '',
    email text unique not null,
    mat_khau text not null,
    vai_tro text not null check (vai_tro in ('KHACH_HANG', 'CHU_QUAN', 'TAI_XE', 'ADMIN')),
    trang_thai text not null default 'HOAT_DONG' check (trang_thai in ('HOAT_DONG', 'BI_KHOA', 'CHO_DUYET')),
    -- Thong tin Khach hang
    diem_eco integer not null default 0,
    -- Thong tin Tai xe
    dang_truc_tuyen boolean not null default false,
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

-- 2. Bang QUAN_AN (Chu quan quan ly, Khach hang xem, Admin duyet, Tai xe lay hang)
create table if not exists public.quan_an (
    id text primary key,
    chu_quan_id text references public.tai_khoan(id) on delete set null,
    ten_quan text not null,
    dia_chi text not null,
    so_dien_thoai text not null default '',
    vi_do double precision not null default 16.0678,
    kinh_do double precision not null default 108.2208,
    anh_url text not null default '',
    mo_ta text not null default '',
    danh_gia numeric(2,1) not null default 4.8,
    dang_mo_cua boolean not null default true,
    trang_thai text not null default 'HOAT_DONG' check (trang_thai in ('HOAT_DONG', 'CHO_DUYET', 'TAM_KHOA')),
    tao_luc timestamptz not null default now()
);

-- 3. Bang MON_AN (Chu quan them/sua/xoa, Khach hang chon vao gio)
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

-- 4. Bang CHUYEN_GIAO (Moi chuyen gom 1 don le hoac 2 don ghep cung quan)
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

-- 5. Bang DON_HANG (Bang trung tam ket noi xuyen suot 4 actor)
-- Vong doi trang_thai:
--   CHO_XAC_NHAN   -> Khach vua dat
--   DANG_CHUAN_BI  -> Chu quan da nhan va dang nau
--   CHO_TAI_XE     -> Chu quan xac nhan san sang (hien len danh sach de nghi cho Tai xe & Admin dieu phoi)
--   DA_NHAN_CHUYEN -> Tai xe da nhan chuyen (dang den quan)
--   DANG_LAY_HANG  -> Tai xe da den quan, dang kiem tra/lay hang
--   DANG_GIAO      -> Tai xe da lay hang, dang di giao cho khach
--   HOAN_THANH     -> Tai xe giao thanh cong (cap nhat thu nhap, doanh thu, diem Eco)
--   DA_HUY         -> Khach hoac Quan huy don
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
    thu_nhap_tai_xe integer not null default 15000 check (thu_nhap_tai_xe >= 0),
    phuong_thuc_thanh_toan text not null default 'TIEN_MAT'
        check (phuong_thuc_thanh_toan in ('TIEN_MAT', 'CHUYEN_KHOAN', 'VI_DIEN_TU')),
    da_thanh_toan boolean not null default false,
    da_thu_tien_mat boolean not null default false,
    khong_lay_nhua boolean not null default false,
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
    giao_luc timestamptz,
    tao_luc timestamptz not null default now(),
    cap_nhat_luc timestamptz not null default now()
);

-- 6. Bang CHI_TIET_DON_HANG (Tung mon trong don hang)
create table if not exists public.chi_tiet_don_hang (
    id bigserial primary key,
    don_hang_id text not null references public.don_hang(id) on delete cascade,
    mon_an_id text references public.mon_an(id) on delete set null,
    ten_mon text not null,
    so_luong integer not null check (so_luong > 0),
    don_gia integer not null check (don_gia >= 0)
);

-- 7. Bang BAO_CAO_SU_CO (Tai xe gui su co, Admin theo doi xu ly)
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

-- 8. Bang THONG_BAO (Dung chung cho ca 4 actor)
create table if not exists public.thong_bao (
    id text primary key,
    tai_khoan_id text not null references public.tai_khoan(id) on delete cascade,
    loai text not null check (loai in ('DE_NGHI', 'DANG_GIAO', 'HOAN_THANH', 'HUY', 'HE_THONG')),
    noi_dung text not null,
    ma_dich text not null default '',
    da_doc boolean not null default false,
    tao_luc timestamptz not null default now()
);

-- 9. Bang UU_DAI_ECO (Voucher doi diem Eco cho Khach hang)
create table if not exists public.uu_dai_eco (
    id text primary key,
    tieu_de text not null,
    mo_ta text not null default '',
    diem_can_doi integer not null check (diem_can_doi > 0),
    giam_gia integer not null check (giam_gia >= 0),
    con_hieu_luc boolean not null default true
);

-- Chi muc tang toc truy van cho app Android
create index if not exists idx_don_hang_trang_thai on public.don_hang (trang_thai);
create index if not exists idx_don_hang_tai_xe on public.don_hang (tai_xe_id, trang_thai);
create index if not exists idx_don_hang_chuyen on public.don_hang (chuyen_giao_id);
create index if not exists idx_don_hang_quan on public.don_hang (quan_id, trang_thai);
create index if not exists idx_don_hang_khach on public.don_hang (khach_hang_id, tao_luc desc);
create index if not exists idx_chuyen_giao_tai_xe on public.chuyen_giao (tai_xe_id, tao_luc desc);
create index if not exists idx_thong_bao_user on public.thong_bao (tai_khoan_id, tao_luc desc);

-- ============================================================================
-- HAM RPC CHONG NHAN TRUNG DON & CAP NHAT DONG BO GIUA CAC ACTOR
-- ============================================================================

-- RPC 1: Tai xe nhan chuyen (don le 1 don hoac chuyen ghep 2 don cung quan)
-- Dam bao 2 tai xe khong the nhan trung cung 1 don.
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

    -- Kiem tra tai xe khong co chuyen dang chay
    select exists(
        select 1 from public.chuyen_giao
        where tai_xe_id = p_tai_xe_id
          and buoc_giao in ('DEN_QUAN', 'LAY_HANG', 'GIAO_HANG')
    ) into v_dang_co_chuyen;

    if v_dang_co_chuyen then
        raise exception 'TAI_XE_DANG_CO_CHUYEN';
    end if;

    -- Khoa cac don dang CHO_TAI_XE (chua ai nhan hoac da duoc Admin gan dung cho tai xe nay)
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

    -- Tao thong bao cho Tai xe
    insert into public.thong_bao (id, tai_khoan_id, loai, noi_dung, ma_dich)
    values (
        'tb_nhan_' || v_chuyen_id,
        p_tai_xe_id,
        'DANG_GIAO',
        'Bạn đã nhận chuyến #' || v_ma_hien_thi || '. Hãy đến quán lấy hàng.',
        v_chuyen_id
    );

    return v_chuyen_id;
end;
$$;

-- RPC 2: Tai xe xac nhan giao thanh cong 1 don trong chuyen
-- Tu dong cong +50 diem Eco cho khach neu don khong lay dung cu nhua,
-- va tu dong dong chuyen neu day la don cuoi cung.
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
    v_con_chua_giao integer;
    v_tong_thu_ho integer;
    v_tong_thu_nhap integer;
    v_ma_cac_don text;
    v_hoan_thanh_chuyen boolean := false;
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

    update public.don_hang
    set trang_thai = 'HOAN_THANH',
        da_thu_tien_mat = case when da_thanh_toan then false else p_da_thu_tien_mat end,
        giao_luc = now(),
        cap_nhat_luc = now()
    where id = p_don_hang_id;

    -- Cong +50 diem Eco cho khach hang neu khong lay nhua
    if v_don.khong_lay_nhua and v_don.khach_hang_id is not null then
        update public.tai_khoan
        set diem_eco = diem_eco + 50
        where id = v_don.khach_hang_id;
    end if;

    -- Thong bao cho khach hang
    if v_don.khach_hang_id is not null then
        insert into public.thong_bao (id, tai_khoan_id, loai, noi_dung, ma_dich)
        values (
            'tb_kh_xong_' || p_don_hang_id || '_' || extract(epoch from clock_timestamp())::bigint,
            v_don.khach_hang_id,
            'HOAN_THANH',
            'Đơn hàng #' || p_don_hang_id || ' đã được giao thành công!' ||
                case when v_don.khong_lay_nhua then ' Bạn được cộng +50 điểm Eco.' else '' end,
            p_don_hang_id
        );
    end if;

    -- Kiem tra xem chuyen da giao xong tat ca cac don chua
    select count(*) into v_con_chua_giao
    from public.don_hang
    where chuyen_giao_id = p_chuyen_giao_id
      and trang_thai <> 'HOAN_THANH';

    select
        coalesce(sum(case when da_thu_tien_mat and not da_thanh_toan then tien_mon + phi_giao else 0 end), 0),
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

        insert into public.thong_bao (id, tai_khoan_id, loai, noi_dung, ma_dich)
        values (
            'tb_tx_xong_' || p_chuyen_giao_id,
            p_tai_xe_id,
            'HOAN_THANH',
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

-- ============================================================================
-- PHAN QUYEN TRUY CAP CHO DO AN MON HOC (AN TOAN DE 3 THANH VIEN TEST NGAY)
-- Luu y: Ban production that nen bat RLS + Supabase Auth JWT.
-- ============================================================================
alter table public.tai_khoan disable row level security;
alter table public.quan_an disable row level security;
alter table public.mon_an disable row level security;
alter table public.chuyen_giao disable row level security;
alter table public.don_hang disable row level security;
alter table public.chi_tiet_don_hang disable row level security;
alter table public.bao_cao_su_co disable row level security;
alter table public.thong_bao disable row level security;
alter table public.uu_dai_eco disable row level security;

grant usage on schema public to anon, authenticated;
grant all on all tables in schema public to anon, authenticated;
grant all on all sequences in schema public to anon, authenticated;
grant execute on function public.tai_xe_nhan_chuyen(text, text[]) to anon, authenticated;
grant execute on function public.tai_xe_giao_don(text, text, text, boolean) to anon, authenticated;
