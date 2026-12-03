/*
    MIGRATION: Bo sung dieu kien su dung ma giam gia cho database THE_ROYAL da ton tai.
    Chay mot lan tren SQL Server. Neu tao database moi tu the_royal_sqlserver.sql
    thi cac cot nay da co san, khong can chay file nay.
*/
IF COL_LENGTH('dbo.ma_giam_gia', 'so_luot_su_dung_toi_da') IS NULL
    ALTER TABLE dbo.ma_giam_gia ADD so_luot_su_dung_toi_da INT NOT NULL
        CONSTRAINT DF_MGG_HAN_MUC DEFAULT 100;
GO

IF COL_LENGTH('dbo.ma_giam_gia', 'so_luot_moi_khach') IS NULL
    ALTER TABLE dbo.ma_giam_gia ADD so_luot_moi_khach INT NOT NULL
        CONSTRAINT DF_MGG_MOI_KHACH DEFAULT 1;
GO

IF COL_LENGTH('dbo.ma_giam_gia', 'gia_tri_don_toi_thieu') IS NULL
    ALTER TABLE dbo.ma_giam_gia ADD gia_tri_don_toi_thieu NUMERIC(14,0) NOT NULL
        CONSTRAINT DF_MGG_DON_MIN DEFAULT 0;
GO

IF COL_LENGTH('dbo.ma_giam_gia', 'giam_toi_da') IS NULL
    ALTER TABLE dbo.ma_giam_gia ADD giam_toi_da NUMERIC(14,0) NULL;
GO

-- Neu du lieu cu da co hon 100 luot, nang han muc mac dinh de khong lam hong migration.
UPDATE dbo.ma_giam_gia
SET so_luot_su_dung_toi_da = so_luot_da_dung
WHERE so_luot_su_dung_toi_da < so_luot_da_dung;
GO

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_MGG_HAN_MUC')
    ALTER TABLE dbo.ma_giam_gia ADD CONSTRAINT CK_MGG_HAN_MUC CHECK (
        so_luot_su_dung_toi_da > 0
        AND so_luot_moi_khach > 0
        AND so_luot_moi_khach <= so_luot_su_dung_toi_da
        AND so_luot_da_dung >= 0
        AND so_luot_da_dung <= so_luot_su_dung_toi_da
    );
GO

IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_MGG_DIEU_KIEN')
    ALTER TABLE dbo.ma_giam_gia ADD CONSTRAINT CK_MGG_DIEU_KIEN CHECK (
        gia_tri_don_toi_thieu >= 0
        AND (giam_toi_da IS NULL OR giam_toi_da > 0)
    );
GO
