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
                           id_nguoi_dung BIGINT        NOT NULL UNIQUE REFERENCES nguoi_dung(id_nguoi_dung),
                           id_vai_tro    BIGINT        NOT NULL,
                           ma_nhan_vien  VARCHAR(20)   NOT NULL UNIQUE,
                           ho_ten        NVARCHAR(150) NOT NULL,
                           so_dien_thoai VARCHAR(20) NOT NULL,
                           ngay_vao_lam  DATE NOT NULL,
                           luong_co_ban  NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (luong_co_ban >= 0),
                           phu_cap       NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (phu_cap >= 0),
                           khau_tru      NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (khau_tru >= 0)
);
END;

IF OBJECT_ID(N'dbo.khach_hang', N'U') IS NULL
BEGIN
CREATE TABLE khach_hang (
                            id_khach_hang BIGINT        IDENTITY(1,1) PRIMARY KEY,
                            id_nguoi_dung BIGINT        NOT NULL REFERENCES nguoi_dung(id_nguoi_dung),
                            ho_ten        NVARCHAR(150) NOT NULL,
                            so_dien_thoai VARCHAR(20) NOT NULL,
                            email         VARCHAR(150) NOT NULL,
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
                       id_loai_phong  BIGINT        NULL REFERENCES loai_phong(id_loai_phong),
                       ma_phong       VARCHAR(10)   NOT NULL UNIQUE,
                       hinh_anh_phong VARCHAR(500),
                       trang_thai     NVARCHAR(20)  NOT NULL DEFAULT N'Sẵn sàng'
                           CHECK (trang_thai IN (N'Sẵn sàng', N'Giữ chỗ', N'Đang ở', N'Cần dọn', N'Bảo trì')),
                       ghi_chu        NVARCHAR(255)
);
END;

-- Cho phép phòng vẫn tồn tại và hiển thị là "Chưa phân loại" sau khi xóa loại phòng.
IF EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id = OBJECT_ID(N'dbo.phong') AND name = N'id_loai_phong' AND is_nullable = 0
)
BEGIN
    ALTER TABLE dbo.phong ALTER COLUMN id_loai_phong BIGINT NULL;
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
                                 so_luong     INT NOT NULL CONSTRAINT DF_tien_nghi_phong_so_luong DEFAULT (1),
                                 PRIMARY KEY (id_phong, id_tien_nghi)
);
END;

IF COL_LENGTH(N'dbo.tien_nghi_phong', N'so_luong') IS NULL
BEGIN
    ALTER TABLE dbo.tien_nghi_phong ADD so_luong INT NOT NULL
        CONSTRAINT DF_tien_nghi_phong_so_luong DEFAULT (1) WITH VALUES;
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
                                 phan_tram_giam_gia_phong   SMALLINT      NOT NULL CHECK (phan_tram_giam_gia_phong BETWEEN 0 AND 100),
                                 phan_tram_giam_gia_dich_vu SMALLINT      NOT NULL CHECK (phan_tram_giam_gia_dich_vu BETWEEN 0 AND 100)
);
END;

IF OBJECT_ID(N'dbo.ma_giam_gia', N'U') IS NULL
BEGIN
CREATE TABLE ma_giam_gia (
                             id_ma_giam_gia  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                             id_hang_thanh_vien BIGINT    NULL REFERENCES hang_thanh_vien(id_hang_thanh_vien),
                             ma_giam_gia     VARCHAR(30)   NOT NULL UNIQUE,
                             loai_giam_gia   NVARCHAR(20)  NOT NULL CHECK (loai_giam_gia IN (N'Phần trăm', N'Số tiền', 'PHAN_TRAM', 'SO_TIEN')),
                             gia_tri         NUMERIC(14,2) NOT NULL CHECK (gia_tri > 0),
                             bat_dau_luc     DATETIME2     NOT NULL,
                             ket_thuc_luc    DATETIME2     NOT NULL,
                             so_luot_con_dung INT          NOT NULL DEFAULT 0 CHECK (so_luot_con_dung >= 0),
                             so_luong INT NOT NULL CONSTRAINT DF_ma_giam_gia_so_luong DEFAULT 0,
                             don_hang_toi_thieu NUMERIC(14,0) NOT NULL CONSTRAINT DF_ma_giam_gia_don_toi_thieu DEFAULT 0,
                             gia_tri_toi_da NUMERIC(14,0) NULL,
                             pham_vi_ap_dung NVARCHAR(20) NOT NULL CONSTRAINT DF_ma_giam_gia_pham_vi DEFAULT N'TIEN_PHONG',
                             yeu_cau_tai_khoan_moi BIT NOT NULL DEFAULT 0,
                             chi_danh_cho_khach_duoc_cap BIT NOT NULL DEFAULT 0,
                             chi_danh_cho_khach_chua_co_hang BIT NOT NULL DEFAULT 0,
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
                                id_hang_thanh_vien BIGINT        NULL REFERENCES hang_thanh_vien(id_hang_thanh_vien),
                                ma_qr              VARCHAR(64)   NOT NULL UNIQUE,
                                trang_thai         NVARCHAR(20)  NOT NULL DEFAULT N'Hoạt động'
                                    CHECK (trang_thai IN (N'Hoạt động', N'Ngừng hoạt động', 'HOAT_DONG', 'NGUNG_HOAT_DONG')),
                                kich_hoat_luc      DATETIME2     NOT NULL DEFAULT GETDATE(),
                                dong_the_luc       DATETIME2
);
END;

-- The membership card is now an identification/reward card, not a wallet.
IF OBJECT_ID(N'dbo.the_thanh_vien', N'U') IS NOT NULL AND COL_LENGTH(N'dbo.the_thanh_vien', N'so_du') IS NOT NULL
BEGIN
    DECLARE @cardBalanceConstraint SYSNAME, @cardBalanceSql NVARCHAR(MAX);
    SELECT TOP (1) @cardBalanceConstraint=name FROM sys.default_constraints
      WHERE parent_object_id=OBJECT_ID(N'dbo.the_thanh_vien')
        AND parent_column_id=COLUMNPROPERTY(OBJECT_ID(N'dbo.the_thanh_vien'), N'so_du', 'ColumnId');
    IF @cardBalanceConstraint IS NOT NULL
    BEGIN
        SET @cardBalanceSql=N'ALTER TABLE dbo.the_thanh_vien DROP CONSTRAINT '+QUOTENAME(@cardBalanceConstraint);
        EXEC sys.sp_executesql @cardBalanceSql;
    END;
    SELECT TOP (1) @cardBalanceConstraint=name FROM sys.check_constraints
      WHERE parent_object_id=OBJECT_ID(N'dbo.the_thanh_vien') AND definition LIKE N'%so_du%';
    WHILE @cardBalanceConstraint IS NOT NULL
    BEGIN
        SET @cardBalanceSql=N'ALTER TABLE dbo.the_thanh_vien DROP CONSTRAINT '+QUOTENAME(@cardBalanceConstraint);
        EXEC sys.sp_executesql @cardBalanceSql;
        SET @cardBalanceConstraint=NULL;
        SELECT TOP (1) @cardBalanceConstraint=name FROM sys.check_constraints
          WHERE parent_object_id=OBJECT_ID(N'dbo.the_thanh_vien') AND definition LIKE N'%so_du%';
    END;
    ALTER TABLE dbo.the_thanh_vien DROP COLUMN so_du;
END;

-- Hạng thành viên is determined by qualifying stays; remove the old spending threshold.
IF OBJECT_ID(N'dbo.hang_thanh_vien', N'U') IS NOT NULL AND COL_LENGTH(N'dbo.hang_thanh_vien', N'muc_nap_toi_thieu') IS NOT NULL
BEGIN
    DECLARE @tierMinConstraint SYSNAME, @tierMinSql NVARCHAR(MAX);
    SELECT TOP (1) @tierMinConstraint=name FROM sys.default_constraints
      WHERE parent_object_id=OBJECT_ID(N'dbo.hang_thanh_vien')
        AND parent_column_id=COLUMNPROPERTY(OBJECT_ID(N'dbo.hang_thanh_vien'), N'muc_nap_toi_thieu', 'ColumnId');
    IF @tierMinConstraint IS NOT NULL
    BEGIN
        SET @tierMinSql=N'ALTER TABLE dbo.hang_thanh_vien DROP CONSTRAINT '+QUOTENAME(@tierMinConstraint);
        EXEC sys.sp_executesql @tierMinSql;
    END;
    SELECT TOP (1) @tierMinConstraint=name FROM sys.check_constraints
      WHERE parent_object_id=OBJECT_ID(N'dbo.hang_thanh_vien') AND definition LIKE N'%muc_nap_toi_thieu%';
    WHILE @tierMinConstraint IS NOT NULL
    BEGIN
        SET @tierMinSql=N'ALTER TABLE dbo.hang_thanh_vien DROP CONSTRAINT '+QUOTENAME(@tierMinConstraint);
        EXEC sys.sp_executesql @tierMinSql;
        SET @tierMinConstraint=NULL;
        SELECT TOP (1) @tierMinConstraint=name FROM sys.check_constraints
          WHERE parent_object_id=OBJECT_ID(N'dbo.hang_thanh_vien') AND definition LIKE N'%muc_nap_toi_thieu%';
    END;
    IF COL_LENGTH(N'dbo.hang_thanh_vien', N'muc_nap_toi_thieu') IS NOT NULL
        ALTER TABLE dbo.hang_thanh_vien DROP COLUMN muc_nap_toi_thieu;
