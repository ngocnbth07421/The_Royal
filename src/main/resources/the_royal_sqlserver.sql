-- =====================================================================
-- THE ROYAL HOTEL MANAGEMENT SYSTEM
-- Microsoft SQL Server 2016+ | T-SQL | ERD 28 bang
-- Full Script: DDL + Trigger + Index + Seed Data
-- Script co the chay lai: tao database/bang neu thieu, migrate schema,
-- va chi seed du lieu mau khi bang vai_tro chua co du lieu.
-- =====================================================================

-- =====================================================================
-- PHAN 1: DDL — TAO 28 BANG
-- =====================================================================

USE master;
GO

IF DB_ID('THE_ROYAL') IS NULL
    BEGIN
        CREATE DATABASE THE_ROYAL;
    END;


USE THE_ROYAL;
GO

-- Cac bang chi duoc tao neu chua ton tai; du lieu hien co duoc giu lai.
GO
-- ---------------------------------------------------------------------
-- NHOM TAI KHOAN: vai_tro, nguoi_dung, nhan_vien, khach_hang
-- ---------------------------------------------------------------------
IF OBJECT_ID(N'dbo.vai_tro', N'U') IS NULL
BEGIN
CREATE TABLE vai_tro (
                         id_vai_tro  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                         ma_vai_tro  VARCHAR(30)   NOT NULL UNIQUE,
                         ten_vai_tro NVARCHAR(100) NOT NULL
);
END;

IF OBJECT_ID(N'dbo.nguoi_dung', N'U') IS NULL
BEGIN
CREATE TABLE nguoi_dung (
                         id_nguoi_dung BIGINT        IDENTITY(1,1) PRIMARY KEY,
                         email         VARCHAR(150)  NOT NULL UNIQUE,
                         mat_khau      VARCHAR(255)  NOT NULL,
                         id_vai_tro    BIGINT        NOT NULL REFERENCES vai_tro(id_vai_tro),
                         trang_thai    NVARCHAR(20)  NOT NULL DEFAULT N'Hoạt động'
                             CHECK (trang_thai IN (N'Hoạt động', N'Bị khóa', 'HOAT_DONG', 'BI_KHOA'))
);
END;

IF OBJECT_ID(N'dbo.nhan_vien', N'U') IS NULL
BEGIN
CREATE TABLE nhan_vien (
                           id_nhan_vien  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                           id_nguoi_dung BIGINT        NULL UNIQUE REFERENCES nguoi_dung(id_nguoi_dung),
                           id_vai_tro    BIGINT        NOT NULL,
                           ma_nhan_vien  VARCHAR(20)   NOT NULL UNIQUE,
                           ho_ten        NVARCHAR(150) NOT NULL,
                           so_dien_thoai VARCHAR(20),
                           ngay_vao_lam  DATE,
                           luong_co_ban  NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (luong_co_ban >= 0),
                           phu_cap       NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (phu_cap >= 0),
                           khau_tru      NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (khau_tru >= 0)
);
END;

IF OBJECT_ID(N'dbo.khach_hang', N'U') IS NULL
BEGIN
CREATE TABLE khach_hang (
                            id_khach_hang BIGINT        IDENTITY(1,1) PRIMARY KEY,
                            id_nguoi_dung BIGINT        NULL REFERENCES nguoi_dung(id_nguoi_dung),
                            ho_ten        NVARCHAR(150) NOT NULL,
                            so_dien_thoai VARCHAR(20),
                            email         VARCHAR(150),
                            trang_thai    NVARCHAR(20) NOT NULL DEFAULT ('HOAT_DONG'),
                            thoi_gian_tao DATETIME2 NOT NULL DEFAULT GETDATE()
);
END;


-- ---------------------------------------------------------------------
-- NHOM DANH MUC PHONG
-- ---------------------------------------------------------------------
IF OBJECT_ID(N'dbo.toa_nha', N'U') IS NULL
BEGIN
CREATE TABLE toa_nha (
                         id_toa_nha BIGINT        IDENTITY(1,1) PRIMARY KEY,
                         ma_toa_nha VARCHAR(5)    NOT NULL UNIQUE,
                         ten        NVARCHAR(100) NOT NULL
);
END;

IF OBJECT_ID(N'dbo.tang', N'U') IS NULL
BEGIN
CREATE TABLE tang (
                      id_tang    BIGINT IDENTITY(1,1) PRIMARY KEY,
                      id_toa_nha BIGINT NOT NULL REFERENCES toa_nha(id_toa_nha),
                      so_tang    INT    NOT NULL CHECK (so_tang > 0),
                      UNIQUE (id_toa_nha, so_tang)
);
END;

IF OBJECT_ID(N'dbo.hang_phong', N'U') IS NULL
BEGIN
CREATE TABLE hang_phong (
                            id_hang_phong BIGINT        IDENTITY(1,1) PRIMARY KEY,
                            ma_hang_phong VARCHAR(20)   NOT NULL UNIQUE,
                            mo_ta         NVARCHAR(255)
);
END;

IF OBJECT_ID(N'dbo.loai_giuong', N'U') IS NULL
BEGIN
CREATE TABLE loai_giuong (
                             id_loai_giuong BIGINT        IDENTITY(1,1) PRIMARY KEY,
                             ma_loai_giuong VARCHAR(20)   NOT NULL UNIQUE,
                             ten            NVARCHAR(100) NOT NULL,
                             suc_chua       INT           NOT NULL CHECK (suc_chua BETWEEN 1 AND 4)
);
END;

IF OBJECT_ID(N'dbo.loai_phong', N'U') IS NULL
BEGIN
CREATE TABLE loai_phong (
                            id_loai_phong  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                            id_hang_phong  BIGINT        NOT NULL REFERENCES hang_phong(id_hang_phong),
                            id_loai_giuong BIGINT        NOT NULL REFERENCES loai_giuong(id_loai_giuong),
                            ten            NVARCHAR(150) NOT NULL,
                            gia_moi_dem    NUMERIC(14,0) NOT NULL CHECK (gia_moi_dem > 0),
                            mo_ta          NVARCHAR(MAX),
                            UNIQUE (id_hang_phong, id_loai_giuong)
);
END;

IF OBJECT_ID(N'dbo.tien_nghi', N'U') IS NULL
BEGIN
CREATE TABLE tien_nghi (
                           id_tien_nghi  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                           ten_tien_nghi NVARCHAR(100) NOT NULL UNIQUE,
                           so_luong      INT           NOT NULL DEFAULT 1 CHECK (so_luong >= 0)
);
END;

IF OBJECT_ID(N'dbo.phong', N'U') IS NULL
BEGIN
CREATE TABLE phong (
                       id_phong       BIGINT        IDENTITY(1,1) PRIMARY KEY,
                       id_tang        BIGINT        NOT NULL REFERENCES tang(id_tang),
                       id_loai_phong  BIGINT        NOT NULL REFERENCES loai_phong(id_loai_phong),
                       ma_phong       VARCHAR(10)   NOT NULL UNIQUE,
                       hinh_anh_phong VARCHAR(500),
                       trang_thai     NVARCHAR(20)  NOT NULL DEFAULT N'Sẵn sàng'
                           CHECK (trang_thai IN (N'Sẵn sàng', N'Giữ chỗ', N'Đang ở', N'Cần dọn', N'Bảo trì')),
                       ghi_chu        NVARCHAR(255)
);
END;

-- Chuan hoa du lieu phong cu ve ten trang thai tieng Viet.
UPDATE dbo.phong
SET trang_thai = CASE trang_thai
    WHEN 'SAN_SANG' THEN N'Sẵn sàng'
    WHEN 'GIU_CHO' THEN N'Giữ chỗ'
    WHEN 'DANG_O' THEN N'Đang ở'
    WHEN 'CAN_DON' THEN N'Cần dọn'
    WHEN 'BAO_TRI' THEN N'Bảo trì'
    ELSE trang_thai
END
WHERE trang_thai IN ('SAN_SANG', 'GIU_CHO', 'DANG_O', 'CAN_DON', 'BAO_TRI');

IF OBJECT_ID(N'dbo.tien_nghi_phong', N'U') IS NULL
BEGIN
CREATE TABLE tien_nghi_phong (
                                 id_phong     BIGINT NOT NULL REFERENCES phong(id_phong) ON DELETE CASCADE,
                                 id_tien_nghi BIGINT NOT NULL REFERENCES tien_nghi(id_tien_nghi),
                                 PRIMARY KEY (id_phong, id_tien_nghi)
);
END;

-- ---------------------------------------------------------------------
-- NHOM KHUYEN MAI VA THANH VIEN
-- ---------------------------------------------------------------------
IF OBJECT_ID(N'dbo.hang_thanh_vien', N'U') IS NULL
BEGIN
CREATE TABLE hang_thanh_vien (
                                 id_hang_thanh_vien         BIGINT        IDENTITY(1,1) PRIMARY KEY,
                                 ma_hang_thanh_vien         VARCHAR(20)   NOT NULL UNIQUE,
                                 ten_hang_thanh_vien        NVARCHAR(50)  NOT NULL,
                                 so_dem_toi_thieu           INT           NOT NULL CHECK (so_dem_toi_thieu >= 0),
                                 muc_nap_toi_thieu          NUMERIC(14,0) NOT NULL CHECK (muc_nap_toi_thieu >= 0),
                                 phan_tram_giam_gia_phong   SMALLINT      NOT NULL CHECK (phan_tram_giam_gia_phong BETWEEN 0 AND 100),
                                 phan_tram_giam_gia_dich_vu SMALLINT      NOT NULL CHECK (phan_tram_giam_gia_dich_vu BETWEEN 0 AND 100)
);
END;

IF OBJECT_ID(N'dbo.ma_giam_gia', N'U') IS NULL
BEGIN
CREATE TABLE ma_giam_gia (
                             id_ma_giam_gia  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                             id_hang_thanh_vien BIGINT    NOT NULL REFERENCES hang_thanh_vien(id_hang_thanh_vien),
                             ma_giam_gia     VARCHAR(30)   NOT NULL UNIQUE,
                             loai_giam_gia   NVARCHAR(20)  NOT NULL CHECK (loai_giam_gia IN (N'Phần trăm', N'Số tiền', 'PHAN_TRAM', 'SO_TIEN')),
                             gia_tri         NUMERIC(14,2) NOT NULL CHECK (gia_tri > 0),
                             bat_dau_luc     DATETIME2     NOT NULL,
                             ket_thuc_luc    DATETIME2     NOT NULL,
                             so_luot_con_dung INT          NOT NULL DEFAULT 0 CHECK (so_luot_con_dung >= 0),
                             yeu_cau_tai_khoan_moi BIT NOT NULL DEFAULT 0,
                             chi_danh_cho_khach_duoc_cap BIT NOT NULL DEFAULT 0,
                             trang_thai      NVARCHAR(20)  NOT NULL DEFAULT N'Hoạt động'
                                 CHECK (trang_thai IN (N'Hoạt động', N'Ngưng', 'HOAT_DONG', 'NGUNG')),
                             CHECK (ket_thuc_luc > bat_dau_luc)
);
END;

IF OBJECT_ID(N'dbo.khach_hang_ma_giam_gia', N'U') IS NULL
BEGIN
CREATE TABLE khach_hang_ma_giam_gia (
                             id_khach_hang_ma_giam_gia BIGINT IDENTITY(1,1) PRIMARY KEY,
                             id_khach_hang BIGINT NOT NULL REFERENCES khach_hang(id_khach_hang),
                             id_ma_giam_gia BIGINT NOT NULL REFERENCES ma_giam_gia(id_ma_giam_gia),
                             thoi_gian_cap DATETIME2 NOT NULL DEFAULT GETDATE(),
                             trang_thai VARCHAR(20) NOT NULL DEFAULT 'CHO_SU_DUNG'
                                 CHECK (trang_thai IN ('CHO_SU_DUNG', 'DA_SU_DUNG', 'THU_HOI')),
                             CONSTRAINT UQ_khach_hang_ma_giam_gia UNIQUE (id_khach_hang, id_ma_giam_gia)
);
END;

IF OBJECT_ID(N'dbo.the_thanh_vien', N'U') IS NULL
BEGIN
CREATE TABLE the_thanh_vien (
                                id_the_thanh_vien  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                                id_khach_hang      BIGINT        NOT NULL UNIQUE REFERENCES khach_hang(id_khach_hang),
                                id_hang_thanh_vien BIGINT        NOT NULL REFERENCES hang_thanh_vien(id_hang_thanh_vien),
                                ma_qr              VARCHAR(64)   NOT NULL UNIQUE,
                                trang_thai         NVARCHAR(20)  NOT NULL DEFAULT N'Hoạt động'
                                    CHECK (trang_thai IN (N'Hoạt động', N'Ngừng hoạt động', 'HOAT_DONG', 'NGUNG_HOAT_DONG')),
                                so_du              NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (so_du >= 0),
                                kich_hoat_luc      DATETIME2     NOT NULL DEFAULT GETDATE(),
                                dong_the_luc       DATETIME2
);
END;

