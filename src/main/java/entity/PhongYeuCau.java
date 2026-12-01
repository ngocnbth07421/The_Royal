package entity;

/** 1 phòng trong yêu cầu đặt + số người ở phòng đó. */
public class PhongYeuCau {
    private final Long idPhong;
    private final int soNguoiLon;
    private final int soTreEmDuoi6;
    private final int soTreEmTu6Tuoi;

    public PhongYeuCau(Long idPhong, int soNguoiLon,
                       int soTreEmDuoi6, int soTreEmTu6Tuoi) {
        this.idPhong = idPhong;
        this.soNguoiLon = soNguoiLon;
        this.soTreEmDuoi6 = soTreEmDuoi6;
        this.soTreEmTu6Tuoi = soTreEmTu6Tuoi;
    }

    public Long idPhong() { return idPhong; }
    public int soNguoiLon() { return soNguoiLon; }
    public int soTreEmDuoi6() { return soTreEmDuoi6; }
    public int soTreEmTu6Tuoi() { return soTreEmTu6Tuoi; }
}
