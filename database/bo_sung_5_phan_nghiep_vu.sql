/*
 * MIGRATION BO SUNG 5 PHAN NGHIEP VU: hoa don, thanh toan/hoan tien, ma giam gia,
 * hang thanh vien va loai phong. Chay tren SQL Server sau schema goc. Co the chay lai.
 * Khong tao/sua tai khoan, mat khau, login hay phan quyen.
 */
USE THE_ROYAL;
GO

-- Hoa don va hoa don chi tiet
IF OBJECT_ID('dbo.hoa_don','U') IS NULL
BEGIN
  CREATE TABLE dbo.hoa_don (
    id_hoa_don BIGINT IDENTITY(1,1) PRIMARY KEY,
    id_dat_phong BIGINT NOT NULL UNIQUE REFERENCES dbo.dat_phong(id_dat_phong),
    ma_hoa_don VARCHAR(30) NOT NULL UNIQUE,
    tong_tien NUMERIC(14,0) NOT NULL CHECK(tong_tien>=0),
    da_thanh_toan NUMERIC(14,0) NOT NULL CONSTRAINT DF_hoa_don_da_thanh_toan DEFAULT 0 CHECK(da_thanh_toan>=0 AND da_thanh_toan<=tong_tien),
    trang_thai VARCHAR(24) NOT NULL CHECK(trang_thai IN ('CHUA_THANH_TOAN','THANH_TOAN_MOT_PHAN','DA_THANH_TOAN')),
    id_nhan_vien_phat_hanh BIGINT NOT NULL REFERENCES dbo.nhan_vien(id_nhan_vien),
    phat_hanh_luc DATETIME2 NOT NULL DEFAULT SYSDATETIME()
  );
END;
GO
IF OBJECT_ID('dbo.hoa_don_chi_tiet','U') IS NULL
BEGIN
  CREATE TABLE dbo.hoa_don_chi_tiet (
    id_hoa_don_chi_tiet BIGINT IDENTITY(1,1) PRIMARY KEY,
    id_hoa_don BIGINT NOT NULL REFERENCES dbo.hoa_don(id_hoa_don),
    ten_hang_muc NVARCHAR(150) NOT NULL,
    so_luong NUMERIC(12,2) NOT NULL CHECK(so_luong>0),
    don_gia NUMERIC(14,0) NOT NULL,
    thanh_tien NUMERIC(14,0) NOT NULL
  );
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name='IX_hoa_don_chi_tiet_hoa_don' AND object_id=OBJECT_ID('dbo.hoa_don_chi_tiet'))
  CREATE INDEX IX_hoa_don_chi_tiet_hoa_don ON dbo.hoa_don_chi_tiet(id_hoa_don);
GO

-- Hoan tien: cho phep nhieu lan hoan mot phan tren mot giao dich; service cong don va khoa dong.
IF OBJECT_ID('dbo.hoan_tien','U') IS NULL
BEGIN
  CREATE TABLE dbo.hoan_tien (
    id_hoan_tien BIGINT IDENTITY(1,1) PRIMARY KEY,
    id_thanh_toan BIGINT NOT NULL REFERENCES dbo.thanh_toan(id_thanh_toan),
    so_tien_hoan NUMERIC(14,0) NOT NULL CHECK(so_tien_hoan>0),
    trang_thai VARCHAR(12) NOT NULL DEFAULT 'CHO_HOAN' CHECK(trang_thai IN ('CHO_HOAN','DA_HOAN','THAT_BAI')),
    tao_luc DATETIME2 NOT NULL DEFAULT SYSDATETIME(), xu_ly_luc DATETIME2 NULL, ghi_chu NVARCHAR(255) NULL
  );
END;
GO
IF EXISTS (SELECT 1 FROM sys.indexes WHERE name='UX_HOAN_TIEN_THANH_TOAN' AND object_id=OBJECT_ID('dbo.hoan_tien'))
  DROP INDEX UX_HOAN_TIEN_THANH_TOAN ON dbo.hoan_tien;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name='IX_HOAN_TIEN_THANH_TOAN' AND object_id=OBJECT_ID('dbo.hoan_tien'))
  CREATE INDEX IX_HOAN_TIEN_THANH_TOAN ON dbo.hoan_tien(id_thanh_toan,trang_thai);
GO

-- Dieu kien ma giam gia
IF COL_LENGTH('dbo.ma_giam_gia','so_luot_su_dung_toi_da') IS NULL
  ALTER TABLE dbo.ma_giam_gia ADD so_luot_su_dung_toi_da INT NOT NULL CONSTRAINT DF_MGG_HAN_MUC_5 DEFAULT 100;
GO
IF COL_LENGTH('dbo.ma_giam_gia','so_luot_moi_khach') IS NULL
  ALTER TABLE dbo.ma_giam_gia ADD so_luot_moi_khach INT NOT NULL CONSTRAINT DF_MGG_MOI_KHACH_5 DEFAULT 1;