-- ---------------------------------------------------------------------
-- NHOM DAT PHONG
-- ---------------------------------------------------------------------
IF OBJECT_ID(N'dbo.dat_phong', N'U') IS NULL
BEGIN
CREATE TABLE dat_phong (
                           id_dat_phong         BIGINT        IDENTITY(1,1) PRIMARY KEY,
                           id_khach_hang        BIGINT        NOT NULL REFERENCES khach_hang(id_khach_hang),
                           id_ma_giam_gia       BIGINT        REFERENCES ma_giam_gia(id_ma_giam_gia),
                           ma_dat_phong         VARCHAR(20)   NOT NULL UNIQUE,
                           trang_thai           NVARCHAR(30)  NOT NULL DEFAULT N'Tạm giữ',
                           thoi_gian_nhan_phong DATETIME2     NOT NULL,
                           thoi_gian_tra_phong  DATETIME2     NOT NULL,
                           so_dem               INT           NOT NULL CHECK (so_dem >= 1),
                           tien_phong           NUMERIC(14,0) NOT NULL DEFAULT 0,
                           giam_gia             NUMERIC(14,0) NOT NULL DEFAULT 0,
                           phi_dich_vu          NUMERIC(14,0) NOT NULL DEFAULT 0,
                           tong_tien            NUMERIC(14,0) NOT NULL DEFAULT 0,
                           tien_coc             NUMERIC(14,0) NOT NULL DEFAULT 0,
                           tien_thanh_toan      NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (tien_thanh_toan >= 0),
                           CHECK (trang_thai IN (N'Tạm giữ', N'Chưa xác nhận', N'Đã xác nhận', N'Khách đang ở', N'Đã trả phòng', N'Đã hủy', N'Không đến', N'Không thành công', 'TAM_GIU', 'CHUA_XAC_NHAN', 'DA_XAC_NHAN', 'KHACH_DANG_O', 'DA_TRA_PHONG', 'DA_HUY', 'KHONG_DEN', 'KHONG_THANH_CONG')),
                           CHECK (thoi_gian_tra_phong > thoi_gian_nhan_phong)
);
END;

-- Khoang luu tru duoc tinh tu thoi gian nhan/tra cua don dat phong.
IF OBJECT_ID(N'dbo.dat_phong_chi_tiet', N'U') IS NULL
BEGIN
CREATE TABLE dat_phong_chi_tiet (
                                    id_dat_phong_chi_tiet BIGINT   IDENTITY(1,1) PRIMARY KEY,
                                    id_dat_phong          BIGINT   NOT NULL REFERENCES dat_phong(id_dat_phong) ON DELETE CASCADE,
                                    id_phong              BIGINT   NOT NULL REFERENCES phong(id_phong),
                                    so_nguoi_lon          INT      NOT NULL DEFAULT 1 CHECK (so_nguoi_lon >= 1),
                                    so_tre_em_duoi_6      INT      NOT NULL DEFAULT 0 CHECK (so_tre_em_duoi_6 BETWEEN 0 AND 2),
                                    so_tre_em_tu_6_tuoi   INT      NOT NULL DEFAULT 0 CHECK (so_tre_em_tu_6_tuoi >= 0),
                                    trang_thai            NVARCHAR(30) NOT NULL DEFAULT N'Tạm giữ'
                                        CHECK (trang_thai IN (N'Tạm giữ', N'Chưa xác nhận', N'Đã xác nhận', N'Khách đang ở', N'Đã trả phòng',
                                                              N'Đã hủy', N'Không đến', N'Không thành công',
                                                              'TAM_GIU', 'CHUA_XAC_NHAN', 'DA_XAC_NHAN', 'KHACH_DANG_O', 'DA_TRA_PHONG',
                                                              'DA_HUY', 'KHONG_DEN', 'KHONG_THANH_CONG')),
                                    thoi_gian_luu_tru     INT      NOT NULL CHECK (thoi_gian_luu_tru >= 1),
                                    thoi_gian_check_in    DATETIME2 NULL,
                                    thoi_gian_check_out   DATETIME2 NULL
);
END;

-- Giữ phòng tạm thời trong lúc khách hoàn tất thông tin đặt phòng (15 phút).
IF OBJECT_ID(N'dbo.giu_cho_phong', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.giu_cho_phong (
        id_giu_cho BIGINT IDENTITY(1,1) PRIMARY KEY,
        ma_phien NVARCHAR(100) NOT NULL,
        id_phong BIGINT NOT NULL REFERENCES dbo.phong(id_phong),
        thoi_gian_nhan DATETIME2 NOT NULL,
        thoi_gian_tra DATETIME2 NOT NULL,
        thoi_gian_het_han DATETIME2 NOT NULL,
        CONSTRAINT UQ_giu_cho_phong_phien_phong UNIQUE (ma_phien, id_phong),
        CONSTRAINT CK_giu_cho_phong_ngay CHECK (thoi_gian_tra > thoi_gian_nhan)
    );
END;

IF COL_LENGTH('dbo.dat_phong_chi_tiet','thoi_gian_check_in') IS NULL
    ALTER TABLE dbo.dat_phong_chi_tiet ADD thoi_gian_check_in DATETIME2 NULL;
IF COL_LENGTH('dbo.dat_phong_chi_tiet','thoi_gian_check_out') IS NULL
    ALTER TABLE dbo.dat_phong_chi_tiet ADD thoi_gian_check_out DATETIME2 NULL;
-- Đồng bộ các cột mà Hibernate dùng khi tải đặt phòng, dịch vụ và thanh toán.
IF COL_LENGTH('dbo.dat_phong_chi_tiet','thoi_gian_luu_tru') IS NULL
    ALTER TABLE dbo.dat_phong_chi_tiet ADD thoi_gian_luu_tru INT NULL;
IF COL_LENGTH('dbo.dat_phong_chi_tiet','phu_thu_nhan_phong') IS NULL
    ALTER TABLE dbo.dat_phong_chi_tiet ADD phu_thu_nhan_phong NUMERIC(14,0) NOT NULL CONSTRAINT DF_dat_phong_chi_tiet_phu_thu_nhan DEFAULT 0;
IF COL_LENGTH('dbo.dat_phong_chi_tiet','phu_thu_tra_phong') IS NULL
    ALTER TABLE dbo.dat_phong_chi_tiet ADD phu_thu_tra_phong NUMERIC(14,0) NOT NULL CONSTRAINT DF_dat_phong_chi_tiet_phu_thu_tra DEFAULT 0;
UPDATE ct SET thoi_gian_luu_tru = COALESCE(NULLIF(dp.so_dem, 0), 1)
FROM dbo.dat_phong_chi_tiet ct
JOIN dbo.dat_phong dp ON dp.id_dat_phong = ct.id_dat_phong
WHERE ct.thoi_gian_luu_tru IS NULL;
IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID(N'dbo.dat_phong_chi_tiet')
           AND name=N'thoi_gian_luu_tru' AND is_nullable=1)
    ALTER TABLE dbo.dat_phong_chi_tiet ALTER COLUMN thoi_gian_luu_tru INT NOT NULL;

IF OBJECT_ID(N'dbo.khach_luu_tru_chi_tiet', N'U') IS NULL
BEGIN
CREATE TABLE khach_luu_tru_chi_tiet (
                                        id_khach_luu_tru      BIGINT        IDENTITY(1,1) PRIMARY KEY,
                                        id_dat_phong_chi_tiet BIGINT        NOT NULL
                                            REFERENCES dat_phong_chi_tiet(id_dat_phong_chi_tiet) ON DELETE CASCADE,
                                        ho_ten                NVARCHAR(150) NOT NULL,
                                        ngay_sinh             DATE,
                                        quoc_tich             NVARCHAR(60),
                                        loai_giay_to          NVARCHAR(20)  NOT NULL DEFAULT N'CCCD'
                                            CHECK (loai_giay_to IN (N'CCCD', N'Hộ chiếu', N'Khác', N'Không có', 'CCCD', 'HO_CHIEU', 'KHAC', 'KHONG_CO')),
                                        so_giay_to            NVARCHAR(MAX),
                                        la_tre_em             BIT           NOT NULL DEFAULT 0
);
END;

-- ---------------------------------------------------------------------
-- NHOM LUU TRU VA DICH VU
-- ---------------------------------------------------------------------
IF OBJECT_ID(N'dbo.nhiem_vu_don_phong', N'U') IS NULL
BEGIN
CREATE TABLE nhiem_vu_don_phong (
                                    id_nhiem_vu           BIGINT IDENTITY(1,1) PRIMARY KEY,
                                    id_dat_phong_chi_tiet BIGINT NOT NULL REFERENCES dat_phong_chi_tiet(id_dat_phong_chi_tiet),
                                    id_nhan_vien          BIGINT REFERENCES nhan_vien(id_nhan_vien),
                                    loai_nhiem_vu         NVARCHAR(30) NOT NULL DEFAULT 'SAU_TRA_PHONG',
                                    trang_thai            NVARCHAR(25) NOT NULL DEFAULT N'Chờ xử lý'
                                        CHECK (trang_thai IN (N'Chờ xử lý', N'Đang làm', N'Hoàn thành', 'CHO_XU_LY', 'DANG_LAM', 'HOAN_THANH'))
);
END;

IF OBJECT_ID(N'dbo.lich_su_doi_phong', N'U') IS NULL
BEGIN
CREATE TABLE lich_su_doi_phong (
                                   id_lich_su_doi_phong  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                                   id_dat_phong_chi_tiet BIGINT        NOT NULL
                                       REFERENCES dat_phong_chi_tiet(id_dat_phong_chi_tiet),
                                   id_phong_cu           BIGINT        NOT NULL,
                                   id_phong_moi          BIGINT        NOT NULL,
                                   id_nguoi_tao          BIGINT        NULL,
                                   doi_luc               DATETIME2     NOT NULL DEFAULT GETDATE(),
                                   chenh_lech_gia        NUMERIC(14,0) NOT NULL DEFAULT 0,
                                   ly_do                 NVARCHAR(255),
                                   CONSTRAINT FK_lich_su_doi_phong_nguoi_tao FOREIGN KEY (id_nguoi_tao) REFERENCES nhan_vien(id_nhan_vien),
                                   CHECK (id_phong_cu <> id_phong_moi)
);
END;

IF OBJECT_ID(N'dbo.dich_vu', N'U') IS NULL
BEGIN
CREATE TABLE dich_vu (
                         id_dich_vu  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                         ma_dich_vu  VARCHAR(20)   NOT NULL UNIQUE,
                         ten_dich_vu NVARCHAR(150) NOT NULL,
                         danh_muc    NVARCHAR(50),
                         don_vi_tinh NVARCHAR(30)  NOT NULL DEFAULT N'lần',
                         don_gia     NUMERIC(14,0) NOT NULL CHECK (don_gia >= 0),
                         trang_thai  NVARCHAR(20)  NOT NULL DEFAULT N'Hoạt động'
                             CHECK (trang_thai IN (N'Hoạt động', N'Ngưng', 'HOAT_DONG', 'NGUNG'))
);
END;

IF OBJECT_ID(N'dbo.su_dung_dich_vu', N'U') IS NULL
BEGIN
CREATE TABLE su_dung_dich_vu (
                                 id_su_dung_dich_vu    BIGINT        IDENTITY(1,1) PRIMARY KEY,
                                 id_dat_phong_chi_tiet BIGINT        NOT NULL REFERENCES dat_phong_chi_tiet(id_dat_phong_chi_tiet),
                                 id_dich_vu            BIGINT        NOT NULL REFERENCES dich_vu(id_dich_vu),
                                 so_luong              NUMERIC(10,2) NOT NULL CHECK (so_luong > 0),
                                 thanh_tien            NUMERIC(14,0) NOT NULL CHECK (thanh_tien >= 0),
                                 tien_giam_gia         NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (tien_giam_gia >= 0),
                                 thoi_gian_su_dung     DATETIME2     NOT NULL DEFAULT GETDATE()
);
END;

-- Trạng thái sử dụng dịch vụ và liên kết nhiệm vụ dọn phòng.
IF COL_LENGTH(N'dbo.su_dung_dich_vu', N'trang_thai') IS NULL
    ALTER TABLE dbo.su_dung_dich_vu ADD trang_thai NVARCHAR(25) NOT NULL
        CONSTRAINT DF_su_dung_dich_vu_trang_thai DEFAULT 'DA_HOAN_THANH';
IF COL_LENGTH(N'dbo.nhiem_vu_don_phong', N'loai_nhiem_vu') IS NULL
    ALTER TABLE dbo.nhiem_vu_don_phong ADD loai_nhiem_vu NVARCHAR(30) NOT NULL
        CONSTRAINT DF_nhiem_vu_don_phong_loai DEFAULT 'SAU_TRA_PHONG';