END;
IF OBJECT_ID(N'dbo.hang_thanh_vien', N'U') IS NOT NULL AND COL_LENGTH(N'dbo.hang_thanh_vien', N'gia_tri_toi_thieu') IS NOT NULL
BEGIN
    DECLARE @tierValueConstraint SYSNAME, @tierValueSql NVARCHAR(MAX);
    SELECT TOP (1) @tierValueConstraint=name FROM sys.default_constraints
      WHERE parent_object_id=OBJECT_ID(N'dbo.hang_thanh_vien')
        AND parent_column_id=COLUMNPROPERTY(OBJECT_ID(N'dbo.hang_thanh_vien'), N'gia_tri_toi_thieu', 'ColumnId');
    IF @tierValueConstraint IS NOT NULL
    BEGIN
        SET @tierValueSql=N'ALTER TABLE dbo.hang_thanh_vien DROP CONSTRAINT '+QUOTENAME(@tierValueConstraint);
        EXEC sys.sp_executesql @tierValueSql;
    END;
    SELECT TOP (1) @tierValueConstraint=name FROM sys.check_constraints
      WHERE parent_object_id=OBJECT_ID(N'dbo.hang_thanh_vien') AND definition LIKE N'%gia_tri_toi_thieu%';
    WHILE @tierValueConstraint IS NOT NULL
    BEGIN
        SET @tierValueSql=N'ALTER TABLE dbo.hang_thanh_vien DROP CONSTRAINT '+QUOTENAME(@tierValueConstraint);
        EXEC sys.sp_executesql @tierValueSql;
        SET @tierValueConstraint=NULL;
        SELECT TOP (1) @tierValueConstraint=name FROM sys.check_constraints
          WHERE parent_object_id=OBJECT_ID(N'dbo.hang_thanh_vien') AND definition LIKE N'%gia_tri_toi_thieu%';
    END;
    ALTER TABLE dbo.hang_thanh_vien DROP COLUMN gia_tri_toi_thieu;
END;

-- Thẻ có thể được tạo trước khi khách đủ điều kiện xếp hạng.
IF COL_LENGTH(N'dbo.the_thanh_vien', N'id_hang_thanh_vien') IS NOT NULL
BEGIN
    ALTER TABLE dbo.the_thanh_vien ALTER COLUMN id_hang_thanh_vien BIGINT NULL;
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
                                 id_dat_phong          BIGINT        NOT NULL CONSTRAINT FK_su_dung_dich_vu_dat_phong REFERENCES dat_phong(id_dat_phong),
                                 id_dich_vu            BIGINT        NOT NULL REFERENCES dich_vu(id_dich_vu),
                                 so_luong              NUMERIC(10,2) NOT NULL CHECK (so_luong > 0),
                                 thanh_tien            NUMERIC(14,0) NOT NULL CHECK (thanh_tien >= 0),
                                 tien_giam_gia         NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (tien_giam_gia >= 0),
                                 thoi_gian_su_dung     DATETIME2     NOT NULL DEFAULT GETDATE()
);
END;

-- Migrate earlier versions: service usage belongs to a booking, not to a room detail.
-- This block also runs safely when the schema is already on the new column.
IF COL_LENGTH(N'dbo.su_dung_dich_vu', N'id_dat_phong') IS NULL
    ALTER TABLE dbo.su_dung_dich_vu ADD id_dat_phong BIGINT NULL;
IF COL_LENGTH(N'dbo.su_dung_dich_vu', N'id_dat_phong_chi_tiet') IS NOT NULL
BEGIN
    -- Dynamic SQL is required because SQL Server compiles a whole batch before
    -- executing ALTER TABLE ADD COLUMN above.
    EXEC sys.sp_executesql N'UPDATE sd SET id_dat_phong = ct.id_dat_phong
        FROM dbo.su_dung_dich_vu sd
        JOIN dbo.dat_phong_chi_tiet ct ON ct.id_dat_phong_chi_tiet = sd.id_dat_phong_chi_tiet
        WHERE sd.id_dat_phong IS NULL;';
    DECLARE @sddvFk sysname, @sddvSql nvarchar(max);
    WHILE 1=1
    BEGIN
        SET @sddvFk=NULL;
        SELECT TOP (1) @sddvFk= fk.name
        FROM sys.foreign_keys fk
        JOIN sys.foreign_key_columns fkc ON fkc.constraint_object_id=fk.object_id
        JOIN sys.columns col ON col.object_id=fkc.parent_object_id AND col.column_id=fkc.parent_column_id
        WHERE fk.parent_object_id=OBJECT_ID(N'dbo.su_dung_dich_vu') AND col.name=N'id_dat_phong_chi_tiet';
        IF @sddvFk IS NULL BREAK;
        SET @sddvSql=N'ALTER TABLE dbo.su_dung_dich_vu DROP CONSTRAINT '+QUOTENAME(@sddvFk)+N';';
        EXEC sys.sp_executesql @sddvSql;
    END;
    IF EXISTS (SELECT 1 FROM sys.indexes WHERE object_id=OBJECT_ID(N'dbo.su_dung_dich_vu') AND name=N'ix_su_dung_dich_vu_dat')
        DROP INDEX ix_su_dung_dich_vu_dat ON dbo.su_dung_dich_vu;
    EXEC sys.sp_executesql N'ALTER TABLE dbo.su_dung_dich_vu DROP COLUMN id_dat_phong_chi_tiet;';
    EXEC sys.sp_executesql N'ALTER TABLE dbo.su_dung_dich_vu ALTER COLUMN id_dat_phong BIGINT NOT NULL;';
END;
IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name=N'FK_su_dung_dich_vu_dat_phong')
    EXEC sys.sp_executesql N'ALTER TABLE dbo.su_dung_dich_vu ADD CONSTRAINT FK_su_dung_dich_vu_dat_phong
        FOREIGN KEY (id_dat_phong) REFERENCES dbo.dat_phong(id_dat_phong);';

-- Trạng thái sử dụng dịch vụ và liên kết nhiệm vụ dọn phòng.
IF COL_LENGTH(N'dbo.su_dung_dich_vu', N'trang_thai') IS NULL
    ALTER TABLE dbo.su_dung_dich_vu ADD trang_thai NVARCHAR(25) NOT NULL
        CONSTRAINT DF_su_dung_dich_vu_trang_thai DEFAULT 'DA_HOAN_THANH';

IF COL_LENGTH(N'dbo.nhiem_vu_don_phong', N'loai_nhiem_vu') IS NULL
    ALTER TABLE dbo.nhiem_vu_don_phong ADD loai_nhiem_vu NVARCHAR(30) NOT NULL
        CONSTRAINT DF_nhiem_vu_don_phong_loai DEFAULT 'SAU_TRA_PHONG';
IF COL_LENGTH(N'dbo.nhiem_vu_don_phong', N'id_su_dung_dich_vu') IS NULL
    ALTER TABLE dbo.nhiem_vu_don_phong ADD id_su_dung_dich_vu BIGINT NULL;
IF COL_LENGTH(N'dbo.nhiem_vu_don_phong', N'thoi_gian_yeu_cau') IS NULL
    ALTER TABLE dbo.nhiem_vu_don_phong ADD thoi_gian_yeu_cau DATETIME2 NULL;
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
                            id_dat_phong           BIGINT        NULL REFERENCES dat_phong(id_dat_phong),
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

-- Bo sung phuong thuc chuyen khoan cho ca database da tao truoc do.
IF OBJECT_ID(N'dbo.thanh_toan', N'U') IS NOT NULL
BEGIN
    DECLARE @paymentMethodCheck sysname, @paymentMethodSql nvarchar(max);
    WHILE 1 = 1
    BEGIN
        SET @paymentMethodCheck = NULL;
        SELECT TOP (1) @paymentMethodCheck = cc.name
        FROM sys.check_constraints cc
        WHERE cc.parent_object_id = OBJECT_ID(N'dbo.thanh_toan')
          AND cc.definition LIKE '%phuong_thuc_thanh_toan%';
        IF @paymentMethodCheck IS NULL BREAK;
        SET @paymentMethodSql = N'ALTER TABLE dbo.thanh_toan DROP CONSTRAINT ' + QUOTENAME(@paymentMethodCheck) + N';';
        EXEC sys.sp_executesql @paymentMethodSql;
    END;
    ALTER TABLE dbo.thanh_toan WITH CHECK ADD CONSTRAINT CK_thanh_toan_phuong_thuc CHECK
        (phuong_thuc_thanh_toan IN (N'Tiền mặt', N'Chuyển khoản', N'VNPay', N'Thẻ', 'TIEN_MAT', 'CHUYEN_KHOAN', 'VNPAY', 'THE')
         AND (phuong_thuc_thanh_toan NOT IN (N'Thẻ', 'THE') OR id_the_thanh_vien IS NOT NULL));
END;

-- Keep nullable booking IDs only for legacy standalone transactions; new payments require a booking in application logic.
IF OBJECT_ID(N'dbo.thanh_toan', N'U') IS NOT NULL AND COL_LENGTH(N'dbo.thanh_toan', N'id_dat_phong') IS NOT NULL
    ALTER TABLE dbo.thanh_toan ALTER COLUMN id_dat_phong BIGINT NULL;

-- Bảng hóa đơn cũ được giữ nguyên để bảo toàn dữ liệu; ứng dụng hiện tại tổng hợp hóa đơn từ đơn và giao dịch.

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
                          id_dat_phong_chi_tiet  BIGINT   NOT NULL REFERENCES dat_phong_chi_tiet(id_dat_phong_chi_tiet),
                          id_khach_hang BIGINT   NOT NULL REFERENCES khach_hang(id_khach_hang),
                          diem_danh_gia SMALLINT NOT NULL CHECK (diem_danh_gia BETWEEN 1 AND 5),
                          binh_luan     NVARCHAR(MAX),
                          bi_an         BIT      NOT NULL DEFAULT 0,
                          an_danh       BIT      NOT NULL DEFAULT 0,
                          ly_do_an      NVARCHAR(255),
                          phan_hoi      NVARCHAR(1000),
                          thoi_gian_phan_hoi DATETIME2(0),
                          thoi_gian_danh_gia DATETIME2(0) NOT NULL DEFAULT SYSDATETIME()
);
END;

