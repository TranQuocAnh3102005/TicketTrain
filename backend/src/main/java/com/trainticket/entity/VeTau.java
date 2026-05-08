package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "Ve")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VeTau {

    @Id
    @Column(name = "maVe", length = 20)
    private String maVe;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maKH", referencedColumnName = "maKH")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maLichTrinh", referencedColumnName = "maLichTrinh")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private LichTrinh lichTrinh;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maLoaiVe", referencedColumnName = "maLoaiVe")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private LoaiVe loaiVe;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maSoCho", referencedColumnName = "maChoNgoi")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ChoNgoi choNgoi;

    @Column(name = "tenHanhKhach", nullable = false, length = 100)
    private String tenHanhKhach;

    @Column(name = "soCCCD", nullable = false, length = 12)
    private String soCCCD;

    @Column(name = "tinhTrangVe", nullable = false, length = 20)
    private String tinhTrangVe;

    @Column(name = "khuHoi", nullable = false)
    private boolean khuHoi;

    @Column(name = "giaVe", nullable = false, precision = 12, scale = 2)
    private BigDecimal giaVe;

    @Column(name = "giaGiam", nullable = false, precision = 12, scale = 2)
    private BigDecimal giaGiam;

    @ManyToOne(fetch = FetchType.EAGER, optional = true)
    @JoinColumn(name = "maHD", referencedColumnName = "maHD")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private HoaDon hoaDon;
}