IF COL_LENGTH(N'dbo.nhiem_vu_don_phong', N'id_su_dung_dich_vu') IS NULL
    ALTER TABLE dbo.nhiem_vu_don_phong ADD id_su_dung_dich_vu BIGINT NULL;
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name=N'FK_nhiem_vu_su_dung_dich_vu')
    ALTER TABLE dbo.nhiem_vu_don_phong ADD CONSTRAINT FK_nhiem_vu_su_dung_dich_vu
        FOREIGN KEY (id_su_dung_dich_vu) REFERENCES dbo.su_dung_dich_vu(id_su_dung_dich_vu);

-- ---------------------------------------------------------------------
-- NHOM HUY, THANH TOAN, DANH GIA
-- ---------------------------------------------------------------------
IF OBJECT_ID(N'dbo.lich_su_dat_phong', N'U') IS NULL
BEGIN
CREATE TABLE lich_su_dat_phong (
                                   id_lich_su_dat_phong BIGINT        IDENTITY(1,1) PRIMARY KEY,
                                   id_dat_phong         BIGINT        NOT NULL UNIQUE REFERENCES dat_phong(id_dat_phong),
                                   thoi_gian_dat_phong  DATETIME2     NOT NULL,
                                   so_tien_giao_dich    NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (so_tien_giao_dich >= 0),
                                   ghi_chu              NVARCHAR(500)
);
END;

IF OBJECT_ID(N'dbo.thanh_toan', N'U') IS NULL
BEGIN
CREATE TABLE thanh_toan (
                            id_thanh_toan          BIGINT        IDENTITY(1,1) PRIMARY KEY,
                            id_dat_phong           BIGINT        NOT NULL REFERENCES dat_phong(id_dat_phong),
                            id_the_thanh_vien      BIGINT        REFERENCES the_thanh_vien(id_the_thanh_vien),
                            phuong_thuc_thanh_toan NVARCHAR(20)   NOT NULL
                                CHECK (phuong_thuc_thanh_toan IN (N'Tiền mặt', N'VNPay', N'Thẻ', 'TIEN_MAT', 'VNPAY', 'THE')),
                            tien_thanh_toan        NUMERIC(14,0) NOT NULL CHECK (tien_thanh_toan > 0),
                            trang_thai             NVARCHAR(25)   NOT NULL DEFAULT N'Chờ xử lý'
                                CHECK (trang_thai IN (N'Chờ xử lý', N'Thành công', N'Thất bại', N'Đã hoàn', 'CHO_XU_LY', 'THANH_CONG', 'THAT_BAI', 'DA_HOAN')),
    -- Neu phuong_thuc = 'THE' thi bat buoc phai co id_the_thanh_vien
                            CHECK (phuong_thuc_thanh_toan NOT IN (N'Thẻ', 'THE') OR id_the_thanh_vien IS NOT NULL)
);
END;