IF OBJECT_ID(N'dbo.danh_gia', N'U') IS NOT NULL AND COL_LENGTH(N'dbo.danh_gia', N'thoi_gian_danh_gia') IS NULL
BEGIN
    ALTER TABLE dbo.danh_gia ADD thoi_gian_danh_gia DATETIME2(0) NOT NULL
        CONSTRAINT DF_danh_gia_thoi_gian DEFAULT SYSDATETIME();
END;

IF OBJECT_ID(N'dbo.danh_gia', N'U') IS NOT NULL AND COL_LENGTH(N'dbo.danh_gia', N'an_danh') IS NULL
    ALTER TABLE dbo.danh_gia ADD an_danh BIT NOT NULL CONSTRAINT DF_danh_gia_an_danh DEFAULT 0;
IF OBJECT_ID(N'dbo.danh_gia', N'U') IS NOT NULL AND COL_LENGTH(N'dbo.danh_gia', N'phan_hoi') IS NULL
    ALTER TABLE dbo.danh_gia ADD phan_hoi NVARCHAR(1000) NULL;
IF OBJECT_ID(N'dbo.danh_gia', N'U') IS NOT NULL AND COL_LENGTH(N'dbo.danh_gia', N'thoi_gian_phan_hoi') IS NULL
    ALTER TABLE dbo.danh_gia ADD thoi_gian_phan_hoi DATETIME2(0) NULL;

-- ---------------------------------------------------------------------
-- NHOM NHAN SU VA THU CHI
-- ---------------------------------------------------------------------
IF OBJECT_ID(N'dbo.bang_luong', N'U') IS NULL
BEGIN
CREATE TABLE bang_luong (
                            id_bang_luong  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                            id_nhan_vien   BIGINT        NOT NULL REFERENCES nhan_vien(id_nhan_vien),
                            thoi_gian_nhan DATE          NOT NULL,
                            so_cong         INT           NOT NULL CONSTRAINT DF_bang_luong_so_cong DEFAULT 28,
                            luong_co_ban   NUMERIC(14,0) NOT NULL,
                            phu_cap        NUMERIC(14,0) NOT NULL DEFAULT 0,
                            khau_tru       NUMERIC(14,0) NOT NULL DEFAULT 0,
                            luong_tong     NUMERIC(14,0) NOT NULL,
                            trang_thai     NVARCHAR(25)   NOT NULL DEFAULT N'Chờ cập nhật'
                                CHECK (trang_thai IN (N'Chờ cập nhật', N'Đã xác nhận', 'CHO_CAP_NHAT', 'DA_XAC_NHAN')),
                            CONSTRAINT CK_bang_luong_so_cong CHECK (so_cong BETWEEN 0 AND 31),
                            CONSTRAINT CK_bang_luong_luong_tong_so_cong CHECK
                                (luong_tong = ROUND(luong_co_ban * so_cong / 28.0, 0) + phu_cap - khau_tru)
);
END;

IF OBJECT_ID(N'dbo.bang_luong', N'U') IS NOT NULL AND COL_LENGTH(N'dbo.bang_luong', N'so_cong') IS NULL
    ALTER TABLE dbo.bang_luong ADD so_cong INT NOT NULL CONSTRAINT DF_bang_luong_so_cong DEFAULT 28;
GO

-- Migrate older payroll rows to the 28-day baseline while preserving their
-- existing full-month totals, then enforce the new attendance-based formula.
IF OBJECT_ID(N'dbo.bang_luong', N'U') IS NOT NULL
BEGIN
    DECLARE @payrollDaysDefaultName SYSNAME, @payrollDaysDefaultValue NVARCHAR(100),
            @payrollConstraint SYSNAME, @payrollSql NVARCHAR(MAX), @payrollDefaultInt INT;

    SELECT TOP (1) @payrollDaysDefaultName=dc.name,
                   @payrollDaysDefaultValue=dc.definition
    FROM sys.default_constraints dc
    JOIN sys.columns c ON c.object_id=dc.parent_object_id AND c.column_id=dc.parent_column_id
    WHERE dc.parent_object_id=OBJECT_ID(N'dbo.bang_luong') AND c.name=N'so_cong';

    SET @payrollDefaultInt = TRY_CONVERT(INT, REPLACE(REPLACE(REPLACE(@payrollDaysDefaultValue,N'(',N''),N')',N''),N' ',N''));
    -- Earlier application versions saved attendance as 0 while still storing
    -- the full-month salary. Repair those legacy rows regardless of the
    -- current DEFAULT constraint (it may already have been changed to 28).
    UPDATE dbo.bang_luong
    SET so_cong=28
    WHERE so_cong=0 AND luong_tong=luong_co_ban+phu_cap-khau_tru;

    IF @payrollDaysDefaultName IS NOT NULL AND ISNULL(@payrollDefaultInt,-1) <> 28
    BEGIN
        SET @payrollSql=N'ALTER TABLE dbo.bang_luong DROP CONSTRAINT '+QUOTENAME(@payrollDaysDefaultName)+N';';
        EXEC sys.sp_executesql @payrollSql;
        SET @payrollDaysDefaultName=NULL;
    END;
    IF @payrollDaysDefaultName IS NULL
        ALTER TABLE dbo.bang_luong ADD CONSTRAINT DF_bang_luong_so_cong DEFAULT 28 FOR so_cong;

    WHILE 1=1
    BEGIN
        SELECT TOP (1) @payrollConstraint=cc.name
        FROM sys.check_constraints cc
        WHERE cc.parent_object_id=OBJECT_ID(N'dbo.bang_luong')
          AND cc.definition LIKE N'%so_cong%';
        IF @payrollConstraint IS NULL BREAK;
        SET @payrollSql=N'ALTER TABLE dbo.bang_luong DROP CONSTRAINT '+QUOTENAME(@payrollConstraint)+N';';
        EXEC sys.sp_executesql @payrollSql;
        SET @payrollConstraint=NULL;
    END;
    ALTER TABLE dbo.bang_luong ADD CONSTRAINT CK_bang_luong_so_cong CHECK (so_cong BETWEEN 0 AND 31);

    WHILE 1=1
    BEGIN
        SELECT TOP (1) @payrollConstraint=cc.name
        FROM sys.check_constraints cc
        WHERE cc.parent_object_id=OBJECT_ID(N'dbo.bang_luong')
          AND cc.definition LIKE N'%luong_tong%';
        IF @payrollConstraint IS NULL BREAK;
        SET @payrollSql=N'ALTER TABLE dbo.bang_luong DROP CONSTRAINT '+QUOTENAME(@payrollConstraint)+N';';
        EXEC sys.sp_executesql @payrollSql;
        SET @payrollConstraint=NULL;
    END;
    UPDATE dbo.bang_luong
    SET luong_tong=ROUND(luong_co_ban * so_cong / 28.0, 0) + phu_cap - khau_tru;
    ALTER TABLE dbo.bang_luong ADD CONSTRAINT CK_bang_luong_luong_tong_so_cong CHECK
        (luong_tong=ROUND(luong_co_ban * so_cong / 28.0, 0) + phu_cap - khau_tru);
END;

IF OBJECT_ID(N'dbo.danh_muc_chi', N'U') IS NULL
BEGIN
CREATE TABLE danh_muc_chi (
                              id_danh_muc  BIGINT        IDENTITY(1,1) PRIMARY KEY,
                              ten_danh_muc NVARCHAR(100) NOT NULL UNIQUE,
                              loai_chi_phi NVARCHAR(25)   NOT NULL
                                  CHECK (loai_chi_phi IN (N'Nhân sự', N'Vật tư', N'Khác', N'Vận hành', 'NHAN_SU', 'VAT_TU', 'KHAC', 'VAN_HANH'))
);
END;

-- Số tiền không còn thuộc danh mục; xóa cột cũ và các ràng buộc đi kèm.
IF COL_LENGTH('dbo.danh_muc_chi','so_tien') IS NOT NULL
BEGIN
    DECLARE @categoryAmountConstraint SYSNAME;
    DECLARE @categoryAmountSql NVARCHAR(MAX);
    SELECT TOP (1) @categoryAmountConstraint = name
    FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.danh_muc_chi') AND definition LIKE N'%so_tien%';
    WHILE @categoryAmountConstraint IS NOT NULL
    BEGIN
        SET @categoryAmountSql = N'ALTER TABLE dbo.danh_muc_chi DROP CONSTRAINT ' + QUOTENAME(@categoryAmountConstraint) + N';';
        EXEC sys.sp_executesql @categoryAmountSql;
        SET @categoryAmountConstraint = NULL;
        SELECT TOP (1) @categoryAmountConstraint = name
        FROM sys.check_constraints
        WHERE parent_object_id = OBJECT_ID(N'dbo.danh_muc_chi') AND definition LIKE N'%so_tien%';
    END;

    SELECT TOP (1) @categoryAmountConstraint = dc.name
    FROM sys.default_constraints dc
    JOIN sys.columns c ON c.object_id = dc.parent_object_id AND c.column_id = dc.parent_column_id
    WHERE dc.parent_object_id = OBJECT_ID(N'dbo.danh_muc_chi') AND c.name = N'so_tien';
    IF @categoryAmountConstraint IS NOT NULL
    BEGIN
        SET @categoryAmountSql = N'ALTER TABLE dbo.danh_muc_chi DROP CONSTRAINT ' + QUOTENAME(@categoryAmountConstraint) + N';';
        EXEC sys.sp_executesql @categoryAmountSql;
    END;
    EXEC sys.sp_executesql N'ALTER TABLE dbo.danh_muc_chi DROP COLUMN so_tien;';
