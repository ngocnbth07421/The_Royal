package entity;

import java.util.List;

/** 1 phòng trong yêu cầu đặt + số người ở phòng đó. */
public record PhongYeuCau(Long idPhong, int soNguoiLon, int soTreEmDuoi6,
                          int soTreEmTu6Tuoi, List<KhachLuuTruYeuCau> khachLuuTru) {}
