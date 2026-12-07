USE THE_ROYAL;
GO

IF OBJECT_ID(N'dbo.thanh_toan', N'U') IS NULL
    THROW 51010, 'Khong tim thay bang dbo.thanh_toan.', 1;
GO

DECLARE @paymentMethodCheck20261207 sysname, @paymentMethodSql20261207 nvarchar(max);
WHILE 1 = 1
BEGIN
    SET @paymentMethodCheck20261207 = NULL;
    SELECT TOP (1) @paymentMethodCheck20261207 = cc.name
    FROM sys.check_constraints cc
    WHERE cc.parent_object_id = OBJECT_ID(N'dbo.thanh_toan')
      AND cc.definition LIKE '%phuong_thuc_thanh_toan%';

    IF @paymentMethodCheck20261207 IS NULL BREAK;

    SET @paymentMethodSql20261207 = N'ALTER TABLE dbo.thanh_toan DROP CONSTRAINT '
        + QUOTENAME(@paymentMethodCheck20261207) + N';';
    EXEC sys.sp_executesql @paymentMethodSql20261207;
END;

ALTER TABLE dbo.thanh_toan WITH CHECK ADD CONSTRAINT CK_thanh_toan_phuong_thuc CHECK
    (phuong_thuc_thanh_toan IN
        (N'Tiền mặt', N'Chuyển khoản', N'VNPay', N'Thẻ', 'TIEN_MAT', 'CHUYEN_KHOAN', 'VNPAY', 'THE')
     AND (phuong_thuc_thanh_toan NOT IN (N'Thẻ', 'THE') OR id_the_thanh_vien IS NOT NULL));
GO