IF OBJECT_ID(N'dbo.hoa_don', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.hoa_don (
        id_hoa_don BIGINT IDENTITY(1,1) PRIMARY KEY,
        id_dat_phong BIGINT NOT NULL UNIQUE REFERENCES dbo.dat_phong(id_dat_phong),
        thoi_gian_lap DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        tien_phong NUMERIC(14,0) NOT NULL DEFAULT 0,
        giam_gia NUMERIC(14,0) NOT NULL DEFAULT 0,
        phi_dich_vu NUMERIC(14,0) NOT NULL DEFAULT 0,
        tong_tien NUMERIC(14,0) NOT NULL DEFAULT 0,
        da_thanh_toan NUMERIC(14,0) NOT NULL DEFAULT 0,
        con_phai_tra NUMERIC(14,0) NOT NULL DEFAULT 0,
        ghi_chu NVARCHAR(255) NOT NULL DEFAULT N'Hóa đơn không cộng thuế VAT 10%; tiền cọc và các khoản đã thanh toán được trừ khỏi tổng tiền.'
    );
END;

-- Luu thoi diem ghi nhan giao dich de tong hop doanh thu theo ngay/thang/quy/nam.
IF COL_LENGTH('dbo.thanh_toan','thoi_gian_thanh_toan') IS NULL
    EXEC sys.sp_executesql N'ALTER TABLE dbo.thanh_toan ADD thoi_gian_thanh_toan DATETIME2 NULL;';
EXEC sys.sp_executesql N'
    UPDATE tt
    SET thoi_gian_thanh_toan = COALESCE(dp.thoi_gian_tra_phong, SYSDATETIME())
    FROM dbo.thanh_toan tt
    LEFT JOIN dbo.dat_phong dp ON dp.id_dat_phong = tt.id_dat_phong
    WHERE tt.thoi_gian_thanh_toan IS NULL;';
IF EXISTS (SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID(N'dbo.thanh_toan') AND name=N'thoi_gian_thanh_toan' AND is_nullable=1)
    EXEC sys.sp_executesql N'ALTER TABLE dbo.thanh_toan ALTER COLUMN thoi_gian_thanh_toan DATETIME2 NOT NULL;';
IF NOT EXISTS (
    SELECT 1 FROM sys.default_constraints dc
    JOIN sys.columns c ON c.default_object_id=dc.object_id
    WHERE dc.parent_object_id=OBJECT_ID(N'dbo.thanh_toan') AND c.name=N'thoi_gian_thanh_toan'
)
    EXEC sys.sp_executesql N'ALTER TABLE dbo.thanh_toan ADD CONSTRAINT DF_thanh_toan_thoi_gian DEFAULT SYSDATETIME() FOR thoi_gian_thanh_toan;';

IF OBJECT_ID(N'dbo.danh_gia', N'U') IS NULL
BEGIN
CREATE TABLE danh_gia (
                          id_danh_gia   BIGINT   IDENTITY(1,1) PRIMARY KEY,
                          id_phong      BIGINT   NOT NULL REFERENCES phong(id_phong),
                          id_khach_hang BIGINT   NOT NULL REFERENCES khach_hang(id_khach_hang),
                          diem_danh_gia SMALLINT NOT NULL CHECK (diem_danh_gia BETWEEN 1 AND 5),
                          binh_luan     NVARCHAR(MAX),
                          bi_an         BIT      NOT NULL DEFAULT 0,
                          ly_do_an      NVARCHAR(255)
);
END;

-- ---------------------------------------------------------------------
-- NHOM NHAN SU VA THU CHI
-- ---------------------------------------------------------------------
IF OBJECT_ID(N'dbo.bang_luong', N'U') IS NULL
BEGIN
CREATE TABLE bang_luong (
                            id_bang_luong  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                            id_nhan_vien   BIGINT        NOT NULL REFERENCES nhan_vien(id_nhan_vien),
                            thoi_gian_nhan DATE          NOT NULL,
                            luong_co_ban   NUMERIC(14,0) NOT NULL,
                            phu_cap        NUMERIC(14,0) NOT NULL DEFAULT 0,
                            khau_tru       NUMERIC(14,0) NOT NULL DEFAULT 0,
                            luong_tong     NUMERIC(14,0) NOT NULL,
                            trang_thai     NVARCHAR(25)   NOT NULL DEFAULT N'Chờ cập nhật'
                                CHECK (trang_thai IN (N'Chờ cập nhật', N'Đã xác nhận', 'CHO_CAP_NHAT', 'DA_XAC_NHAN')),
                            CHECK (luong_tong = luong_co_ban + phu_cap - khau_tru)
);
END;

IF OBJECT_ID(N'dbo.danh_muc_chi', N'U') IS NULL
BEGIN
CREATE TABLE danh_muc_chi (
                              id_danh_muc  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                              ten_danh_muc NVARCHAR(100) NOT NULL UNIQUE,
                              loai_chi_phi NVARCHAR(25)   NOT NULL
                                  CHECK (loai_chi_phi IN (N'Nhân sự', N'Vật tư', N'Khác', N'Vận hành', 'NHAN_SU', 'VAT_TU', 'KHAC', 'VAN_HANH')),
                              so_tien      NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (so_tien >= 0),
                              ghi_chu      NVARCHAR(255)
);
END;

IF OBJECT_ID(N'dbo.bang_thu_chi', N'U') IS NULL
BEGIN
CREATE TABLE bang_thu_chi (
                              id_thu_chi    BIGINT        IDENTITY(1,1) PRIMARY KEY,
                              id_danh_muc   BIGINT        NOT NULL REFERENCES danh_muc_chi(id_danh_muc),
                              id_bang_luong BIGINT        REFERENCES bang_luong(id_bang_luong),
                              thoi_gian     DATETIME2     NOT NULL DEFAULT GETDATE(),
                              doanh_thu     NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (doanh_thu >= 0),
                              ghi_chu       NVARCHAR(255)
);
END;

IF OBJECT_ID(N'dbo.tai_khoan_tai_chinh', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.tai_khoan_tai_chinh (
        id_tai_khoan BIGINT IDENTITY(1,1) PRIMARY KEY,
        ma_tai_khoan VARCHAR(30) NOT NULL UNIQUE,
        ten_tai_khoan NVARCHAR(120) NOT NULL,
        loai_tai_khoan VARCHAR(20) NOT NULL CHECK (loai_tai_khoan IN ('TIEN_MAT','NGAN_HANG')),
        ten_ngan_hang NVARCHAR(100) NULL,
        so_tai_khoan VARCHAR(50) NULL,
        so_du_dau_ky NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (so_du_dau_ky >= 0),
        trang_thai VARCHAR(20) NOT NULL DEFAULT 'HOAT_DONG' CHECK (trang_thai IN ('HOAT_DONG','BI_KHOA')),
        tao_luc DATETIME2 NOT NULL DEFAULT SYSDATETIME()
    );
END;

IF OBJECT_ID(N'dbo.giao_dich_quy', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.giao_dich_quy (
        id_giao_dich_quy BIGINT IDENTITY(1,1) PRIMARY KEY,
        id_tai_khoan BIGINT NOT NULL REFERENCES dbo.tai_khoan_tai_chinh(id_tai_khoan),
        loai_giao_dich VARCHAR(10) NOT NULL CHECK (loai_giao_dich IN ('THU','CHI')),
        so_tien NUMERIC(14,0) NOT NULL CHECK (so_tien > 0),
        thoi_gian DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        ghi_chu NVARCHAR(255) NOT NULL
    );
END;

IF NOT EXISTS (SELECT 1 FROM dbo.tai_khoan_tai_chinh WHERE ma_tai_khoan='CASH-001')
    INSERT INTO dbo.tai_khoan_tai_chinh(ma_tai_khoan,ten_tai_khoan,loai_tai_khoan,so_du_dau_ky,trang_thai)
    VALUES ('CASH-001',N'Quỹ tiền mặt tại quầy','TIEN_MAT',0,'HOAT_DONG');

-- =====================================================================
-- MIGRATION: CAP NHAT SCHEMA CU MA KHONG XOA DU LIEU
-- Duoc chay tu dong trong script tong; cac thay doi co dieu kien de chay lap lai.
-- =====================================================================
USE THE_ROYAL;
GO
SET XACT_ABORT ON;
BEGIN TRANSACTION;

IF OBJECT_ID('dbo.khach_hang','U') IS NULL OR OBJECT_ID('dbo.dat_phong','U') IS NULL
   OR OBJECT_ID('dbo.ma_giam_gia','U') IS NULL OR OBJECT_ID('dbo.lich_su_dat_phong','U') IS NULL
   OR OBJECT_ID('dbo.bang_thu_chi','U') IS NULL OR OBJECT_ID('dbo.hang_thanh_vien','U') IS NULL
    THROW 51000, 'THE_ROYAL base schema is incomplete; initialize the application schema first.', 1;

-- Sua email admin seed cu bi thieu @gmail de luong quen mat khau tim thay tai khoan.
IF EXISTS (SELECT 1 FROM dbo.nguoi_dung WHERE email='ngocnbth07421.com')
   AND NOT EXISTS (SELECT 1 FROM dbo.nguoi_dung WHERE email='ngocnbth07421@gmail.com')
    UPDATE dbo.nguoi_dung SET email='ngocnbth07421@gmail.com' WHERE email='ngocnbth07421.com';

DECLARE @table sysname, @column sysname, @sql nvarchar(max), @constraint sysname;
DECLARE obsolete_fk CURSOR LOCAL FAST_FORWARD FOR
    SELECT v.table_name,v.column_name FROM (VALUES
        ('bang_thu_chi','id_nguoi_tao'),('dat_phong','id_nguoi_tao'),
        ('lich_su_dat_phong','id_nguoi_huy'),('lich_su_dat_phong','id_ma_giam_gia'),
        ('lich_su_doi_phong','id_nguoi_tao'),('lich_su_doi_phong','id_phong_cu'),
        ('lich_su_doi_phong','id_phong_moi'),('nhiem_vu_don_phong','id_phong'),
        ('nhan_vien','id_vai_tro'),('danh_gia','id_dat_phong')
    ) v(table_name,column_name);
OPEN obsolete_fk;
FETCH NEXT FROM obsolete_fk INTO @table,@column;
WHILE @@FETCH_STATUS=0
BEGIN
    WHILE 1=1
    BEGIN
        SELECT TOP(1) @constraint=fk.name
        FROM sys.foreign_keys fk
        JOIN sys.foreign_key_columns fkc ON fkc.constraint_object_id=fk.object_id
        JOIN sys.columns c ON c.object_id=fkc.parent_object_id AND c.column_id=fkc.parent_column_id
        WHERE fk.parent_object_id=OBJECT_ID('dbo.'+@table) AND c.name=@column;
        IF @constraint IS NULL BREAK;
        SET @sql=N'ALTER TABLE dbo.'+QUOTENAME(@table)+N' DROP CONSTRAINT '+QUOTENAME(@constraint)+N';';
        EXEC sp_executesql @sql;
        SET @constraint=NULL;
    END;
    FETCH NEXT FROM obsolete_fk INTO @table,@column;
END;
CLOSE obsolete_fk;
DEALLOCATE obsolete_fk;

IF COL_LENGTH('dbo.bang_thu_chi','id_nguoi_tao') IS NOT NULL ALTER TABLE dbo.bang_thu_chi DROP COLUMN id_nguoi_tao;
IF COL_LENGTH('dbo.dat_phong','id_nguoi_tao') IS NOT NULL ALTER TABLE dbo.dat_phong DROP COLUMN id_nguoi_tao;
IF COL_LENGTH('dbo.dat_phong','thue_vat') IS NOT NULL
BEGIN
    SELECT @constraint=dc.name FROM sys.default_constraints dc
    JOIN sys.columns c ON c.default_object_id=dc.object_id
    WHERE dc.parent_object_id=OBJECT_ID('dbo.dat_phong') AND c.name='thue_vat';
    IF @constraint IS NOT NULL
    BEGIN
        SET @sql=N'ALTER TABLE dbo.dat_phong DROP CONSTRAINT '+QUOTENAME(@constraint)+N';';
        EXEC sp_executesql @sql;
        SET @constraint=NULL;
    END;
    ALTER TABLE dbo.dat_phong DROP COLUMN thue_vat;
END;
IF COL_LENGTH('dbo.lich_su_dat_phong','id_nguoi_huy') IS NOT NULL ALTER TABLE dbo.lich_su_dat_phong DROP COLUMN id_nguoi_huy;
IF COL_LENGTH('dbo.lich_su_dat_phong','id_ma_giam_gia') IS NOT NULL ALTER TABLE dbo.lich_su_dat_phong DROP COLUMN id_ma_giam_gia;
IF OBJECT_ID('dbo.lich_su_doi_phong','U') IS NOT NULL AND COL_LENGTH('dbo.lich_su_doi_phong','id_nguoi_tao') IS NULL
    ALTER TABLE dbo.lich_su_doi_phong ADD id_nguoi_tao BIGINT NULL;
IF OBJECT_ID('dbo.lich_su_doi_phong','U') IS NOT NULL AND NOT EXISTS (
    SELECT 1
    FROM sys.foreign_key_columns fkc
    JOIN sys.columns c ON c.object_id=fkc.parent_object_id AND c.column_id=fkc.parent_column_id
    WHERE fkc.parent_object_id=OBJECT_ID('dbo.lich_su_doi_phong') AND c.name='id_nguoi_tao'
)
    ALTER TABLE dbo.lich_su_doi_phong ADD CONSTRAINT FK_lich_su_doi_phong_nguoi_tao
        FOREIGN KEY (id_nguoi_tao) REFERENCES dbo.nhan_vien(id_nhan_vien);
IF COL_LENGTH('dbo.nhiem_vu_don_phong','id_phong') IS NOT NULL ALTER TABLE dbo.nhiem_vu_don_phong DROP COLUMN id_phong;

-- Chuyen danh gia tu don dat sang phong cu the truoc khi bo khoa cu.
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL AND COL_LENGTH('dbo.danh_gia','id_dat_phong') IS NOT NULL
BEGIN
    IF COL_LENGTH('dbo.danh_gia','id_phong') IS NULL
        EXEC sys.sp_executesql N'ALTER TABLE dbo.danh_gia ADD id_phong BIGINT NULL;';
    EXEC sys.sp_executesql N'
        UPDATE dg SET id_phong=room.id_phong
        FROM dbo.danh_gia dg
        CROSS APPLY (SELECT TOP(1) dpc.id_phong FROM dbo.dat_phong_chi_tiet dpc
                     WHERE dpc.id_dat_phong=dg.id_dat_phong ORDER BY dpc.id_dat_phong_chi_tiet) room
        WHERE dg.id_phong IS NULL;
        IF EXISTS (SELECT 1 FROM dbo.danh_gia WHERE id_phong IS NULL)
            THROW 51002, ''Cannot migrate reviews because a reviewed reservation has no room detail.'', 1;';
    DECLARE @uq_review sysname;
    WHILE 1=1
    BEGIN
        SELECT TOP(1) @uq_review=kc.name
        FROM sys.key_constraints kc
        JOIN sys.index_columns ic ON ic.object_id=kc.parent_object_id AND ic.index_id=kc.unique_index_id
        JOIN sys.columns c ON c.object_id=ic.object_id AND c.column_id=ic.column_id
        WHERE kc.parent_object_id=OBJECT_ID('dbo.danh_gia') AND kc.type='UQ' AND c.name='id_dat_phong';
        IF @uq_review IS NULL BREAK;
        SET @sql=N'ALTER TABLE dbo.danh_gia DROP CONSTRAINT '+QUOTENAME(@uq_review)+N';';
        EXEC sys.sp_executesql @sql;
        SET @uq_review=NULL;
    END;
    EXEC sys.sp_executesql N'ALTER TABLE dbo.danh_gia DROP COLUMN id_dat_phong;';
    EXEC sys.sp_executesql N'ALTER TABLE dbo.danh_gia ALTER COLUMN id_phong BIGINT NOT NULL;';
END;
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL AND NOT EXISTS (
    SELECT 1 FROM sys.foreign_key_columns fkc
    JOIN sys.columns c ON c.object_id=fkc.parent_object_id AND c.column_id=fkc.parent_column_id
    WHERE fkc.parent_object_id=OBJECT_ID('dbo.danh_gia') AND c.name='id_phong'
)
    EXEC sys.sp_executesql N'ALTER TABLE dbo.danh_gia ADD CONSTRAINT FK_danh_gia_phong FOREIGN KEY(id_phong) REFERENCES dbo.phong(id_phong);';

IF COL_LENGTH('dbo.khach_hang','thoi_gian_tao') IS NULL
    ALTER TABLE dbo.khach_hang ADD thoi_gian_tao DATETIME2 NOT NULL CONSTRAINT DF_khach_hang_thoi_gian_tao DEFAULT ('2000-01-01');
IF COL_LENGTH('dbo.khach_hang','trang_thai') IS NULL
    ALTER TABLE dbo.khach_hang ADD trang_thai NVARCHAR(20) NOT NULL CONSTRAINT DF_khach_hang_trang_thai DEFAULT ('HOAT_DONG');
SELECT @constraint=dc.name FROM sys.default_constraints dc
JOIN sys.columns c ON c.default_object_id=dc.object_id
WHERE dc.parent_object_id=OBJECT_ID('dbo.khach_hang') AND c.name='thoi_gian_tao';
IF @constraint IS NOT NULL
BEGIN
    SET @sql=N'ALTER TABLE dbo.khach_hang DROP CONSTRAINT '+QUOTENAME(@constraint)+N';';
    EXEC sp_executesql @sql;
    SET @constraint=NULL;
END;
ALTER TABLE dbo.khach_hang ADD CONSTRAINT DF_khach_hang_thoi_gian_tao DEFAULT GETDATE() FOR thoi_gian_tao;

-- Cho phep nhieu khach vang lai (id_nguoi_dung NULL), van giu moi tai khoan chi gan mot khach hang.
DECLARE @kh_user_uq sysname, @kh_user_uq_sql nvarchar(max);
WHILE 1 = 1
BEGIN
    SELECT TOP (1) @kh_user_uq = kc.name
    FROM sys.key_constraints kc
    JOIN sys.index_columns ic ON ic.object_id = kc.parent_object_id AND ic.index_id = kc.unique_index_id
    JOIN sys.columns c ON c.object_id = ic.object_id AND c.column_id = ic.column_id
    WHERE kc.parent_object_id = OBJECT_ID('dbo.khach_hang')
      AND kc.type = 'UQ'
      AND c.name = 'id_nguoi_dung'
      AND NOT EXISTS (
          SELECT 1 FROM sys.index_columns ix
          JOIN sys.columns cx ON cx.object_id = ix.object_id AND cx.column_id = ix.column_id
          WHERE ix.object_id = kc.parent_object_id AND ix.index_id = kc.unique_index_id
            AND ix.key_ordinal > 1
      );
    IF @kh_user_uq IS NULL BREAK;
    SET @kh_user_uq_sql = N'ALTER TABLE dbo.khach_hang DROP CONSTRAINT ' + QUOTENAME(@kh_user_uq) + N';';
    EXEC sys.sp_executesql @kh_user_uq_sql;
    SET @kh_user_uq = NULL;
END;
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes i
    WHERE i.object_id = OBJECT_ID('dbo.khach_hang')
      AND i.name = 'UX_khach_hang_id_nguoi_dung_not_null'
)
    CREATE UNIQUE INDEX UX_khach_hang_id_nguoi_dung_not_null
        ON dbo.khach_hang(id_nguoi_dung) WHERE id_nguoi_dung IS NOT NULL;

IF COL_LENGTH('dbo.dat_phong','trang_thai') IS NULL
BEGIN
    ALTER TABLE dbo.dat_phong ADD trang_thai NVARCHAR(30) NOT NULL CONSTRAINT DF_dat_phong_trang_thai DEFAULT N'Tạm giữ';
    IF OBJECT_ID('dbo.dat_phong_chi_tiet','U') IS NOT NULL
        UPDATE dp SET trang_thai=s.trang_thai
        FROM dbo.dat_phong dp
        CROSS APPLY (SELECT TOP(1) dpc.trang_thai FROM dbo.dat_phong_chi_tiet dpc
                     WHERE dpc.id_dat_phong=dp.id_dat_phong ORDER BY dpc.id_dat_phong_chi_tiet) s;
END;
DECLARE @statusCheckName sysname, @statusCheckTable sysname, @statusCheckSql nvarchar(max);
DECLARE status_check_cursor CURSOR LOCAL FAST_FORWARD FOR
    SELECT cc.name, OBJECT_SCHEMA_NAME(cc.parent_object_id)+'.'+OBJECT_NAME(cc.parent_object_id)
    FROM sys.check_constraints cc
    WHERE cc.parent_object_id IN (OBJECT_ID('dbo.dat_phong'), OBJECT_ID('dbo.dat_phong_chi_tiet'))
      AND cc.definition LIKE '%trang_thai%';
OPEN status_check_cursor;
FETCH NEXT FROM status_check_cursor INTO @statusCheckName, @statusCheckTable;
WHILE @@FETCH_STATUS = 0
BEGIN
    SET @statusCheckSql = N'ALTER TABLE '+@statusCheckTable+N' DROP CONSTRAINT '+QUOTENAME(@statusCheckName)+N';';
    EXEC sys.sp_executesql @statusCheckSql;
    FETCH NEXT FROM status_check_cursor INTO @statusCheckName, @statusCheckTable;
END;
CLOSE status_check_cursor;
DEALLOCATE status_check_cursor;
ALTER TABLE dbo.dat_phong WITH CHECK ADD CONSTRAINT CK_dat_phong_trang_thai CHECK
    (trang_thai IN (N'Tạm giữ',N'Chưa xác nhận',N'Đã xác nhận',N'Khách đang ở',N'Đã trả phòng',N'Đã hủy',N'Không đến',N'Không thành công',
                    'TAM_GIU','CHUA_XAC_NHAN','DA_XAC_NHAN','KHACH_DANG_O','DA_TRA_PHONG','DA_HUY','KHONG_DEN','KHONG_THANH_CONG'));
ALTER TABLE dbo.dat_phong_chi_tiet WITH CHECK ADD CONSTRAINT CK_dat_phong_chi_tiet_trang_thai CHECK
    (trang_thai IN (N'Tạm giữ',N'Chưa xác nhận',N'Đã xác nhận',N'Khách đang ở',N'Đã trả phòng',N'Đã hủy',N'Không đến',N'Không thành công',
                    'TAM_GIU','CHUA_XAC_NHAN','DA_XAC_NHAN','KHACH_DANG_O','DA_TRA_PHONG','DA_HUY','KHONG_DEN','KHONG_THANH_CONG'));
-- Các đơn cũ ở trạng thái Tạm giữ thực chất là đơn đã tạo, chuyển sang Chưa xác nhận.
UPDATE dbo.dat_phong SET trang_thai=N'Chưa xác nhận' WHERE trang_thai IN (N'Tạm giữ','TAM_GIU','CHO_COC');
UPDATE dbo.dat_phong_chi_tiet SET trang_thai=N'Chưa xác nhận' WHERE trang_thai IN (N'Tạm giữ','TAM_GIU','CHO_COC');

IF COL_LENGTH('dbo.lich_su_dat_phong','so_tien_hoan') IS NOT NULL
   AND COL_LENGTH('dbo.lich_su_dat_phong','so_tien_giao_dich') IS NULL
    EXEC sys.sp_rename 'dbo.lich_su_dat_phong.so_tien_hoan','so_tien_giao_dich','COLUMN';
IF COL_LENGTH('dbo.lich_su_dat_phong','so_tien_giao_dich') IS NULL
    ALTER TABLE dbo.lich_su_dat_phong ADD so_tien_giao_dich NUMERIC(14,0) NOT NULL CONSTRAINT DF_lich_su_so_tien_giao_dich DEFAULT 0 CHECK (so_tien_giao_dich>=0);
IF COL_LENGTH('dbo.lich_su_dat_phong','thoi_gian_dat_phong') IS NULL ALTER TABLE dbo.lich_su_dat_phong ADD thoi_gian_dat_phong DATETIME2 NULL;
DECLARE @lsDpCreatedAtConstraint sysname, @lsDpCreatedAtSql nvarchar(max);
IF COL_LENGTH('dbo.dat_phong','thoi_gian_tao') IS NOT NULL
    EXEC sys.sp_executesql N'
        UPDATE ls SET thoi_gian_dat_phong = dp.thoi_gian_tao
        FROM dbo.lich_su_dat_phong ls
        JOIN dbo.dat_phong dp ON dp.id_dat_phong = ls.id_dat_phong
        WHERE dp.thoi_gian_tao IS NOT NULL;';
UPDATE ls SET thoi_gian_dat_phong=COALESCE(ls.thoi_gian_dat_phong,dp.thoi_gian_nhan_phong,GETDATE())
FROM dbo.lich_su_dat_phong ls JOIN dbo.dat_phong dp ON dp.id_dat_phong=ls.id_dat_phong
WHERE ls.thoi_gian_dat_phong IS NULL;
ALTER TABLE dbo.lich_su_dat_phong ALTER COLUMN thoi_gian_dat_phong DATETIME2 NOT NULL;
IF COL_LENGTH('dbo.lich_su_dat_phong','ghi_chu') IS NOT NULL ALTER TABLE dbo.lich_su_dat_phong ALTER COLUMN ghi_chu NVARCHAR(500) NULL;

-- Backfill mot moc thoi gian vao lich su cho cac don cu chua co ban ghi.
IF COL_LENGTH('dbo.dat_phong','thoi_gian_tao') IS NOT NULL
    EXEC sys.sp_executesql N'
        INSERT INTO dbo.lich_su_dat_phong(id_dat_phong, thoi_gian_dat_phong, so_tien_giao_dich, ghi_chu)
        SELECT dp.id_dat_phong, COALESCE(dp.thoi_gian_tao, dp.thoi_gian_nhan_phong, SYSDATETIME()), 0, N''Đơn đặt phòng được tạo''
        FROM dbo.dat_phong dp
        WHERE NOT EXISTS (SELECT 1 FROM dbo.lich_su_dat_phong ls WHERE ls.id_dat_phong = dp.id_dat_phong);';
ELSE
    INSERT INTO dbo.lich_su_dat_phong(id_dat_phong, thoi_gian_dat_phong, so_tien_giao_dich, ghi_chu)
    SELECT dp.id_dat_phong, COALESCE(dp.thoi_gian_nhan_phong, SYSDATETIME()), 0, N'Đơn đặt phòng được tạo'
    FROM dbo.dat_phong dp
    WHERE NOT EXISTS (SELECT 1 FROM dbo.lich_su_dat_phong ls WHERE ls.id_dat_phong = dp.id_dat_phong);

IF COL_LENGTH('dbo.dat_phong','thoi_gian_tao') IS NOT NULL
BEGIN
    SELECT @lsDpCreatedAtConstraint = dc.name
    FROM sys.default_constraints dc
    JOIN sys.columns c ON c.default_object_id = dc.object_id
    WHERE dc.parent_object_id = OBJECT_ID('dbo.dat_phong') AND c.name = 'thoi_gian_tao';
    IF @lsDpCreatedAtConstraint IS NOT NULL
    BEGIN
        SET @lsDpCreatedAtSql = N'ALTER TABLE dbo.dat_phong DROP CONSTRAINT ' + QUOTENAME(@lsDpCreatedAtConstraint) + N';';
        EXEC sys.sp_executesql @lsDpCreatedAtSql;
        SET @lsDpCreatedAtConstraint = NULL;
    END;
    ALTER TABLE dbo.dat_phong DROP COLUMN thoi_gian_tao;
END;

-- Dat thoi gian luu tru theo so dem cua don dat phong va bo cac cot ngay cu.
IF OBJECT_ID('dbo.dat_phong_chi_tiet','U') IS NOT NULL
BEGIN
    IF COL_LENGTH('dbo.dat_phong_chi_tiet','thoi_gian_luu_tru') IS NULL
        EXEC sys.sp_executesql N'ALTER TABLE dbo.dat_phong_chi_tiet ADD thoi_gian_luu_tru INT NULL;';
    EXEC sys.sp_executesql N'
        UPDATE dpc SET thoi_gian_luu_tru=COALESCE(NULLIF(dp.so_dem,0),1)
        FROM dbo.dat_phong_chi_tiet dpc JOIN dbo.dat_phong dp ON dp.id_dat_phong=dpc.id_dat_phong
        WHERE dpc.thoi_gian_luu_tru IS NULL;
        ALTER TABLE dbo.dat_phong_chi_tiet ALTER COLUMN thoi_gian_luu_tru INT NOT NULL;';
    DECLARE @check_old_date sysname;
    WHILE 1=1
    BEGIN
        SELECT TOP(1) @check_old_date=cc.name FROM sys.check_constraints cc
        WHERE cc.parent_object_id=OBJECT_ID('dbo.dat_phong_chi_tiet')
          AND (cc.definition LIKE '%ngay_nhan%' OR cc.definition LIKE '%ngay_tra%');
        IF @check_old_date IS NULL BREAK;
        SET @sql=N'ALTER TABLE dbo.dat_phong_chi_tiet DROP CONSTRAINT '+QUOTENAME(@check_old_date)+N';';
        EXEC sys.sp_executesql @sql;
        SET @check_old_date=NULL;
    END;
    IF COL_LENGTH('dbo.dat_phong_chi_tiet','ngay_nhan') IS NOT NULL
        EXEC sys.sp_executesql N'ALTER TABLE dbo.dat_phong_chi_tiet DROP COLUMN ngay_nhan;';
    IF COL_LENGTH('dbo.dat_phong_chi_tiet','ngay_tra') IS NOT NULL
        EXEC sys.sp_executesql N'ALTER TABLE dbo.dat_phong_chi_tiet DROP COLUMN ngay_tra;';
END;

IF COL_LENGTH('dbo.ma_giam_gia','id_hang_thanh_vien') IS NULL ALTER TABLE dbo.ma_giam_gia ADD id_hang_thanh_vien BIGINT NULL;
IF EXISTS (SELECT 1 FROM dbo.ma_giam_gia) AND NOT EXISTS (SELECT 1 FROM dbo.hang_thanh_vien)
    THROW 51001, 'Cannot link existing coupons because the membership-tier table is empty.', 1;
IF EXISTS (SELECT 1 FROM dbo.hang_thanh_vien)
    UPDATE mg SET id_hang_thanh_vien=COALESCE(mg.id_hang_thanh_vien,h.id_hang_thanh_vien)
    FROM dbo.ma_giam_gia mg CROSS APPLY
        (SELECT TOP(1) id_hang_thanh_vien FROM dbo.hang_thanh_vien ORDER BY so_dem_toi_thieu) h;
ALTER TABLE dbo.ma_giam_gia ALTER COLUMN id_hang_thanh_vien BIGINT NOT NULL;
IF NOT EXISTS (
    SELECT 1 FROM sys.foreign_key_columns fkc
    JOIN sys.columns c ON c.object_id=fkc.parent_object_id AND c.column_id=fkc.parent_column_id
    WHERE fkc.parent_object_id=OBJECT_ID('dbo.ma_giam_gia') AND c.name='id_hang_thanh_vien'
)
    ALTER TABLE dbo.ma_giam_gia ADD CONSTRAINT FK_ma_giam_gia_hang_thanh_vien
        FOREIGN KEY(id_hang_thanh_vien) REFERENCES dbo.hang_thanh_vien(id_hang_thanh_vien);
IF COL_LENGTH('dbo.ma_giam_gia','yeu_cau_tai_khoan_moi') IS NULL
    ALTER TABLE dbo.ma_giam_gia ADD yeu_cau_tai_khoan_moi BIT NOT NULL CONSTRAINT DF_ma_giam_gia_tai_khoan_moi DEFAULT 0;
IF COL_LENGTH('dbo.ma_giam_gia','chi_danh_cho_khach_duoc_cap') IS NULL
    ALTER TABLE dbo.ma_giam_gia ADD chi_danh_cho_khach_duoc_cap BIT NOT NULL CONSTRAINT DF_ma_giam_gia_chi_danh DEFAULT 0;

IF OBJECT_ID('dbo.khach_hang_ma_giam_gia','U') IS NULL
BEGIN
    CREATE TABLE dbo.khach_hang_ma_giam_gia (
        id_khach_hang_ma_giam_gia BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        id_khach_hang BIGINT NOT NULL REFERENCES dbo.khach_hang(id_khach_hang),
        id_ma_giam_gia BIGINT NOT NULL REFERENCES dbo.ma_giam_gia(id_ma_giam_gia),
        thoi_gian_cap DATETIME2 NOT NULL CONSTRAINT DF_kh_mgg_thoi_gian_cap DEFAULT GETDATE(),
        trang_thai VARCHAR(20) NOT NULL CONSTRAINT DF_kh_mgg_trang_thai DEFAULT 'CHO_SU_DUNG'
            CHECK (trang_thai IN ('CHO_SU_DUNG','DA_SU_DUNG','THU_HOI')),
        CONSTRAINT UQ_khach_hang_ma_giam_gia UNIQUE(id_khach_hang,id_ma_giam_gia)
    );
END;

COMMIT TRANSACTION;
GO

-- PHAN 2: TRIGGER
-- =====================================================================

-- ---------------------------------------------------------------------
-- Trigger 1: Kiem tra suc chua phong (thay cho plpgsql function)
-- ---------------------------------------------------------------------
GO
CREATE OR ALTER TRIGGER trg_dat_phong_chi_tiet_suc_chua
    ON dat_phong_chi_tiet
    AFTER INSERT, UPDATE
                      AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (
        SELECT 1
        FROM inserted i
        JOIN phong       p  ON p.id_phong       = i.id_phong
        JOIN loai_phong  lp ON lp.id_loai_phong  = p.id_loai_phong
        JOIN loai_giuong lg ON lg.id_loai_giuong = lp.id_loai_giuong
        WHERE i.so_nguoi_lon > CASE lg.ma_loai_giuong
            WHEN 'SINGLE' THEN 1
            WHEN 'TWIN' THEN 2
            WHEN 'DOUBLE' THEN 2
            WHEN 'TRIPLE' THEN 3
            WHEN 'TRIPLE_MIX' THEN 3
            WHEN 'QUAD_DOUBLE' THEN 4
            WHEN 'QUAD_MIX' THEN 4
            WHEN 'FAMILY' THEN 4
            ELSE lg.suc_chua
        END
        OR i.so_tre_em_duoi_6 + i.so_tre_em_tu_6_tuoi > 2
        OR i.so_nguoi_lon + i.so_tre_em_duoi_6 + i.so_tre_em_tu_6_tuoi > (CASE lg.ma_loai_giuong
            WHEN 'SINGLE' THEN 1
            WHEN 'TWIN' THEN 2
            WHEN 'DOUBLE' THEN 2
            WHEN 'TRIPLE' THEN 3
            WHEN 'TRIPLE_MIX' THEN 3
            WHEN 'QUAD_DOUBLE' THEN 4
            WHEN 'QUAD_MIX' THEN 4
            WHEN 'FAMILY' THEN 4
            ELSE lg.suc_chua
        END) + 2
    )
BEGIN
ROLLBACK TRANSACTION;
RAISERROR('So nguoi vuot suc chua cua phong.', 16, 1);
        RETURN;
END
END;
GO

-- ---------------------------------------------------------------------
-- Trigger 2: Kiem tra chong cheo thoi gian dat phong
--            (thay cho EXCLUDE USING gist)
-- ---------------------------------------------------------------------
CREATE OR ALTER TRIGGER trg_dat_phong_chi_tiet_overlap
    ON dat_phong_chi_tiet
    AFTER INSERT, UPDATE
                      AS
BEGIN
    SET NOCOUNT ON;
    IF EXISTS (
        SELECT 1
        FROM inserted i
        JOIN dat_phong_chi_tiet d
            ON  d.id_phong              = i.id_phong
            AND d.id_dat_phong_chi_tiet <> i.id_dat_phong_chi_tiet
        JOIN dat_phong dp_i ON dp_i.id_dat_phong=i.id_dat_phong
        JOIN dat_phong dp_d ON dp_d.id_dat_phong=d.id_dat_phong
            AND d.trang_thai IN (N'Tạm giữ', N'Chưa xác nhận', N'Đã xác nhận', N'Khách đang ở', 'TAM_GIU', 'CHUA_XAC_NHAN', 'DA_XAC_NHAN', 'KHACH_DANG_O')
            AND i.trang_thai IN (N'Tạm giữ', N'Chưa xác nhận', N'Đã xác nhận', N'Khách đang ở', 'TAM_GIU', 'CHUA_XAC_NHAN', 'DA_XAC_NHAN', 'KHACH_DANG_O')
            AND dp_d.thoi_gian_nhan_phong < dp_i.thoi_gian_tra_phong
            AND dp_d.thoi_gian_tra_phong > dp_i.thoi_gian_nhan_phong
    )
BEGIN
ROLLBACK TRANSACTION;
RAISERROR('Phong da duoc dat trong khoang thoi gian nay. Vui long chon phong khac.', 16, 1);
        RETURN;
END
END;
GO

-- =====================================================================
-- PHAN 3: CHI MUC (INDEX)
-- =====================================================================
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_phong_loai_trang_thai' AND object_id=OBJECT_ID(N'dbo.phong'))
    CREATE INDEX ix_phong_loai_trang_thai ON phong(id_loai_phong, trang_thai);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_nguoi_dung_email' AND object_id=OBJECT_ID(N'dbo.nguoi_dung'))
    CREATE INDEX ix_nguoi_dung_email ON nguoi_dung(email);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_dat_phong_khach_hang' AND object_id=OBJECT_ID(N'dbo.dat_phong'))
    CREATE INDEX ix_dat_phong_khach_hang ON dat_phong(id_khach_hang);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_dat_phong_thoi_gian' AND object_id=OBJECT_ID(N'dbo.dat_phong'))
    CREATE INDEX ix_dat_phong_thoi_gian ON dat_phong(thoi_gian_nhan_phong);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_dat_phong_chi_tiet_dat' AND object_id=OBJECT_ID(N'dbo.dat_phong_chi_tiet'))
    CREATE INDEX ix_dat_phong_chi_tiet_dat ON dat_phong_chi_tiet(id_dat_phong);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_dat_phong_chi_tiet_trang_thai' AND object_id=OBJECT_ID(N'dbo.dat_phong_chi_tiet'))
    CREATE INDEX ix_dat_phong_chi_tiet_trang_thai ON dat_phong_chi_tiet(trang_thai);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_giu_cho_phong_expiry' AND object_id=OBJECT_ID(N'dbo.giu_cho_phong'))
    CREATE INDEX ix_giu_cho_phong_expiry ON dbo.giu_cho_phong(thoi_gian_het_han, id_phong);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_thanh_toan_dat_phong' AND object_id=OBJECT_ID(N'dbo.thanh_toan'))
    CREATE INDEX ix_thanh_toan_dat_phong ON thanh_toan(id_dat_phong);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_thanh_toan_thoi_gian_trang_thai' AND object_id=OBJECT_ID(N'dbo.thanh_toan'))
    EXEC sys.sp_executesql N'CREATE INDEX ix_thanh_toan_thoi_gian_trang_thai ON dbo.thanh_toan(thoi_gian_thanh_toan, trang_thai);';
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_su_dung_dich_vu_dat' AND object_id=OBJECT_ID(N'dbo.su_dung_dich_vu'))
    CREATE INDEX ix_su_dung_dich_vu_dat ON su_dung_dich_vu(id_dat_phong_chi_tiet);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_khach_luu_tru' AND object_id=OBJECT_ID(N'dbo.khach_luu_tru_chi_tiet'))
    CREATE INDEX ix_khach_luu_tru ON khach_luu_tru_chi_tiet(id_dat_phong_chi_tiet);
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name=N'ix_nhiem_vu_trang_thai' AND object_id=OBJECT_ID(N'dbo.nhiem_vu_don_phong'))
    CREATE INDEX ix_nhiem_vu_trang_thai ON nhiem_vu_don_phong(trang_thai, id_nhan_vien);

-- =====================================================================
-- PHAN 4: SEED DATA — DU LIEU MAU
-- =====================================================================

-- ---------------------------------------------------------------------
-- BANG LOOKUP / THAM CHIEU
-- ---------------------------------------------------------------------
SET XACT_ABORT ON;
BEGIN TRANSACTION;
IF NOT EXISTS (SELECT 1 FROM dbo.vai_tro)
BEGIN
INSERT INTO vai_tro(ma_vai_tro, ten_vai_tro) VALUES
                                                 ('KHACH_HANG', N'Khách hàng'),
                                                 ('LE_TAN',     N'Lễ tân'),
                                                 ('BUONG_PHONG',N'Buồng phòng'),
                                                 ('KE_TOAN',    N'Kế toán'),
                                                 ('QUAN_LY',    N'Quản lý'),
                                                 ('ADMIN',      N'Quản trị viên');

INSERT INTO hang_thanh_vien(ma_hang_thanh_vien, ten_hang_thanh_vien,
                            so_dem_toi_thieu, muc_nap_toi_thieu,
                            phan_tram_giam_gia_phong, phan_tram_giam_gia_dich_vu) VALUES
                                                                                      ('HOI_VIEN',  N'Hội viên',    1,  10000000,  0,  5),
                                                                                      ('BAC',       N'Bạc',        10,  60000000,  5, 10),
                                                                                      ('VANG',      N'Vàng',       25, 130000000, 20, 25),
                                                                                      ('KIM_CUONG', N'Kim Cương',  50, 300000000, 45, 50);

INSERT INTO hang_phong(ma_hang_phong, mo_ta) VALUES
                                                 ('STANDARD',    N'Phòng Tiêu chuẩn (Standard)'),
                                                 ('DELUXE',      N'Phòng Cao cấp (Deluxe)'),
                                                 ('SUITE',       N'Phòng Thượng hạng (Suite)'),
                                                 ('PRESIDENTIAL',N'Phòng Tổng thống (Presidential)');

-- Chuyen du lieu FAMILY cu sang bo giuong moi neu ma QUAD_MIX chua ton tai.
-- Cac loai_phong/phong dang tham chieu dong nay van giu nguyen khoa ngoai.
IF EXISTS (SELECT 1 FROM loai_giuong WHERE ma_loai_giuong = 'FAMILY')
   AND NOT EXISTS (SELECT 1 FROM loai_giuong WHERE ma_loai_giuong = 'QUAD_MIX')
BEGIN
    UPDATE loai_giuong
    SET ma_loai_giuong = 'QUAD_MIX', ten = N'1 Giường Đôi & 2 Giường Đơn', suc_chua = 4
    WHERE ma_loai_giuong = 'FAMILY';
END;

MERGE loai_giuong AS target
USING (VALUES
    ('SINGLE',      N'1 Giường Đơn',                    1),
    ('TWIN',        N'2 Giường Đơn',                    2),
    ('DOUBLE',      N'1 Giường Đôi',                    2),
    ('TRIPLE',      N'3 Giường Đơn',                    3),
    ('TRIPLE_MIX',  N'1 Giường Đôi & 1 Giường Đơn',     3),
    ('QUAD_DOUBLE', N'2 Giường Đôi',                    4),
    ('QUAD_MIX',    N'1 Giường Đôi & 2 Giường Đơn',     4)
) AS source(ma_loai_giuong, ten, suc_chua)
ON target.ma_loai_giuong = source.ma_loai_giuong
WHEN MATCHED THEN UPDATE SET target.ten = source.ten, target.suc_chua = source.suc_chua
WHEN NOT MATCHED THEN INSERT (ma_loai_giuong, ten, suc_chua)
    VALUES (source.ma_loai_giuong, source.ten, source.suc_chua);

-- 18 loai phong hop le; cap nhat hoac them theo hang/loai giuong, khong tao dong trung.
-- SQL Server: dung EXISTS + VALUES thay cho tuple IN
MERGE loai_phong AS target
USING (
    SELECT h.id_hang_phong,
           g.id_loai_giuong,
           h.mo_ta + N' - ' + g.ten AS ten,
           CAST(ROUND(
               CAST(CASE h.ma_hang_phong
                        WHEN 'STANDARD'     THEN 1200000.0
                        WHEN 'DELUXE'       THEN 2000000.0
                        WHEN 'SUITE'        THEN 3500000.0
                        ELSE                     12000000.0
                        END
                   * CASE g.ma_loai_giuong
                         WHEN 'SINGLE' THEN 0.8
                         WHEN 'TRIPLE' THEN 1.25
                         WHEN 'TRIPLE_MIX' THEN 1.25
                         WHEN 'QUAD_DOUBLE' THEN 1.5
                         WHEN 'QUAD_MIX' THEN 1.5
                         WHEN 'FAMILY' THEN 1.5 -- tuong thich du lieu cu
                         ELSE               1.0
                        END
                   AS FLOAT), -3) AS BIGINT) AS gia_moi_dem
    FROM hang_phong h
    JOIN loai_giuong g ON EXISTS (
        SELECT 1 FROM (VALUES
                       ('STANDARD','SINGLE'),('STANDARD','TWIN'),('STANDARD','DOUBLE'),('STANDARD','TRIPLE'),('STANDARD','TRIPLE_MIX'),
                       ('DELUXE','SINGLE'),  ('DELUXE','TWIN'),  ('DELUXE','DOUBLE'),  ('DELUXE','TRIPLE'),  ('DELUXE','TRIPLE_MIX'),
                       ('SUITE','DOUBLE'),   ('SUITE','TRIPLE'), ('SUITE','TRIPLE_MIX'),('SUITE','QUAD_DOUBLE'),('SUITE','QUAD_MIX'),
                       ('PRESIDENTIAL','DOUBLE'),('PRESIDENTIAL','QUAD_DOUBLE'),('PRESIDENTIAL','QUAD_MIX')
        ) AS v(mh, mg)
        WHERE v.mh = h.ma_hang_phong AND v.mg = g.ma_loai_giuong
    )
) AS source(id_hang_phong, id_loai_giuong, ten, gia_moi_dem)
ON target.id_hang_phong = source.id_hang_phong
   AND target.id_loai_giuong = source.id_loai_giuong
WHEN MATCHED THEN UPDATE SET target.ten = source.ten, target.gia_moi_dem = source.gia_moi_dem
WHEN NOT MATCHED THEN INSERT (id_hang_phong, id_loai_giuong, ten, gia_moi_dem)
    VALUES (source.id_hang_phong, source.id_loai_giuong, source.ten, source.gia_moi_dem);

INSERT INTO toa_nha(ma_toa_nha, ten) VALUES
                                         ('C', N'Tòa Clarence'),
                                         ('W', N'Tòa Windsor');

-- Tang 1-30 cho moi toa nha (thay cho generate_series bang recursive CTE)
WITH nums AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM nums WHERE n < 30
)
INSERT INTO tang(id_toa_nha, so_tang)
SELECT t.id_toa_nha, nums.n
FROM toa_nha t CROSS JOIN nums
    OPTION (MAXRECURSION 30);

