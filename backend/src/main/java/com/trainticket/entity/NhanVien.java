package com.trainticket.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "NhanVien")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NhanVien {

    @Id
    @Column(name = "maNhanVien", length = 11)
    private String maNhanVien;

    @Column(name = "hoTen", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "NgaySinh")
    private LocalDate ngaySinh;

    @Column(name = "NgayVaoLam")
    private LocalDate ngayVaoLam;

    @Column(name = "SoCCCD", length = 12)
    private String soCCCD;

    @Column(name = "GioiTinh")
    private boolean gioiTinh;

    @Column(name = "SoDienThoai", length = 15)
    private String soDienThoai;

    @Column(name = "Email", length = 100)
    private String email;

    @Column(name = "ChucVu", length = 50)
    private String chucVu;

    @Column(name = "TrangThai", length = 30)
    private String trangThai;
}
