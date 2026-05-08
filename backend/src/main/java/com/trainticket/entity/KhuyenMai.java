package com.trainticket.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "KhuyenMai")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KhuyenMai {

    @Id
    @Column(name = "maKM", length = 15)
    private String maKM;

    @Column(name = "moTa", length = 255)
    private String moTa;

    @Column(name = "loaiKM", length = 50)
    private String loaiKM;

    @Column(name = "ngayApDung")
    private LocalDate ngayApDung;

    @Column(name = "NgayHetHan")
    private LocalDate ngayKetThuc;

    @Column(name = "mucKM")
    private float mucKM;

    @Column(name = "trangThaiKM")
    private boolean trangThai;
}