-- 300 phong: tang 1-12 Standard, 13-24 Deluxe, 25-29 Suite, 30 Presidential
-- 5 phong moi tang, kieu giuong xoay vong trong moi hang
-- SQL Server: dung 2 recursive CTE + ROW_NUMBER / modulo
WITH
    nums5 AS (
        SELECT 1 AS n UNION ALL SELECT n+1 FROM nums5 WHERE n < 5
    ),
    loai AS (
        SELECT l.id_loai_phong,
               h.ma_hang_phong,
               CAST(ROW_NUMBER() OVER (PARTITION BY h.ma_hang_phong ORDER BY l.id_loai_phong) - 1 AS INT) AS stt,
               CAST(COUNT(*)     OVER (PARTITION BY h.ma_hang_phong)                           AS INT) AS tong
        FROM loai_phong l
                 JOIN hang_phong h ON h.id_hang_phong = l.id_hang_phong
    ),
    vi_tri AS (
        SELECT t.id_tang,
               tn.ma_toa_nha AS ma_toa,
               t.so_tang,
               n5.n,
               CASE WHEN t.so_tang <= 12 THEN 'STANDARD'
                    WHEN t.so_tang <= 24 THEN 'DELUXE'
                    WHEN t.so_tang <= 29 THEN 'SUITE'
                    ELSE 'PRESIDENTIAL' END AS ma_hang
        FROM tang t
                 JOIN toa_nha tn ON tn.id_toa_nha = t.id_toa_nha
                 CROSS JOIN nums5 n5
    )