END;


-- Ghi chú thuộc từng giao dịch; bỏ cột ghi chú cũ ở danh mục nếu DB đã có.
IF COL_LENGTH('dbo.danh_muc_chi','ghi_chu') IS NOT NULL
BEGIN
    DECLARE @categoryNoteCheck SYSNAME;
    DECLARE @categoryNoteSql NVARCHAR(MAX);
    SELECT TOP (1) @categoryNoteCheck = name
    FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.danh_muc_chi') AND definition LIKE N'%ghi_chu%';
    WHILE @categoryNoteCheck IS NOT NULL
    BEGIN
        SET @categoryNoteSql = N'ALTER TABLE dbo.danh_muc_chi DROP CONSTRAINT ' + QUOTENAME(@categoryNoteCheck) + N';';
        EXEC sys.sp_executesql @categoryNoteSql;
        SET @categoryNoteCheck = NULL;
        SELECT TOP (1) @categoryNoteCheck = name
        FROM sys.check_constraints
        WHERE parent_object_id = OBJECT_ID(N'dbo.danh_muc_chi') AND definition LIKE N'%ghi_chu%';
    END;

    DECLARE @categoryNoteDefault SYSNAME;
    SELECT TOP (1) @categoryNoteDefault = dc.name
    FROM sys.default_constraints dc
    JOIN sys.columns c ON c.object_id = dc.parent_object_id AND c.column_id = dc.parent_column_id
    WHERE dc.parent_object_id = OBJECT_ID(N'dbo.danh_muc_chi') AND c.name = N'ghi_chu';
    IF @categoryNoteDefault IS NOT NULL
    BEGIN
        SET @categoryNoteSql = N'ALTER TABLE dbo.danh_muc_chi DROP CONSTRAINT ' + QUOTENAME(@categoryNoteDefault) + N';';
        EXEC sys.sp_executesql @categoryNoteSql;
    END;
    EXEC sys.sp_executesql N'ALTER TABLE dbo.danh_muc_chi DROP COLUMN ghi_chu;';
END;

IF OBJECT_ID(N'dbo.bang_thu_chi', N'U') IS NULL
BEGIN
CREATE TABLE bang_thu_chi (
                              id_thu_chi    BIGINT        IDENTITY(1,1) PRIMARY KEY,
                              id_danh_muc   BIGINT        NOT NULL REFERENCES danh_muc_chi(id_danh_muc),
                              id_bang_luong BIGINT        REFERENCES bang_luong(id_bang_luong),
                              thoi_gian     DATETIME2     NOT NULL DEFAULT GETDATE(),
                              so_tien       NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK (so_tien >= 0),
                              loai_giao_dich VARCHAR(10)   NOT NULL DEFAULT 'CHI'
                                  CHECK (loai_giao_dich IN ('THU', 'CHI')),
                              ghi_chu       NVARCHAR(255) NOT NULL DEFAULT N''
);
END;


select*from danh_muc_chi
delete from bang_luong where id_bang_luong ='11'
-- Giữ số tiền giao dịch cũ khi đổi tên doanh_thu thành so_tien.
IF COL_LENGTH('dbo.bang_thu_chi','so_tien') IS NULL
    ALTER TABLE dbo.bang_thu_chi ADD so_tien NUMERIC(14,0) NOT NULL
        CONSTRAINT DF_bang_thu_chi_so_tien DEFAULT 0 WITH VALUES;
IF COL_LENGTH('dbo.bang_thu_chi','doanh_thu') IS NOT NULL
BEGIN
    DECLARE @legacyAmountSql NVARCHAR(MAX) = N'UPDATE dbo.bang_thu_chi SET so_tien = doanh_thu';
    EXEC sys.sp_executesql @legacyAmountSql;
    DECLARE @legacyAmountConstraint SYSNAME;
    SELECT TOP (1) @legacyAmountConstraint = dc.name
    FROM sys.default_constraints dc
    JOIN sys.columns c ON c.object_id = dc.parent_object_id AND c.column_id = dc.parent_column_id
    WHERE dc.parent_object_id = OBJECT_ID(N'dbo.bang_thu_chi') AND c.name = N'doanh_thu';
    IF @legacyAmountConstraint IS NOT NULL
    BEGIN
        SET @legacyAmountSql = N'ALTER TABLE dbo.bang_thu_chi DROP CONSTRAINT ' + QUOTENAME(@legacyAmountConstraint) + N';';
        EXEC sys.sp_executesql @legacyAmountSql;
    END;
    SELECT TOP (1) @legacyAmountConstraint = name
    FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.bang_thu_chi') AND definition LIKE N'%doanh_thu%';
    WHILE @legacyAmountConstraint IS NOT NULL
    BEGIN
        SET @legacyAmountSql = N'ALTER TABLE dbo.bang_thu_chi DROP CONSTRAINT ' + QUOTENAME(@legacyAmountConstraint) + N';';
        EXEC sys.sp_executesql @legacyAmountSql;
        SET @legacyAmountConstraint = NULL;
        SELECT TOP (1) @legacyAmountConstraint = name
        FROM sys.check_constraints
        WHERE parent_object_id = OBJECT_ID(N'dbo.bang_thu_chi') AND definition LIKE N'%doanh_thu%';
    END;
    EXEC sys.sp_executesql N'ALTER TABLE dbo.bang_thu_chi DROP COLUMN doanh_thu;';
END;


-- Với DB cũ, suy ra loại giao dịch từ ghi chú trước khi nâng cấp schema.
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints
               WHERE parent_object_id = OBJECT_ID(N'dbo.bang_thu_chi')
                 AND definition LIKE N'%so_tien%')
    EXEC sys.sp_executesql N'ALTER TABLE dbo.bang_thu_chi WITH CHECK ADD CONSTRAINT CK_bang_thu_chi_so_tien CHECK (so_tien >= 0);';

IF COL_LENGTH('dbo.bang_thu_chi','loai_giao_dich') IS NULL
BEGIN
    ALTER TABLE dbo.bang_thu_chi ADD loai_giao_dich VARCHAR(10) NOT NULL
        CONSTRAINT DF_bang_thu_chi_loai_giao_dich DEFAULT 'CHI' WITH VALUES;
    DECLARE @legacyTypeNoteExpression NVARCHAR(500) = CASE
        WHEN COL_LENGTH('dbo.bang_thu_chi','ghi_chu') IS NOT NULL
         AND COL_LENGTH('dbo.bang_thu_chi','noi_dung') IS NOT NULL
            THEN N'COALESCE(NULLIF([ghi_chu], N''''), [noi_dung], N'''')'
        WHEN COL_LENGTH('dbo.bang_thu_chi','ghi_chu') IS NOT NULL THEN N'[ghi_chu]'
        WHEN COL_LENGTH('dbo.bang_thu_chi','noi_dung') IS NOT NULL THEN N'[noi_dung]'
        ELSE NULL END;
    DECLARE @legacyTypeUpdateSql NVARCHAR(MAX);
    IF @legacyTypeNoteExpression IS NOT NULL
    BEGIN
        SET @legacyTypeUpdateSql = N'UPDATE dbo.bang_thu_chi SET loai_giao_dich = CASE WHEN '
             + @legacyTypeNoteExpression + N' LIKE N''%doanh thu%'' OR '
             + @legacyTypeNoteExpression + N' LIKE N''%khoản thu%'' THEN ''THU'' ELSE ''CHI'' END';
        EXEC sys.sp_executesql @legacyTypeUpdateSql;
    END;
END;

DECLARE @legacyFinanceCheck SYSNAME;
DECLARE @legacyFinanceCheckSql NVARCHAR(MAX);
SELECT TOP (1) @legacyFinanceCheck = name
FROM sys.check_constraints
WHERE parent_object_id = OBJECT_ID(N'dbo.bang_thu_chi')
  AND (definition LIKE N'%noi_dung%' OR definition LIKE N'%ghi_chu%');
WHILE @legacyFinanceCheck IS NOT NULL
BEGIN
    SET @legacyFinanceCheckSql = N'ALTER TABLE dbo.bang_thu_chi DROP CONSTRAINT ' + QUOTENAME(@legacyFinanceCheck) + N';';
    EXEC sys.sp_executesql @legacyFinanceCheckSql;
    SET @legacyFinanceCheck = NULL;
    SELECT TOP (1) @legacyFinanceCheck = name
    FROM sys.check_constraints
    WHERE parent_object_id = OBJECT_ID(N'dbo.bang_thu_chi')
      AND (definition LIKE N'%noi_dung%' OR definition LIKE N'%ghi_chu%');
END;

-- Ghi chú thuộc từng giao dịch thu chi; chuyển dữ liệu cũ từ noi_dung nếu có.
IF COL_LENGTH('dbo.bang_thu_chi','ghi_chu') IS NULL
    ALTER TABLE dbo.bang_thu_chi ADD ghi_chu NVARCHAR(255) NOT NULL
        CONSTRAINT DF_bang_thu_chi_ghi_chu DEFAULT N'' WITH VALUES;