GO
IF COL_LENGTH('dbo.ma_giam_gia','gia_tri_don_toi_thieu') IS NULL
  ALTER TABLE dbo.ma_giam_gia ADD gia_tri_don_toi_thieu NUMERIC(14,0) NOT NULL CONSTRAINT DF_MGG_DON_MIN_5 DEFAULT 0;
GO
IF COL_LENGTH('dbo.ma_giam_gia','giam_toi_da') IS NULL
  ALTER TABLE dbo.ma_giam_gia ADD giam_toi_da NUMERIC(14,0) NULL;
GO
UPDATE dbo.ma_giam_gia SET so_luot_su_dung_toi_da=so_luot_da_dung WHERE so_luot_su_dung_toi_da<so_luot_da_dung;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_MGG_HAN_MUC')
  ALTER TABLE dbo.ma_giam_gia ADD CONSTRAINT CK_MGG_HAN_MUC CHECK(so_luot_su_dung_toi_da>0 AND so_luot_moi_khach>0 AND so_luot_moi_khach<=so_luot_su_dung_toi_da AND so_luot_da_dung>=0 AND so_luot_da_dung<=so_luot_su_dung_toi_da);
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_MGG_DIEU_KIEN')
  ALTER TABLE dbo.ma_giam_gia ADD CONSTRAINT CK_MGG_DIEU_KIEN CHECK(gia_tri_don_toi_thieu>=0 AND (giam_toi_da IS NULL OR giam_toi_da>0));
GO

-- Dieu kien xet hang: ca so dem va tong chi tieu deu phai dat.
IF COL_LENGTH('dbo.hang_thanh_vien','tong_chi_tieu_toi_thieu') IS NULL
  ALTER TABLE dbo.hang_thanh_vien ADD tong_chi_tieu_toi_thieu NUMERIC(14,0) NULL;
GO
IF COL_LENGTH('dbo.hang_thanh_vien','muc_nap_toi_thieu') IS NOT NULL
  UPDATE dbo.hang_thanh_vien SET tong_chi_tieu_toi_thieu=COALESCE(muc_nap_toi_thieu,0) WHERE tong_chi_tieu_toi_thieu IS NULL;
ELSE
  UPDATE dbo.hang_thanh_vien SET tong_chi_tieu_toi_thieu=0 WHERE tong_chi_tieu_toi_thieu IS NULL;
GO
IF COLUMNPROPERTY(OBJECT_ID('dbo.hang_thanh_vien'),'tong_chi_tieu_toi_thieu','AllowsNull')=1
  ALTER TABLE dbo.hang_thanh_vien ALTER COLUMN tong_chi_tieu_toi_thieu NUMERIC(14,0) NOT NULL;
GO
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_hang_tong_chi_tieu')
  ALTER TABLE dbo.hang_thanh_vien ADD CONSTRAINT CK_hang_tong_chi_tieu CHECK(tong_chi_tieu_toi_thieu>=0);
GO

-- Loai phong: gia moi dem phai duong; cap hang+giuong va ten duoc duy tri unique trong service.
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_loai_phong_gia_duong')
  ALTER TABLE dbo.loai_phong ADD CONSTRAINT CK_loai_phong_gia_duong CHECK(gia_moi_dem>0);
GO

-- Quy trinh nhan vien xac nhan cap/nang hang (khong tao tai khoan/login).
IF OBJECT_ID('dbo.yeu_cau_hang_thanh_vien','U') IS NULL
BEGIN
  CREATE TABLE dbo.yeu_cau_hang_thanh_vien (
    id_yeu_cau BIGINT IDENTITY(1,1) PRIMARY KEY,
    id_khach_hang BIGINT NOT NULL REFERENCES dbo.khach_hang(id_khach_hang),
    id_nhan_vien_gui BIGINT NOT NULL REFERENCES dbo.nhan_vien(id_nhan_vien),
    id_nhan_vien_xac_nhan BIGINT NULL REFERENCES dbo.nhan_vien(id_nhan_vien),
    trang_thai VARCHAR(20) NOT NULL CHECK(trang_thai IN ('CHO_XAC_NHAN','DA_XAC_NHAN','TU_CHOI')),
    tao_luc DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    xac_nhan_luc DATETIME2 NULL,
    ghi_chu NVARCHAR(500) NULL
  );
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name='UX_yeu_cau_hang_cho' AND object_id=OBJECT_ID('dbo.yeu_cau_hang_thanh_vien'))
  CREATE UNIQUE INDEX UX_yeu_cau_hang_cho ON dbo.yeu_cau_hang_thanh_vien(id_khach_hang) WHERE trang_thai='CHO_XAC_NHAN';
GO

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_MGG_GIA_TRI')
  ALTER TABLE dbo.ma_giam_gia ADD CONSTRAINT CK_MGG_GIA_TRI CHECK(gia_tri>0 AND (loai_giam_gia<>'PHAN_TRAM' OR gia_tri<=100));
GO