INSERT INTO phong(ma_phong, id_tang, id_loai_phong, ghi_chu)
SELECT  v.ma_toa
            + RIGHT('0' + CAST(v.so_tang AS VARCHAR(2)), 2)
    + RIGHT('0' + CAST(v.n       AS VARCHAR(2)), 2),
    v.id_tang,
    l.id_loai_phong,
    CASE v.n
        WHEN 1 THEN N'Hướng biển (Ocean View)'
        WHEN 2 THEN N'Hướng biển (Ocean View)'
        WHEN 3 THEN N'Hướng thành phố (City View)'
        WHEN 4 THEN N'Hướng thành phố (City View)'
        ELSE        N'Hướng núi (Mountain View)'
    END
FROM vi_tri v
    JOIN loai l ON l.ma_hang_phong = v.ma_hang
    AND l.stt = (v.so_tang + v.n) % l.tong
OPTION (MAXRECURSION 5);

INSERT INTO tien_nghi(ten_tien_nghi) VALUES
                                         (N'Wifi tốc độ cao'),
                                         (N'Điều hòa không khí'),
                                         (N'Tivi màn hình phẳng'),
                                         (N'Tủ lạnh Minibar'),
                                         (N'Két sắt an toàn'),
                                         (N'Bồn tắm cao cấp'),
                                         (N'Bàn làm việc'),
                                         (N'Máy pha cà phê'),
                                         (N'Bàn ủi và cầu là'),
                                         (N'Máy sấy tóc');