IF COL_LENGTH('dbo.bang_thu_chi','noi_dung') IS NOT NULL
BEGIN
    DECLARE @legacyNoteCopySql NVARCHAR(MAX) =
        N'UPDATE dbo.bang_thu_chi SET ghi_chu = COALESCE(NULLIF(ghi_chu, N''''), noi_dung, N'''')';
    EXEC sys.sp_executesql @legacyNoteCopySql;

    DECLARE @legacyContentDefault SYSNAME;
    DECLARE @legacyContentDefaultSql NVARCHAR(MAX);
    SELECT TOP (1) @legacyContentDefault = dc.name
    FROM sys.default_constraints dc
    JOIN sys.columns c ON c.object_id = dc.parent_object_id AND c.column_id = dc.parent_column_id
    WHERE dc.parent_object_id = OBJECT_ID(N'dbo.bang_thu_chi') AND c.name = N'noi_dung';
    IF @legacyContentDefault IS NOT NULL
    BEGIN
        SET @legacyContentDefaultSql = N'ALTER TABLE dbo.bang_thu_chi DROP CONSTRAINT ' + QUOTENAME(@legacyContentDefault) + N';';
        EXEC sys.sp_executesql @legacyContentDefaultSql;
    END;
    EXEC sys.sp_executesql N'ALTER TABLE dbo.bang_thu_chi DROP COLUMN noi_dung;';
END;

-- Migrate bảng thu chi hiện hữu sang một sổ giao dịch dùng chung.
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_bang_thu_chi_loai_giao_dich')
    ALTER TABLE dbo.bang_thu_chi ADD CONSTRAINT CK_bang_thu_chi_loai_giao_dich CHECK (loai_giao_dich IN ('THU','CHI'));

IF NOT EXISTS (SELECT 1 FROM dbo.danh_muc_chi WHERE ten_danh_muc=N'Doanh thu khác')
    INSERT INTO dbo.danh_muc_chi(ten_danh_muc,loai_chi_phi)
    VALUES (N'Doanh thu khác',N'Khác');

-- Các bảng quỹ cũ được giữ lại để bảo toàn dữ liệu; ứng dụng hiện tại không sử dụng chúng.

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
        ('lich_su_doi_phong','id_phong_cu'),
        ('lich_su_doi_phong','id_phong_moi'),('nhiem_vu_don_phong','id_phong'),
        ('danh_gia','id_phong'),('danh_gia','id_dat_phong'),
        ('nhan_vien','id_vai_tro')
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

-- A review now points to one room line. Both booking and room are reached
-- through dat_phong_chi_tiet, avoiding duplicate/independent foreign keys.
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL AND COL_LENGTH('dbo.danh_gia','id_dat_phong_chi_tiet') IS NULL
    ALTER TABLE dbo.danh_gia ADD id_dat_phong_chi_tiet BIGINT NULL;
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL
   AND COL_LENGTH('dbo.danh_gia','id_dat_phong') IS NOT NULL
   AND COL_LENGTH('dbo.danh_gia','id_phong') IS NOT NULL
BEGIN
    EXEC sys.sp_executesql N'
        UPDATE dg SET id_dat_phong_chi_tiet=ct.id_dat_phong_chi_tiet
        FROM dbo.danh_gia dg JOIN dbo.dat_phong_chi_tiet ct
          ON ct.id_dat_phong=dg.id_dat_phong
         AND (ct.id_phong=dg.id_phong OR EXISTS (
                SELECT 1 FROM dbo.lich_su_doi_phong ls
                WHERE ls.id_dat_phong_chi_tiet=ct.id_dat_phong_chi_tiet
                  AND (ls.id_phong_moi=dg.id_phong OR ls.id_phong_cu=dg.id_phong)))
        WHERE dg.id_dat_phong_chi_tiet IS NULL;';
END;
-- If the former room link is stale, a booking with exactly one room line is
-- still an unambiguous match. Never guess for bookings with multiple rooms.
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL
   AND COL_LENGTH('dbo.danh_gia','id_dat_phong') IS NOT NULL
BEGIN
    EXEC sys.sp_executesql N'
        ;WITH single_room_booking AS (
            SELECT id_dat_phong, MIN(id_dat_phong_chi_tiet) AS id_dat_phong_chi_tiet
            FROM dbo.dat_phong_chi_tiet
            GROUP BY id_dat_phong
            HAVING COUNT(*) = 1
        )
        UPDATE dg SET id_dat_phong_chi_tiet = one_room.id_dat_phong_chi_tiet
        FROM dbo.danh_gia dg
        JOIN single_room_booking one_room ON one_room.id_dat_phong = dg.id_dat_phong
        WHERE dg.id_dat_phong_chi_tiet IS NULL;';
END;
-- Recover rows from databases where the legacy booking/room columns were
-- already removed: use customer + review time only when exactly one stay line
-- matches, so multi-room or overlapping stays are never guessed.
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL
BEGIN
    ;WITH review_candidates AS (
        SELECT dg.id_danh_gia,
               MIN(ct.id_dat_phong_chi_tiet) AS id_dat_phong_chi_tiet
        FROM dbo.danh_gia dg
        JOIN dbo.dat_phong dp ON dp.id_khach_hang = dg.id_khach_hang
        JOIN dbo.dat_phong_chi_tiet ct ON ct.id_dat_phong = dp.id_dat_phong
        WHERE dg.id_dat_phong_chi_tiet IS NULL
          AND dg.thoi_gian_danh_gia >= COALESCE(ct.thoi_gian_check_in, dp.thoi_gian_nhan_phong)
          AND dg.thoi_gian_danh_gia < DATEADD(DAY, 2, COALESCE(ct.thoi_gian_check_out, dp.thoi_gian_tra_phong))
        GROUP BY dg.id_danh_gia
        HAVING COUNT(*) = 1
    )
    UPDATE dg SET id_dat_phong_chi_tiet = rc.id_dat_phong_chi_tiet
    FROM dbo.danh_gia dg
    JOIN review_candidates rc ON rc.id_danh_gia = dg.id_danh_gia;
END;
-- Repair the confirmed legacy row shown in the review list: review 8 belongs
-- to booking/detail 31 in room W0104. All identifiers and the guest link are
-- checked so this is a no-op on databases that do not contain that exact row.
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL
   AND COL_LENGTH('dbo.danh_gia','id_dat_phong_chi_tiet') IS NOT NULL
   AND EXISTS (SELECT 1 FROM dbo.dat_phong_chi_tiet WHERE id_dat_phong_chi_tiet=31 AND id_dat_phong=31)
BEGIN
    UPDATE dg SET id_dat_phong_chi_tiet=ct.id_dat_phong_chi_tiet
    FROM dbo.danh_gia dg
    JOIN dbo.dat_phong dp ON dp.id_dat_phong=31 AND dp.id_khach_hang=dg.id_khach_hang
    JOIN dbo.dat_phong_chi_tiet ct ON ct.id_dat_phong_chi_tiet=31 AND ct.id_dat_phong=dp.id_dat_phong
    JOIN dbo.phong p ON p.id_phong=ct.id_phong AND p.ma_phong=N'W0104'
    WHERE dg.id_danh_gia=8 AND dg.id_dat_phong_chi_tiet IS NULL
      AND dg.thoi_gian_danh_gia >= DATEADD(DAY,-1,dp.thoi_gian_nhan_phong)
      AND dg.thoi_gian_danh_gia < DATEADD(DAY,30,dp.thoi_gian_tra_phong);
END;
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL AND EXISTS (SELECT 1 FROM dbo.danh_gia WHERE id_dat_phong_chi_tiet IS NULL)
BEGIN
    DECLARE @orphanReviewIds NVARCHAR(1500), @orphanReviewMessage NVARCHAR(2048);
    IF COL_LENGTH('dbo.danh_gia','id_dat_phong') IS NOT NULL
       AND COL_LENGTH('dbo.danh_gia','id_phong') IS NOT NULL
        EXEC sys.sp_executesql N'SELECT id_danh_gia, id_dat_phong, id_phong FROM dbo.danh_gia WHERE id_dat_phong_chi_tiet IS NULL;';
    ELSE IF COL_LENGTH('dbo.danh_gia','id_dat_phong') IS NOT NULL
        EXEC sys.sp_executesql N'SELECT id_danh_gia, id_dat_phong FROM dbo.danh_gia WHERE id_dat_phong_chi_tiet IS NULL;';
    SELECT @orphanReviewIds = STRING_AGG(CONVERT(NVARCHAR(MAX), id_danh_gia), N', ')
    FROM (SELECT TOP (20) id_danh_gia FROM dbo.danh_gia WHERE id_dat_phong_chi_tiet IS NULL ORDER BY id_danh_gia) orphaned;
    SET @orphanReviewMessage = N'Cannot migrate reviews. No data was dropped. Unmatched review IDs: '
        + COALESCE(@orphanReviewIds, N'(not available)')
        + N'. Check their old booking/room references and room-change history.';
    THROW 51002, @orphanReviewMessage, 1;
