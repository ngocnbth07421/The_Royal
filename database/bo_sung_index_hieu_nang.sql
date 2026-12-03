/* Chay mot lan tren database THE_ROYAL da ton tai. Cac index nay ho tro truy van phong trung lich va tong tien giao dich. */
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ix_thanh_toan_dat_phong_trang_thai' AND object_id = OBJECT_ID('dbo.thanh_toan'))
BEGIN
    CREATE INDEX ix_thanh_toan_dat_phong_trang_thai
        ON dbo.thanh_toan(id_dat_phong, trang_thai)
        INCLUDE (tien_thanh_toan, id_the_thanh_vien, phuong_thuc_thanh_toan);
END;
GO
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = 'ix_dat_phong_chi_tiet_phong_ngay' AND object_id = OBJECT_ID('dbo.dat_phong_chi_tiet'))
BEGIN
    CREATE INDEX ix_dat_phong_chi_tiet_phong_ngay
        ON dbo.dat_phong_chi_tiet(id_phong, trang_thai, ngay_nhan, ngay_tra);
END;
GO