INSERT INTO dich_vu(ma_dich_vu, ten_dich_vu, danh_muc, don_vi_tinh, don_gia, trang_thai) VALUES
                                                                                 ('DV_GIAT_UI',    N'Giặt ủi',             N'Tiện ích',   N'kg',     60000, N'Hoạt động'),
                                                                                 ('DV_AN_SANG',    N'Ăn sáng tại phòng',   N'Ẩm thực',    N'suất',  180000, N'Hoạt động'),
                                                                                 ('DV_MINIBAR',    N'Đồ uống minibar',     N'Ẩm thực',    N'lần',    50000, N'Hoạt động'),
                                                                                 ('DV_SPA',        N'Spa trị liệu 60 phút',N'Thư giãn',   N'lượt',  650000, N'Hoạt động'),
                                                                                 ('DV_DON_SAN_BAY',N'Đưa đón sân bay',     N'Di chuyển',  N'lượt',  450000, N'Hoạt động'),
                                                                                 ('DV_GIAT_HAP',   N'Giặt hấp cao cấp',    N'Tiện ích',   N'bộ',    120000, N'Hoạt động'),
                                                                                 ('DV_THUE_XE',    N'Thuê xe tự lái',      N'Di chuyển',  N'ngày',  900000, N'Hoạt động'),
                                                                                 ('DV_TRA_CHIEU',  N'Set trà chiều Royal', N'Ẩm thực',    N'set',   350000, N'Hoạt động'),
                                                                                 ('DV_TOUR_DAO',   N'Tour du thuyền ngắm đảo',N'Tham quan',N'vé',   1200000, N'Hoạt động'),
                                                                                 ('DV_HO_BOI_VIP', N'Vé hồ bơi vô cực VIP',N'Thư giãn',   N'vé',    250000, N'Hoạt động');

IF NOT EXISTS (SELECT 1 FROM dbo.dich_vu WHERE ma_dich_vu='DV_DON_PHONG')
    INSERT INTO dbo.dich_vu(ma_dich_vu, ten_dich_vu, danh_muc, don_vi_tinh, don_gia, trang_thai)
    VALUES ('DV_DON_PHONG', N'Dọn phòng theo yêu cầu', N'Buồng phòng', N'lượt', 0, N'Hoạt động');

INSERT INTO danh_muc_chi(ten_danh_muc, loai_chi_phi, ghi_chu) VALUES
                                                         (N'Lương nhân viên',       N'Nhân sự',   N'Chi trả lương cơ bản, phụ cấp và các chế độ đãi ngộ cho nhân sự'),
                                                         (N'Tiền điện',             N'Vận hành',  N'Chi phí tiền điện sinh hoạt và vận hành toàn hệ thống khách sạn'),
                                                         (N'Tiền nước',             N'Vận hành',  N'Chi phí nước sạch sử dụng cho buồng phòng, hồ bơi và khu ẩm thực'),
                                                         (N'Bảo trì, sửa chữa',     N'Vận hành',  N'Chi phí bảo trì thang máy, hệ thống điều hòa không khí và thiết bị'),
                                                         (N'Vật tư, đồ dùng phòng', N'Vật tư',    N'Chi phí mua sắm đồ dùng tiêu hao (amenities), chăn ga gối nệm buồng phòng'),
                                                         (N'Chi phí khác',          N'Khác',      N'Các khoản chi phí linh hoạt khác phục vụ hoạt động khách sạn');

-- ---------------------------------------------------------------------
-- LOP 1: TAI KHOAN NGUOI DUNG HE THONG (nguoi_dung) - 20 TAI KHOAN
-- (10 tai khoan nhan vien + 1 admin he thong, 9 tai khoan khach hang)
-- Mat khau khoi tao mac dinh: 123456
-- ---------------------------------------------------------------------
INSERT INTO nguoi_dung(email, mat_khau, id_vai_tro, trang_thai)
SELECT d.email, d.mat_khau, vt.id_vai_tro, d.trang_thai
FROM (VALUES
          ('ngocnbth07421@gmail.com', '123456', 'QUAN_LY',     N'Hoạt động'),
          ('theroyalhotel.support@gmail.com', '123456', 'ADMIN', N'Hoạt động'),
          ('baocgtg000553@gmail.com',  '123456', 'QUAN_LY',     N'Hoạt động'),
          ('chiphth08706@gmail.com',     '123456', 'QUAN_LY',     N'Hoạt động'),
          ('duckmth07217@gmail.com',     '123456', 'QUAN_LY',     N'Hoạt động'),
          ('hieuhtth07094@gmail.com',     '123456', 'QUAN_LY',     N'Hoạt động'),

          ('kmduc7700@gmail.com',   '123456', 'LE_TAN',      N'Hoạt động'),
          ('ly2674574@gmail.com',       '123456', 'LE_TAN',      N'Hoạt động'),
          ('rindou556@gmail.com',    '123456', 'BUONG_PHONG', N'Hoạt động'),
          ('linhhqth08598@gmail.com',    '123456', 'BUONG_PHONG', N'Hoạt động'),
          ('phamhachi15209@gmail.com',      '123456', 'KE_TOAN',     N'Hoạt động'),


          ('jewel08112009@gmail.com',       '123456', 'KHACH_HANG',  N'Hoạt động'),
          ('huyennk6@fpt.edu.vn',     '123456', 'KHACH_HANG',  N'Hoạt động'),
          ('hoang.le@gmail.com',       '123456', 'KHACH_HANG',  N'Hoạt động'),
          ('cam.pham@gmail.com',       '123456', 'KHACH_HANG',  N'Hoạt động'),
          ('khoa.vo@gmail.com',       '123456', 'KHACH_HANG',  N'Hoạt động'),
          ('linh.dang@gmail.com',       '123456', 'KHACH_HANG',  N'Hoạt động'),
          ('manh.bui@gmail.com',       '123456', 'KHACH_HANG',  N'Hoạt động'),
          ('nhu.ho@gmail.com',       '123456', 'KHACH_HANG',  N'Hoạt động'),
          ('quan.truong@gmail.com',       '123456', 'KHACH_HANG',  N'Hoạt động')
     ) AS d(email, mat_khau, ma_vt, trang_thai)
JOIN vai_tro vt ON vt.ma_vai_tro = d.ma_vt;

-- ---------------------------------------------------------------------
-- nhan_vien (11) — lien ket 1-1 voi nguoi_dung qua id_nguoi_dung
-- ---------------------------------------------------------------------
INSERT INTO nhan_vien(id_nguoi_dung, id_vai_tro, ma_nhan_vien, ho_ten, so_dien_thoai,
                      ngay_vao_lam, luong_co_ban, phu_cap, khau_tru)
SELECT nd.id_nguoi_dung, nd.id_vai_tro, d.ma_nv, d.ho_ten, d.sdt,
       CAST(d.ngay_vl AS DATE), d.luong_cb, d.phu_cap, d.khau_tru
FROM (VALUES
          ('ngocnbth07421@gmail.com', 'NV001', N'Nguyễn Bảo Ngọc',  '0876584468', '2026-12-01', 25000000, 3000000, 000000),
          ('baocgtg000553@gmail.com',  'NV002', N'Chu Gia Bảo', '0901111002', '2026-12-01', 25000000, 3000000, 000000),
          ('chiphth08706@gmail.com',     'NV003', N'Phạm Hà Chi',     '0901111003', '2026-12-01', 25000000, 3000000, 000000),
          ('duckmth07217@gmail.com',   'NV004', N'Kim Minh Đức',   '0901111004', '2026-12-01', 25000000, 3000000, 000000),
          ('hieuhtth07094@gmail.com',       'NV005', N'Hoàng Trung Hiếu',       '0901111005', '2026-12-01', 25000000, 3000000, 000000),
          ('kmduc7700@gmail.com',   'NV006', N'Minh Đức',   '0901111006', '2026-12-01', 12000000, 1500000, 000000),
          ('ly2674574@gmail.com',      'NV007', N'Trung Hiếu',      '0901111007', '2026-12-01', 10000000, 1000000, 000000),
          ('rindou556@gmail.com',    'NV008', N'Gia Bảo',    '0901111008', '2026-12-01', 10000000, 1000000, 000000),
          ('phamhachi15209@gmail.com',      'NV009', N'Hà Chi',      '0901111009', '2026-12-01', 15000000, 2000000, 000000),
          ('linhhqth08598@gmail.com',      'NV010', N'Hà Quang Linh',      '0901111001', '2026-12-01', 12000000, 1500000, 000000)
     ) AS d(email, ma_nv, ho_ten, sdt, ngay_vl, luong_cb, phu_cap, khau_tru)
JOIN nguoi_dung nd ON nd.email = d.email;

-- ---------------------------------------------------------------------
-- khach_hang (9) — lien ket 1-1 voi nguoi_dung qua id_nguoi_dung
-- ---------------------------------------------------------------------
INSERT INTO khach_hang(id_nguoi_dung, ho_ten, so_dien_thoai, email, thoi_gian_tao)
SELECT nd.id_nguoi_dung, d.ho_ten, d.sdt, d.email, '2024-01-01'
FROM (VALUES
          (N'Bảo Ngọc',      '0912001001', 'jewel08112009@gmail.com'),
          (N'Nguyễn Khánh Huyền', '0912001002', 'huyennk6@fpt.edu.vn'),
          (N'Lê Minh Hoàng',      '0912001003', 'hoang.le@gmail.com'),
          (N'Phạm Thị Cẩm',       '0912001004', 'cam.pham@gmail.com'),
          (N'Võ Đức Khoa',        '0912001005', 'khoa.vo@gmail.com'),
          (N'Đặng Thị Linh',      '0912001006', 'linh.dang@gmail.com'),
          (N'Bùi Văn Mạnh',       '0912001007', 'manh.bui@gmail.com'),
          (N'Hồ Thị Như',         '0912001008', 'nhu.ho@gmail.com'),
          (N'Trương Minh Quân',   '0912001009', 'quan.truong@gmail.com')
     ) AS d(ho_ten, sdt, email)
JOIN nguoi_dung nd ON nd.email = d.email;

INSERT INTO ma_giam_gia(id_hang_thanh_vien, ma_giam_gia, loai_giam_gia, gia_tri,
                        bat_dau_luc, ket_thuc_luc, so_luot_con_dung,
                        yeu_cau_tai_khoan_moi, chi_danh_cho_khach_duoc_cap, trang_thai) VALUES
 (1,'WELCOME10', N'Phần trăm',10,'2026-01-01','2026-12-31 23:59:59',95,1,0,N'Hoạt động'),
 (3,'SUMMER20',N'Phần trăm',20,'2026-06-01','2026-08-31 23:59:59',50,0,0,N'Hoạt động'),
 (2,'LOYAL500K',N'Số tiền',500000,'2026-01-01','2026-12-31 23:59:59',20,0,0,N'Hoạt động'),
 (1,'NEWYR25',N'Phần trăm',25,'2026-01-01','2026-01-07 23:59:59',0,0,0,N'Ngưng'),
 (1,'FLASH15',N'Phần trăm',15,'2026-11-11','2026-11-15 23:59:59',100,0,0,N'Hoạt động'),
 (4,'VIP1M',N'Số tiền',1000000,'2026-01-01','2026-12-31 23:59:59',10,0,1,N'Hoạt động'),
 (3,'BDAY30',N'Phần trăm',30,'2026-01-01','2026-12-31 23:59:59',30,0,1,N'Hoạt động'),
 (4,'CORP10',N'Phần trăm',10,'2026-04-01','2026-09-30 23:59:59',0,0,1,N'Ngưng'),
 (2,'EARLYBIRD',N'Số tiền',200000,'2026-09-01','2026-12-31 23:59:59',40,0,0,N'Hoạt động'),
 (1,'WEEKEND12',N'Phần trăm',12,'2026-01-01','2026-12-31 23:59:59',25,0,0,N'Hoạt động');