END;
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL AND EXISTS (
    SELECT 1 FROM sys.columns WHERE object_id=OBJECT_ID('dbo.danh_gia') AND name='id_dat_phong_chi_tiet' AND is_nullable=1)
    ALTER TABLE dbo.danh_gia ALTER COLUMN id_dat_phong_chi_tiet BIGINT NOT NULL;
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL AND NOT EXISTS (
    SELECT 1
    FROM sys.foreign_key_columns fkc
    JOIN sys.columns c ON c.object_id=fkc.parent_object_id AND c.column_id=fkc.parent_column_id
    JOIN sys.foreign_key_columns rkc ON rkc.constraint_object_id=fkc.constraint_object_id
    JOIN sys.columns rc ON rc.object_id=rkc.referenced_object_id AND rc.column_id=rkc.referenced_column_id
    WHERE fkc.parent_object_id=OBJECT_ID('dbo.danh_gia')
      AND c.name='id_dat_phong_chi_tiet'
      AND rkc.referenced_object_id=OBJECT_ID('dbo.dat_phong_chi_tiet')
      AND rc.name='id_dat_phong_chi_tiet')
    ALTER TABLE dbo.danh_gia ADD CONSTRAINT FK_danh_gia_dat_phong_chi_tiet
      FOREIGN KEY(id_dat_phong_chi_tiet) REFERENCES dbo.dat_phong_chi_tiet(id_dat_phong_chi_tiet);
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL
BEGIN
    WHILE 1=1
    BEGIN
        SELECT TOP(1) @constraint=kc.name
        FROM sys.key_constraints kc
        JOIN sys.index_columns ic ON ic.object_id=kc.parent_object_id AND ic.index_id=kc.unique_index_id
        JOIN sys.columns c ON c.object_id=ic.object_id AND c.column_id=ic.column_id
        WHERE kc.parent_object_id=OBJECT_ID('dbo.danh_gia') AND kc.type='UQ' AND c.name='id_dat_phong';
        IF @constraint IS NULL BREAK;
        SET @sql=N'ALTER TABLE dbo.danh_gia DROP CONSTRAINT '+QUOTENAME(@constraint);
        EXEC sys.sp_executesql @sql;
        SET @constraint=NULL;
    END;
    WHILE 1=1
    BEGIN
        SELECT TOP(1) @constraint=i.name
        FROM sys.indexes i
        JOIN sys.index_columns ic ON ic.object_id=i.object_id AND ic.index_id=i.index_id
        JOIN sys.columns c ON c.object_id=ic.object_id AND c.column_id=ic.column_id
        WHERE i.object_id=OBJECT_ID('dbo.danh_gia') AND i.type>0
          AND i.is_primary_key=0 AND i.is_unique_constraint=0
          AND c.name IN ('id_dat_phong','id_phong');
        IF @constraint IS NULL BREAK;
        SET @sql=N'DROP INDEX '+QUOTENAME(@constraint)+N' ON dbo.danh_gia';
        EXEC sys.sp_executesql @sql;
        SET @constraint=NULL;
    END;
END;
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL AND COL_LENGTH('dbo.danh_gia','id_phong') IS NOT NULL
    ALTER TABLE dbo.danh_gia DROP COLUMN id_phong;
IF OBJECT_ID('dbo.danh_gia','U') IS NOT NULL AND COL_LENGTH('dbo.danh_gia','id_dat_phong') IS NOT NULL
    ALTER TABLE dbo.danh_gia DROP COLUMN id_dat_phong;

IF COL_LENGTH('dbo.khach_hang','thoi_gian_tao') IS NULL
    ALTER TABLE dbo.khach_hang ADD thoi_gian_tao DATETIME2 NOT NULL CONSTRAINT DF_khach_hang_thoi_gian_tao DEFAULT GETDATE();
IF COL_LENGTH('dbo.khach_hang','trang_thai') IS NULL
    ALTER TABLE dbo.khach_hang ADD trang_thai NVARCHAR(20) NOT NULL CONSTRAINT DF_khach_hang_trang_thai DEFAULT ('HOAT_DONG');
IF NOT EXISTS (
    SELECT 1 FROM sys.default_constraints dc
    JOIN sys.columns c ON c.default_object_id=dc.object_id
    WHERE dc.parent_object_id=OBJECT_ID('dbo.khach_hang')
      AND c.name='thoi_gian_tao'
      AND dc.definition LIKE '%getdate%'
)
BEGIN
    SET @constraint=NULL;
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
END;

-- Moi ho so khach hang phai gan voi mot tai khoan nguoi dung; mot tai khoan chi gan mot khach hang.
IF EXISTS (SELECT 1 FROM dbo.khach_hang WHERE id_nguoi_dung IS NULL)
    THROW 51003, 'Cannot require customer accounts while khach_hang rows still have NULL id_nguoi_dung. Link or remove those rows first.', 1;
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
IF EXISTS (
    SELECT 1 FROM sys.indexes
    WHERE object_id = OBJECT_ID('dbo.khach_hang')
      AND name = 'UX_khach_hang_id_nguoi_dung_not_null'
)
    DROP INDEX UX_khach_hang_id_nguoi_dung_not_null ON dbo.khach_hang;
IF EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id=OBJECT_ID('dbo.khach_hang') AND name='id_nguoi_dung' AND is_nullable=1
)
    ALTER TABLE dbo.khach_hang ALTER COLUMN id_nguoi_dung BIGINT NOT NULL;
IF NOT EXISTS (
    SELECT 1 FROM sys.indexes i
    WHERE i.object_id = OBJECT_ID('dbo.khach_hang')
      AND i.name = 'UX_khach_hang_id_nguoi_dung'
)
    CREATE UNIQUE INDEX UX_khach_hang_id_nguoi_dung
        ON dbo.khach_hang(id_nguoi_dung);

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
      AND cc.definition LIKE '%trang_thai%'
      AND NOT EXISTS (
          SELECT 1 FROM sys.check_constraints current_check
          WHERE current_check.parent_object_id=cc.parent_object_id
            AND current_check.name=CASE cc.parent_object_id
                  WHEN OBJECT_ID('dbo.dat_phong') THEN 'CK_dat_phong_trang_thai'
                  ELSE 'CK_dat_phong_chi_tiet_trang_thai' END
      );
OPEN status_check_cursor;
FETCH NEXT FROM status_check_cursor INTO @statusCheckName, @statusCheckTable;
WHILE @@FETCH_STATUS = 0
BEGIN
    SET @statusCheckSql = N'ALTER TABLE ' + @statusCheckTable
        + N' DROP CONSTRAINT [' + REPLACE(@statusCheckName, N']', N']]') + N'];';
    EXEC sys.sp_executesql @statusCheckSql;
    FETCH NEXT FROM status_check_cursor INTO @statusCheckName, @statusCheckTable;
END;
CLOSE status_check_cursor;
DEALLOCATE status_check_cursor;
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.dat_phong') AND name='CK_dat_phong_trang_thai')
    ALTER TABLE dbo.dat_phong WITH CHECK ADD CONSTRAINT CK_dat_phong_trang_thai CHECK
        (trang_thai IN (N'Tạm giữ',N'Chưa xác nhận',N'Đã xác nhận',N'Khách đang ở',N'Đã trả phòng',N'Đã hủy',N'Không đến',N'Không thành công',
                        'TAM_GIU','CHUA_XAC_NHAN','DA_XAC_NHAN','KHACH_DANG_O','DA_TRA_PHONG','DA_HUY','KHONG_DEN','KHONG_THANH_CONG'));
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE parent_object_id=OBJECT_ID('dbo.dat_phong_chi_tiet') AND name='CK_dat_phong_chi_tiet_trang_thai')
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
IF EXISTS (
    SELECT 1 FROM sys.columns
    WHERE object_id=OBJECT_ID('dbo.ma_giam_gia') AND name='id_hang_thanh_vien' AND is_nullable=0
)
    ALTER TABLE dbo.ma_giam_gia ALTER COLUMN id_hang_thanh_vien BIGINT NULL;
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
    ALTER TABLE dbo.ma_giam_gia ADD chi_danh_cho_khach_duoc_cap BIT NOT NULL CONSTRAINT DF_ma_giam_gia_chi_danh DEFAULT 1;
IF COL_LENGTH('dbo.ma_giam_gia','chi_danh_cho_khach_chua_co_hang') IS NULL
    ALTER TABLE dbo.ma_giam_gia ADD chi_danh_cho_khach_chua_co_hang BIT NOT NULL CONSTRAINT DF_ma_giam_gia_chua_co_hang DEFAULT 0;
IF COL_LENGTH('dbo.ma_giam_gia','so_luong') IS NULL
BEGIN
    IF COL_LENGTH('dbo.ma_giam_gia','so_luot_ban_dau') IS NOT NULL
        EXEC sys.sp_rename N'dbo.ma_giam_gia.so_luot_ban_dau', N'so_luong', N'COLUMN';
    ELSE
        ALTER TABLE dbo.ma_giam_gia ADD so_luong INT NOT NULL CONSTRAINT DF_ma_giam_gia_so_luong DEFAULT 0;
END;
IF COL_LENGTH('dbo.ma_giam_gia','so_luot_ban_dau') IS NOT NULL
    EXEC sys.sp_executesql N'UPDATE dbo.ma_giam_gia SET so_luong=so_luot_ban_dau WHERE so_luong=0 AND so_luot_ban_dau>0;';
IF COL_LENGTH('dbo.ma_giam_gia','don_hang_toi_thieu') IS NULL
    ALTER TABLE dbo.ma_giam_gia ADD don_hang_toi_thieu NUMERIC(14,0) NOT NULL CONSTRAINT DF_ma_giam_gia_don_toi_thieu DEFAULT 0;
IF COL_LENGTH('dbo.ma_giam_gia','gia_tri_toi_da') IS NULL
    ALTER TABLE dbo.ma_giam_gia ADD gia_tri_toi_da NUMERIC(14,0) NULL;
IF COL_LENGTH('dbo.ma_giam_gia','pham_vi_ap_dung') IS NULL
    ALTER TABLE dbo.ma_giam_gia ADD pham_vi_ap_dung NVARCHAR(20) NOT NULL CONSTRAINT DF_ma_giam_gia_pham_vi DEFAULT N'TIEN_PHONG';
-- Legacy coupons did not store the original quota. Backfill it once from
-- remaining quota plus known redemptions; new coupons always use the entered quota.
EXEC sys.sp_executesql N'
    UPDATE mg
    SET so_luong = mg.so_luot_con_dung +
        CASE WHEN usedCount.so_luot_da_dung > bookingCount.so_luot_da_dung
             THEN usedCount.so_luot_da_dung ELSE bookingCount.so_luot_da_dung END
    FROM dbo.ma_giam_gia mg
    OUTER APPLY (
        SELECT COUNT(*) AS so_luot_da_dung
        FROM dbo.khach_hang_ma_giam_gia g
        WHERE g.id_ma_giam_gia=mg.id_ma_giam_gia AND g.trang_thai=''DA_SU_DUNG''
    ) usedCount
    OUTER APPLY (
        SELECT COUNT(*) AS so_luot_da_dung
        FROM dbo.dat_phong dp
        WHERE dp.id_ma_giam_gia=mg.id_ma_giam_gia
    ) bookingCount
    WHERE (mg.so_luong=0
           OR (mg.so_luong=mg.so_luot_con_dung
               AND (usedCount.so_luot_da_dung>0 OR bookingCount.so_luot_da_dung>0)))
      AND (mg.so_luot_con_dung>0 OR usedCount.so_luot_da_dung>0 OR bookingCount.so_luot_da_dung>0);';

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

