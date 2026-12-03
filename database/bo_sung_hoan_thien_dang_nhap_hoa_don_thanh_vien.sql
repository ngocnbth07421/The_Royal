USE THE_ROYAL;
GO
/* Đổi ý nghĩa điều kiện hạng từ ngưỡng nạp ví sang tổng chi tiêu thực tế. */
IF COL_LENGTH('dbo.hang_thanh_vien','tong_chi_tieu_toi_thieu') IS NULL
  ALTER TABLE dbo.hang_thanh_vien ADD tong_chi_tieu_toi_thieu NUMERIC(14,0) NULL;
GO
IF COL_LENGTH('dbo.hang_thanh_vien','muc_nap_toi_thieu') IS NOT NULL
  UPDATE dbo.hang_thanh_vien SET tong_chi_tieu_toi_thieu=COALESCE(muc_nap_toi_thieu,0)
  WHERE tong_chi_tieu_toi_thieu IS NULL;
ELSE
  UPDATE dbo.hang_thanh_vien SET tong_chi_tieu_toi_thieu=0
  WHERE tong_chi_tieu_toi_thieu IS NULL;
GO
IF COLUMNPROPERTY(OBJECT_ID('dbo.hang_thanh_vien'),'tong_chi_tieu_toi_thieu','AllowsNull')=1
  ALTER TABLE dbo.hang_thanh_vien ALTER COLUMN tong_chi_tieu_toi_thieu NUMERIC(14,0) NOT NULL;
IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name='CK_hang_tong_chi_tieu')
  ALTER TABLE dbo.hang_thanh_vien ADD CONSTRAINT CK_hang_tong_chi_tieu CHECK(tong_chi_tieu_toi_thieu>=0);
GO

/* Migration bổ sung đăng nhập nhân viên, hóa đơn và quy trình duyệt hạng thành viên.
   Chạy trên database THE_ROYAL hiện có; script có thể chạy lại an toàn. */
IF OBJECT_ID('dbo.tai_khoan_nhan_vien','U') IS NULL
BEGIN
  CREATE TABLE dbo.tai_khoan_nhan_vien (
    id_tai_khoan BIGINT IDENTITY(1,1) PRIMARY KEY,
    id_nhan_vien BIGINT NOT NULL UNIQUE REFERENCES dbo.nhan_vien(id_nhan_vien),
    ten_dang_nhap VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(300) NOT NULL,
    trang_thai VARCHAR(12) NOT NULL CONSTRAINT DF_tknv_trangthai DEFAULT 'HOAT_DONG' CHECK (trang_thai IN ('HOAT_DONG','BI_KHOA')),
    so_lan_sai INT NOT NULL CONSTRAINT DF_tknv_sailan DEFAULT 0 CHECK (so_lan_sai>=0),
    khoa_den DATETIME2 NULL,
    dang_nhap_cuoi DATETIME2 NULL,
    tao_luc DATETIME2 NOT NULL CONSTRAINT DF_tknv_taoluc DEFAULT SYSDATETIME()
  );
END;
GO
IF OBJECT_ID('dbo.hoa_don','U') IS NULL
BEGIN
  CREATE TABLE dbo.hoa_don (
    id_hoa_don BIGINT IDENTITY(1,1) PRIMARY KEY,
    id_dat_phong BIGINT NOT NULL UNIQUE REFERENCES dbo.dat_phong(id_dat_phong),
    ma_hoa_don VARCHAR(30) NOT NULL UNIQUE,
    tong_tien NUMERIC(14,0) NOT NULL CHECK(tong_tien>=0),
    da_thanh_toan NUMERIC(14,0) NOT NULL DEFAULT 0 CHECK(da_thanh_toan>=0 AND da_thanh_toan<=tong_tien),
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
  CREATE INDEX IX_yeu_cau_hang_khach ON dbo.yeu_cau_hang_thanh_vien(id_khach_hang, id_yeu_cau DESC);
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name='UX_yeu_cau_hang_cho' AND object_id=OBJECT_ID('dbo.yeu_cau_hang_thanh_vien'))
  CREATE UNIQUE INDEX UX_yeu_cau_hang_cho ON dbo.yeu_cau_hang_thanh_vien(id_khach_hang) WHERE trang_thai='CHO_XAC_NHAN';
GO