-- ---------------------------------------------------------------------
-- LOP 2: the_thanh_vien (9), tien_nghi_phong (10)
-- id_hang_thanh_vien: 1=HOI_VIEN 2=BAC 3=VANG 4=KIM_CUONG
-- ---------------------------------------------------------------------
INSERT INTO the_thanh_vien(id_khach_hang, id_hang_thanh_vien,
                           ma_qr, trang_thai, so_du, kich_hoat_luc) VALUES
                                                                        (1, 2, 'QR-KH001-BAC-2024',  N'Hoạt động',        85000000, '2024-03-15 09:00:00'),
                                                                        (2, 3, 'QR-KH002-VANG-2023', N'Hoạt động',       160000000, '2023-08-20 10:00:00'),
                                                                        (3, 1, 'QR-KH003-HOI-2025',  N'Hoạt động',        12000000, '2025-01-10 08:30:00'),
                                                                        (4, 4, 'QR-KH004-KIM-2022',  N'Hoạt động',       450000000, '2022-05-01 11:00:00'),
                                                                        (5, 2, 'QR-KH005-BAC-2024',  N'Hoạt động',        70000000, '2024-07-22 09:00:00'),
                                                                        (6, 1, 'QR-KH006-HOI-2026',  N'Hoạt động',        15000000, '2026-02-14 14:00:00'),
                                                                        (7, 3, 'QR-KH007-VANG-2024', N'Hoạt động',       145000000, '2024-09-01 10:30:00'),
                                                                        (8, 2, 'QR-KH008-BAC-2025',  N'Hoạt động',        65000000, '2025-04-12 11:15:00'),
                                                                        (9, 1, 'QR-KH009-HOI-2026',  N'Hoạt động',        10000000, '2026-03-05 15:45:00');

-- Chưa có sổ giao dịch nạp tiền; số dư ban đầu của mọi thẻ phải bằng 0.
UPDATE dbo.the_thanh_vien SET so_du = 0 WHERE so_du <> 0;

INSERT INTO tien_nghi_phong(id_phong, id_tien_nghi)
SELECT p.id_phong, t.id_tien_nghi
FROM (VALUES
          ('C0101',1),('C0101',2),('C0101',3),
          ('C0501',1),('C0501',2),('C0501',4),
          ('W1301',1),('W1301',2),('W1301',6),
          ('C3001',7)
     ) AS d(ma_phong, id_tien_nghi)
         JOIN phong     p ON p.ma_phong    = d.ma_phong
         JOIN tien_nghi t ON t.id_tien_nghi = d.id_tien_nghi;

-- ---------------------------------------------------------------------
-- LOP dat_phong, chi tiet, khach luu tru, nhiem vu don phong, doi phong, dich vu va thanh toan khong seed du lieu mau. 
-- Chi tao cac ban ghi nay tu nghiep vu thuc te trong ung dung.

-- LOP 7: bang_luong (10) — luong thang 10/2026 cho tat ca nhan vien
-- ---------------------------------------------------------------------
INSERT INTO bang_luong(id_nhan_vien, thoi_gian_nhan,
                       luong_co_ban, phu_cap, khau_tru, luong_tong, trang_thai)
SELECT nv.id_nhan_vien,
       CAST('2026-10-25' AS DATE),
       nv.luong_co_ban, nv.phu_cap, nv.khau_tru,
       nv.luong_co_ban + nv.phu_cap - nv.khau_tru,
       N'Đã xác nhận'
FROM nhan_vien nv
ORDER BY nv.id_nhan_vien;

-- ---------------------------------------------------------------------
-- LOP 8: bang_thu_chi (10)
-- ---------------------------------------------------------------------
INSERT INTO bang_thu_chi(id_danh_muc, id_bang_luong,
                         thoi_gian, doanh_thu, ghi_chu)
SELECT dc.id_danh_muc,
       bl.id_bang_luong,
       CAST(d.tgian AS DATETIME2),
       CAST(d.dt    AS NUMERIC(14,0)),
       d.ghi_chu
FROM (VALUES
          (N'Lương nhân viên',       'NV001','2026-10-25 09:00:00',0,       N'Chi lương T10/2026 - NV001'),
          (N'Lương nhân viên',       'NV002','2026-10-25 09:05:00',0,       N'Chi lương T10/2026 - NV002'),
          (N'Lương nhân viên',       'NV003','2026-10-25 09:10:00',0,       N'Chi lương T10/2026 - NV003'),
          (N'Lương nhân viên',       'NV004','2026-10-25 09:15:00',0,       N'Chi lương T10/2026 - NV004'),
          (N'Lương nhân viên',       'NV005','2026-10-25 09:20:00',0,       N'Chi lương T10/2026 - NV005'),
          (N'Tiền điện',             NULL,  '2026-10-31 17:00:00',0,       N'Hóa đơn điện T10/2026 - 45tr'),
          (N'Tiền nước',             NULL,  '2026-10-31 17:05:00',0,       N'Hóa đơn nước T10/2026 - 8.5tr'),
          (N'Bảo trì, sửa chữa',     NULL,  '2026-10-15 10:00:00',0,       N'Sửa chữa điều hòa tầng 1-5'),
          (N'Vật tư, đồ dùng phòng', NULL,  '2026-10-10 14:00:00',0,       N'Mua sắm đồ dùng phòng T10/2026'),
          (N'Chi phí khác',          NULL,  '2026-10-31 18:00:00',10169800,N'Doanh thu tiền phòng T10/2026')
     ) AS d(ten_dm, ma_nv_luong, tgian, dt, ghi_chu)
         JOIN danh_muc_chi dc ON dc.ten_danh_muc  = d.ten_dm
         LEFT JOIN nhan_vien    nv_l   ON nv_l.ma_nhan_vien  = d.ma_nv_luong
         LEFT JOIN bang_luong   bl     ON bl.id_nhan_vien     = nv_l.id_nhan_vien
    AND bl.thoi_gian_nhan   = '2026-10-25'
         ;

-- =====================================================================
-- TONG HOA DON KHONG CONG VAT 10%, TRU CAC KHOAN DA THANH TOAN (BAO GOM COC)
-- Chay an toan nhieu lan; giu nguyen cac giao dich da thu de doi soat.
-- ---------------------------------------------------------------------
UPDATE dp
SET dp.tong_tien = CASE WHEN dp.tien_phong - dp.giam_gia + COALESCE(dp.phi_dich_vu, 0) < 0
                        THEN 0 ELSE dp.tien_phong - dp.giam_gia + COALESCE(dp.phi_dich_vu, 0) END,
    dp.tien_coc = ROUND(dp.tien_phong * 0.30, 0),
    dp.tien_thanh_toan = COALESCE(pay.da_thu, 0)
FROM dbo.dat_phong dp
OUTER APPLY (
    SELECT SUM(tt.tien_thanh_toan) AS da_thu
    FROM dbo.thanh_toan tt
    WHERE tt.id_dat_phong = dp.id_dat_phong
      AND tt.trang_thai IN (N'Thành công', N'THANH_CONG')
) pay;

UPDATE hd
SET hd.tien_phong = dp.tien_phong,
    hd.giam_gia = dp.giam_gia,
    hd.phi_dich_vu = COALESCE(dp.phi_dich_vu, 0) + COALESCE(used.total_services, 0),
    hd.tong_tien = CASE WHEN dp.tien_phong - dp.giam_gia + COALESCE(dp.phi_dich_vu, 0)
                                      + COALESCE(used.total_services, 0) < 0 THEN 0
                        ELSE dp.tien_phong - dp.giam_gia + COALESCE(dp.phi_dich_vu, 0)
                                      + COALESCE(used.total_services, 0) END,
    hd.da_thanh_toan = COALESCE(pay.da_thu, 0),
    hd.con_phai_tra = CASE WHEN dp.tien_phong - dp.giam_gia + COALESCE(dp.phi_dich_vu, 0)
                                      + COALESCE(used.total_services, 0) - COALESCE(pay.da_thu, 0) < 0 THEN 0
                           ELSE dp.tien_phong - dp.giam_gia + COALESCE(dp.phi_dich_vu, 0)
                                      + COALESCE(used.total_services, 0) - COALESCE(pay.da_thu, 0) END,
    hd.ghi_chu = N'Hóa đơn không cộng thuế VAT 10%; tiền cọc và các khoản đã thanh toán được trừ khỏi tổng tiền.'
FROM dbo.hoa_don hd
JOIN dbo.dat_phong dp ON dp.id_dat_phong = hd.id_dat_phong
OUTER APPLY (
    SELECT SUM(sd.thanh_tien - COALESCE(sd.tien_giam_gia, 0)) AS total_services
    FROM dbo.su_dung_dich_vu sd
    JOIN dbo.dat_phong_chi_tiet dpct ON dpct.id_dat_phong_chi_tiet = sd.id_dat_phong_chi_tiet
    WHERE dpct.id_dat_phong = dp.id_dat_phong
) used
OUTER APPLY (
    SELECT SUM(tt.tien_thanh_toan) AS da_thu
    FROM dbo.thanh_toan tt
    WHERE tt.id_dat_phong = dp.id_dat_phong
      AND tt.trang_thai IN (N'Thành công', N'THANH_CONG')
) pay;

-- =====================================================================
-- CAP NHAT TRANG THAI PHONG
-- =====================================================================
UPDATE phong SET trang_thai = N'Đang ở'
WHERE ma_phong IN ('W1302','W1401');

UPDATE phong SET trang_thai = N'Giữ chỗ'
WHERE ma_phong IN ('C0104','C0203','C0303','W0102');

UPDATE phong SET trang_thai = N'Cần dọn'
WHERE ma_phong IN ('C0301','C0302','C3001','C0204','C0103','C1301');

-- =====================================================================
END;
COMMIT TRANSACTION;

-- KIEM TRA SO LUONG SAU KHI CHAY
-- =====================================================================
SELECT bang, so_dong FROM (
                              SELECT 'vai_tro'               AS bang, COUNT(*) AS so_dong FROM vai_tro
                              UNION ALL SELECT 'hang_thanh_vien',     COUNT(*) FROM hang_thanh_vien
                              UNION ALL SELECT 'hang_phong',          COUNT(*) FROM hang_phong
                              UNION ALL SELECT 'loai_giuong',         COUNT(*) FROM loai_giuong
                              UNION ALL SELECT 'loai_phong',          COUNT(*) FROM loai_phong
                              UNION ALL SELECT 'toa_nha',             COUNT(*) FROM toa_nha
                              UNION ALL SELECT 'tang',                COUNT(*) FROM tang
                              UNION ALL SELECT 'phong',               COUNT(*) FROM phong
                              UNION ALL SELECT 'tien_nghi',           COUNT(*) FROM tien_nghi
                              UNION ALL SELECT 'dich_vu',             COUNT(*) FROM dich_vu
                              UNION ALL SELECT 'danh_muc_chi',        COUNT(*) FROM danh_muc_chi
                              UNION ALL SELECT 'nhan_vien',           COUNT(*) FROM nhan_vien
                              UNION ALL SELECT 'nguoi_dung',          COUNT(*) FROM nguoi_dung
                              UNION ALL SELECT 'khach_hang',          COUNT(*) FROM khach_hang
                              UNION ALL SELECT 'ma_giam_gia',         COUNT(*) FROM ma_giam_gia
                              UNION ALL SELECT 'the_thanh_vien',      COUNT(*) FROM the_thanh_vien
                              UNION ALL SELECT 'tien_nghi_phong',     COUNT(*) FROM tien_nghi_phong
                              UNION ALL SELECT 'dat_phong',           COUNT(*) FROM dat_phong
                              UNION ALL SELECT 'dat_phong_chi_tiet',  COUNT(*) FROM dat_phong_chi_tiet
                              UNION ALL SELECT 'khach_luu_tru',       COUNT(*) FROM khach_luu_tru_chi_tiet
                              UNION ALL SELECT 'nhiem_vu_don_phong',  COUNT(*) FROM nhiem_vu_don_phong
                              UNION ALL SELECT 'lich_su_doi_phong',   COUNT(*) FROM lich_su_doi_phong
                              UNION ALL SELECT 'su_dung_dich_vu',     COUNT(*) FROM su_dung_dich_vu
                              UNION ALL SELECT 'lich_su_dat_phong',   COUNT(*) FROM lich_su_dat_phong
                              UNION ALL SELECT 'thanh_toan',          COUNT(*) FROM thanh_toan
                              UNION ALL SELECT 'danh_gia',            COUNT(*) FROM danh_gia
                              UNION ALL SELECT 'bang_luong',          COUNT(*) FROM bang_luong
                              UNION ALL SELECT 'bang_thu_chi',        COUNT(*) FROM bang_thu_chi
                          ) t ORDER BY bang;

-- =====================================================================