-- One-time cleanup requested for the existing coupon test data.
-- Keep this guarded so coupons created later through the website survive reruns.
IF NOT EXISTS (SELECT 1 FROM sys.extended_properties WHERE class=0 AND name=N'TheRoyal_ClearExistingCoupons_20261209')
BEGIN
    DECLARE @existingCouponIds TABLE (id_ma_giam_gia BIGINT PRIMARY KEY);
    INSERT INTO @existingCouponIds(id_ma_giam_gia)
    SELECT id_ma_giam_gia FROM dbo.ma_giam_gia;

    UPDATE dbo.dat_phong SET id_ma_giam_gia=NULL
    WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @existingCouponIds);
    DELETE dbo.khach_hang_ma_giam_gia
    WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @existingCouponIds);
    DELETE dbo.ma_giam_gia
    WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @existingCouponIds);

    EXEC sys.sp_addextendedproperty
        @name=N'TheRoyal_ClearExistingCoupons_20261209',
        @value=N'Existing coupons and grants cleared once on 2026-12-09.';
END;

-- Remove the old built-in demonstration coupons once. Keep future web-created
-- coupons (even if they reuse one of these codes) when this script is rerun.
IF NOT EXISTS (SELECT 1 FROM sys.extended_properties WHERE class=0 AND name=N'TheRoyal_CouponSeedCleanup_20261208')
BEGIN
    DECLARE @couponSeedIds TABLE (id_ma_giam_gia BIGINT PRIMARY KEY);
    INSERT INTO @couponSeedIds(id_ma_giam_gia)
    SELECT id_ma_giam_gia FROM dbo.ma_giam_gia
    WHERE ma_giam_gia IN ('WELCOME10','SUMMER20','LOYAL500K','NEWYR25','FLASH15',
                          'VIP1M','BDAY30','CORP10','EARLYBIRD','WEEKEND12');

    UPDATE dbo.dat_phong SET id_ma_giam_gia=NULL
    WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @couponSeedIds);
    DELETE dbo.khach_hang_ma_giam_gia
    WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @couponSeedIds);
    DELETE dbo.ma_giam_gia
    WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @couponSeedIds);

    EXEC sys.sp_addextendedproperty
        @name=N'TheRoyal_CouponSeedCleanup_20261208',
        @value=N'Old built-in demonstration coupons removed once.';
END;

-- Remove the two temporary coupons shown during the December 2026 setup once.
IF NOT EXISTS (SELECT 1 FROM sys.extended_properties WHERE class=0 AND name=N'TheRoyal_RemoveWeekendTestCoupons_20261208')
BEGIN
    DECLARE @weekendTestCouponIds TABLE (id_ma_giam_gia BIGINT PRIMARY KEY);
    INSERT INTO @weekendTestCouponIds(id_ma_giam_gia)
    SELECT id_ma_giam_gia FROM dbo.ma_giam_gia WHERE ma_giam_gia IN ('WEEKEND13','WEEKEND14');

    UPDATE dbo.dat_phong SET id_ma_giam_gia=NULL
    WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @weekendTestCouponIds);
    DELETE dbo.khach_hang_ma_giam_gia
    WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @weekendTestCouponIds);
    DELETE dbo.ma_giam_gia
    WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @weekendTestCouponIds);

    EXEC sys.sp_addextendedproperty
        @name=N'TheRoyal_RemoveWeekendTestCoupons_20261208',
        @value=N'Temporary WEEKEND13 and WEEKEND14 coupons removed once.';
END;

-- Clean their grant-history rows as a separate idempotent migration for databases
-- that already recorded the coupon-removal migration but still display old history.
IF NOT EXISTS (SELECT 1 FROM sys.extended_properties WHERE class=0 AND name=N'TheRoyal_RemoveWeekendTestGrantHistory_20261208')
BEGIN
    DECLARE @weekendHistoryIds TABLE (id_ma_giam_gia BIGINT PRIMARY KEY);
    INSERT INTO @weekendHistoryIds(id_ma_giam_gia)
    SELECT id_ma_giam_gia FROM dbo.ma_giam_gia WHERE ma_giam_gia IN ('WEEKEND13','WEEKEND14');

    UPDATE dbo.dat_phong SET id_ma_giam_gia=NULL
    WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @weekendHistoryIds);
    DELETE g FROM dbo.khach_hang_ma_giam_gia g
    JOIN @weekendHistoryIds ids ON ids.id_ma_giam_gia=g.id_ma_giam_gia;
    DELETE dbo.ma_giam_gia WHERE id_ma_giam_gia IN (SELECT id_ma_giam_gia FROM @weekendHistoryIds);

    EXEC sys.sp_addextendedproperty
        @name=N'TheRoyal_RemoveWeekendTestGrantHistory_20261208',
        @value=N'WEEKEND13 and WEEKEND14 grant history removed once.';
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
    EXEC sys.sp_executesql N'CREATE INDEX ix_su_dung_dich_vu_dat ON dbo.su_dung_dich_vu(id_dat_phong);';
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
                            so_dem_toi_thieu,
                            phan_tram_giam_gia_phong, phan_tram_giam_gia_dich_vu) VALUES
                                                                                      ('NULL',  N'NULL',    0,  0,  0),
                                                                                      ('HOI_VIEN',  N'Hội viên',    1,  0,  5),
                                                                                      ('BAC',       N'Bạc',        10,  5, 10),
                                                                                      ('VANG',      N'Vàng',       25, 20, 25),
                                                                                      ('KIM_CUONG', N'Kim Cương',  50, 45, 50);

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

INSERT INTO danh_muc_chi(ten_danh_muc, loai_chi_phi)
SELECT d.ten_danh_muc, d.loai_chi_phi
FROM (VALUES
    (N'Lương nhân viên',       N'Nhân sự'),
    (N'Tiền điện',             N'Vận hành'),
    (N'Tiền nước',             N'Vận hành'),
    (N'Bảo trì, sửa chữa',     N'Vận hành'),
    (N'Vật tư, đồ dùng phòng', N'Vật tư'),
    (N'Chi phí khác',          N'Khác')
) d(ten_danh_muc, loai_chi_phi)
WHERE NOT EXISTS (
    SELECT 1 FROM dbo.danh_muc_chi existing WHERE existing.ten_danh_muc = d.ten_danh_muc
);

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
          ('kmduc7700@gmail.com',   '123456', 'LE_TAN',N'Hoạt động'),
          ('ly2674574@gmail.com',       '123456', 'LE_TAN',N'Hoạt động'),
          ('rindou556@gmail.com',    '123456', 'BUONG_PHONG',N'Hoạt động'),
          ('phamhachi15209@gmail.com',      '123456', 'KE_TOAN',N'Hoạt động'),
         ('jewel08112009@gmail.com',       '123456', 'KHACH_HANG',  N'Hoạt động'),
          ('huyennk6@fpt.edu.vn',     '123456', 'KHACH_HANG',  N'Hoạt động')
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
          ('phamhachi15209@gmail.com',      'NV009', N'Hà Chi',      '0901111009', '2026-12-01', 15000000, 2000000, 000000)
     ) AS d(email, ma_nv, ho_ten, sdt, ngay_vl, luong_cb, phu_cap, khau_tru)
JOIN nguoi_dung nd ON nd.email = d.email;

-- ---------------------------------------------------------------------
-- khach_hang (9) — lien ket 1-1 voi nguoi_dung qua id_nguoi_dung
-- ---------------------------------------------------------------------
INSERT INTO khach_hang(id_nguoi_dung, ho_ten, so_dien_thoai, email, thoi_gian_tao)
SELECT nd.id_nguoi_dung, d.ho_ten, d.sdt, d.email, '2024-01-01'
FROM (VALUES
          (N'Bảo Ngọc',      '0912001001', 'jewel08112009@gmail.com'),
          (N'Nguyễn Khánh Huyền', '0912001002', 'huyennk6@fpt.edu.vn')
     ) AS d(ho_ten, sdt, email)
JOIN nguoi_dung nd ON nd.email = d.email;

-- ---------------------------------------------------------------------
-- LOP 2: the_thanh_vien (9), tien_nghi_phong (10)
-- id_hang_thanh_vien: 1=HOI_VIEN 2=BAC 3=VANG 4=KIM_CUONG
-- ---------------------------------------------------------------------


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

-- Dọn đúng bộ 9 dòng lương mẫu trong ảnh; không xóa lương được nhập sau này.
DECLARE @legacyPayrollSnapshot TABLE (
    id_bang_luong BIGINT PRIMARY KEY,
    id_nhan_vien BIGINT NOT NULL,
    luong_co_ban NUMERIC(14,0) NOT NULL,
    phu_cap NUMERIC(14,0) NOT NULL,
    khau_tru NUMERIC(14,0) NOT NULL,
    luong_tong NUMERIC(14,0) NOT NULL
);
INSERT INTO @legacyPayrollSnapshot VALUES
    (1, 1, 25000000, 3000000, 500000, 27500000),
    (2, 2, 20000000, 2500000, 400000, 22100000),
    (3, 3, 20000000, 2500000, 400000, 22100000),
    (4, 4, 12000000, 1500000, 200000, 13300000),
    (5, 5, 12000000, 1500000, 200000, 13300000),
    (6, 6, 12000000, 1500000, 200000, 13300000),
    (7, 7, 10000000, 1000000, 150000, 10850000),
    (8, 8, 10000000, 1000000, 150000, 10850000),
    (9, 9, 15000000, 2000000, 300000, 16700000);

