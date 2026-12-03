/*
  MIGRATION cho database THE_ROYAL da ton tai.
  Chay sau khi da co bang thanh_toan. Khong chay neu bang hoan_tien da ton tai.
*/
IF OBJECT_ID('dbo.hoan_tien', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.hoan_tien (
        id_hoan_tien BIGINT IDENTITY(1,1) PRIMARY KEY,
        id_thanh_toan BIGINT NOT NULL
            REFERENCES dbo.thanh_toan(id_thanh_toan),
        so_tien_hoan NUMERIC(14,0) NOT NULL CHECK (so_tien_hoan > 0),
        trang_thai VARCHAR(12) NOT NULL DEFAULT 'CHO_HOAN'
            CHECK (trang_thai IN ('CHO_HOAN','DA_HOAN','THAT_BAI')),
        tao_luc DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
        xu_ly_luc DATETIME2 NULL,
        ghi_chu NVARCHAR(255) NULL
    );
    CREATE UNIQUE INDEX UX_HOAN_TIEN_THANH_TOAN
        ON dbo.hoan_tien(id_thanh_toan);
END;
GO

/* Dong bo bo dem luot dang giu voi cac don chua bi huy. */
UPDATE m
SET so_luot_da_dung = x.so_luot
FROM dbo.ma_giam_gia m
CROSS APPLY (
    SELECT COUNT(*) AS so_luot
    FROM dbo.dat_phong d
    WHERE d.id_ma_giam_gia = m.id_ma_giam_gia
      AND d.trang_thai NOT IN ('KHACH_HUY','KHACH_SAN_HUY','TU_HUY')
) x;
GO

/* Cho phep nhieu lan hoan mot phan tren cung giao dich; Service kiem tra tong tien hoan. */
IF EXISTS (SELECT 1 FROM sys.indexes WHERE name='UX_HOAN_TIEN_THANH_TOAN' AND object_id=OBJECT_ID('dbo.hoan_tien'))
    DROP INDEX UX_HOAN_TIEN_THANH_TOAN ON dbo.hoan_tien;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name='IX_HOAN_TIEN_THANH_TOAN' AND object_id=OBJECT_ID('dbo.hoan_tien'))
    CREATE INDEX IX_HOAN_TIEN_THANH_TOAN ON dbo.hoan_tien(id_thanh_toan, trang_thai);
GO