IF (SELECT COUNT(*) FROM dbo.bang_luong) = 9
   AND (SELECT COUNT(*)
        FROM dbo.bang_luong bl
        JOIN @legacyPayrollSnapshot expected
          ON expected.id_bang_luong = bl.id_bang_luong
         AND expected.id_nhan_vien = bl.id_nhan_vien
         AND expected.luong_co_ban = bl.luong_co_ban
         AND expected.phu_cap = bl.phu_cap
         AND expected.khau_tru = bl.khau_tru
         AND expected.luong_tong = bl.luong_tong
        WHERE bl.thoi_gian_nhan = CAST('2026-10-25' AS DATE)
          AND bl.trang_thai = N'Đã xác nhận') = 9
BEGIN
    BEGIN TRANSACTION;
    DELETE tc
    FROM dbo.bang_thu_chi tc
    JOIN dbo.bang_luong bl ON bl.id_bang_luong = tc.id_bang_luong;
    DELETE FROM dbo.bang_luong;
    COMMIT TRANSACTION;
    PRINT N'Đã xóa bộ 9 dòng lương mẫu và các khoản thu chi lương liên kết.';
END
ELSE
    PRINT N'Giữ nguyên bảng lương: dữ liệu hiện tại không khớp chính xác bộ 9 dòng mẫu đã xác định.';

-- Bảng lương chỉ được tạo khi quản lý hoặc admin nhập theo tháng trong ứng dụng.

UPDATE dbo.bang_luong
SET luong_tong = ROUND(luong_co_ban * so_cong / 28.0, 0) + phu_cap - khau_tru
WHERE id_bang_luong IS NOT NULL;

-- =====================================================================
-- Dong bo tong tien, da thu (tien_coc) va con phai thu tu thanh_toan.
-- tong_tien = tien_coc + tien_thanh_toan; khong tinh VAT.
-- ---------------------------------------------------------------------
UPDATE dp
SET dp.tien_coc = COALESCE(pay.da_thu, 0),
    dp.tong_tien = CASE WHEN calc.tong_tien < COALESCE(pay.da_thu, 0)
                        THEN COALESCE(pay.da_thu, 0) ELSE calc.tong_tien END,
    dp.tien_thanh_toan = CASE WHEN calc.tong_tien - COALESCE(pay.da_thu, 0) < 0
                              THEN 0 ELSE calc.tong_tien - COALESCE(pay.da_thu, 0) END
FROM dbo.dat_phong dp
OUTER APPLY (
    SELECT SUM(tt.tien_thanh_toan) AS da_thu
    FROM dbo.thanh_toan tt
    WHERE tt.id_dat_phong = dp.id_dat_phong
      AND tt.trang_thai IN (N'Thành công', N'THANH_CONG')
) pay
OUTER APPLY (
    SELECT SUM(sd.thanh_tien - COALESCE(sd.tien_giam_gia, 0)) AS total_services
    FROM dbo.su_dung_dich_vu sd
    WHERE sd.id_dat_phong = dp.id_dat_phong
) used
CROSS APPLY (
    SELECT CASE WHEN dp.tien_phong - dp.giam_gia + COALESCE(dp.phi_dich_vu, 0)
                          + COALESCE(used.total_services, 0) < 0 THEN 0
                ELSE dp.tien_phong - dp.giam_gia + COALESCE(dp.phi_dich_vu, 0)
                          + COALESCE(used.total_services, 0) END AS tong_tien
) calc
WHERE dp.id_dat_phong IS NOT NULL;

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
-- Luôn đồng bộ quy tắc hạng (kể cả khi database đã có seed từ trước).
UPDATE dbo.hang_thanh_vien SET ten_hang_thanh_vien=N'Hội viên', so_dem_toi_thieu=1,
    phan_tram_giam_gia_phong=0, phan_tram_giam_gia_dich_vu=5
WHERE ma_hang_thanh_vien='HOI_VIEN';
UPDATE dbo.hang_thanh_vien SET ten_hang_thanh_vien=N'Bạc', so_dem_toi_thieu=10,
    phan_tram_giam_gia_phong=5, phan_tram_giam_gia_dich_vu=10
WHERE ma_hang_thanh_vien='BAC';
UPDATE dbo.hang_thanh_vien SET ten_hang_thanh_vien=N'Vàng', so_dem_toi_thieu=25,
    phan_tram_giam_gia_phong=20, phan_tram_giam_gia_dich_vu=25
WHERE ma_hang_thanh_vien='VANG';
UPDATE dbo.hang_thanh_vien SET ten_hang_thanh_vien=N'Kim Cương', so_dem_toi_thieu=50,
    phan_tram_giam_gia_phong=45, phan_tram_giam_gia_dich_vu=50
WHERE ma_hang_thanh_vien='KIM_CUONG';
COMMIT TRANSACTION;

-- Xóa giao dịch thử #13 trong ảnh nếu vẫn khớp đầy đủ đặc điểm đã xác định.
BEGIN TRANSACTION;
DECLARE @legacyTestExpenseCount INT;
SELECT @legacyTestExpenseCount = COUNT(*)
FROM dbo.bang_thu_chi tc
JOIN dbo.danh_muc_chi dm ON dm.id_danh_muc = tc.id_danh_muc
WHERE tc.id_thu_chi = 13
  AND dm.id_danh_muc = 8
  AND dm.ten_danh_muc = N'Nhập hàng'
  AND tc.so_tien = 100000
  AND tc.thoi_gian >= '2026-12-12T21:05:00'
  AND tc.thoi_gian <  '2026-12-12T21:06:00'
  AND tc.loai_giao_dich = 'CHI'
  AND tc.id_bang_luong IS NULL;

IF @legacyTestExpenseCount = 1
BEGIN
    DELETE tc
    FROM dbo.bang_thu_chi tc
    WHERE tc.id_thu_chi = 13
      AND tc.id_danh_muc = 8
      AND tc.so_tien = 100000
      AND tc.thoi_gian >= '2026-12-12T21:05:00'
      AND tc.thoi_gian <  '2026-12-12T21:06:00'
      AND tc.loai_giao_dich = 'CHI'
      AND tc.id_bang_luong IS NULL;
    PRINT N'Đã xóa giao dịch thử #13.';
END
ELSE
    PRINT N'Giữ nguyên giao dịch #13: dữ liệu không khớp đầy đủ giao dịch thử đã xác định.';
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

-- DỌN HAI GIAO DỊCH MẪU SAI NGÀY ĐÃ ĐƯỢC XÁC ĐỊNH TỪ SỔ THU CHI.
-- Chỉ xóa nếu đúng cả mã, danh mục, số tiền, ngày giờ và loại giao dịch.
-- Giao dịch khác không bị ảnh hưởng; an toàn khi chạy lại.
BEGIN TRANSACTION;
DECLARE @wrongFinanceRows INT;
SELECT @wrongFinanceRows = COUNT(*)
FROM dbo.bang_thu_chi tc
JOIN dbo.danh_muc_chi dm ON dm.id_danh_muc = tc.id_danh_muc
WHERE ((tc.id_thu_chi = 11 AND dm.ten_danh_muc = N'Tiền điện')
    OR (tc.id_thu_chi = 12 AND dm.ten_danh_muc = N'Chi phí khác'))
  AND tc.so_tien = 1000
  AND tc.thoi_gian >= '2026-12-31T23:59:00'
  AND tc.thoi_gian <  '2027-01-01T00:00:00'
  AND tc.loai_giao_dich = 'CHI'
  AND tc.id_bang_luong IS NULL;

IF @wrongFinanceRows = 2
BEGIN
    DELETE tc
    FROM dbo.bang_thu_chi tc
    JOIN dbo.danh_muc_chi dm ON dm.id_danh_muc = tc.id_danh_muc
    WHERE ((tc.id_thu_chi = 11 AND dm.ten_danh_muc = N'Tiền điện')
        OR (tc.id_thu_chi = 12 AND dm.ten_danh_muc = N'Chi phí khác'))
      AND tc.so_tien = 1000
      AND tc.thoi_gian >= '2026-12-31T23:59:00'
      AND tc.thoi_gian <  '2027-01-01T00:00:00'
      AND tc.loai_giao_dich = 'CHI'
      AND tc.id_bang_luong IS NULL;
END
ELSE
    PRINT N'Không xóa dữ liệu: không tìm thấy đủ đúng hai giao dịch mẫu cần dọn.';
COMMIT TRANSACTION;

USE THE_ROYAL;

SELECT id_danh_gia, id_khach_hang, thoi_gian_danh_gia,
       diem_danh_gia, id_dat_phong_chi_tiet
FROM dbo.danh_gia
WHERE id_danh_gia = 8;

SELECT dp.id_dat_phong, dp.thoi_gian_nhan_phong, dp.thoi_gian_tra_phong,
       ct.id_dat_phong_chi_tiet, ct.id_phong, p.ma_phong,
       ct.thoi_gian_check_in, ct.thoi_gian_check_out, ct.trang_thai
FROM dbo.dat_phong dp
         LEFT JOIN dbo.dat_phong_chi_tiet ct ON ct.id_dat_phong = dp.id_dat_phong
         LEFT JOIN dbo.phong p ON p.id_phong = ct.id_phong
WHERE dp.id_khach_hang = (
    SELECT id_khach_hang FROM dbo.danh_gia WHERE id_danh_gia = 8
)
ORDER BY dp.thoi_gian_nhan_phong DESC;
