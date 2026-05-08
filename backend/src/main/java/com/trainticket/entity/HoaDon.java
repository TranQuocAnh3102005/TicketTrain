package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "HoaDon")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HoaDon {

    @Id
    @Column(name = "maHD", length = 15)
    private String maHD;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maNV", referencedColumnName = "maNhanVien")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private NhanVien nhanVien;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maKH", referencedColumnName = "maKH")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private KhachHang khachHang;

    @Column(name = "NgayLapHoaDon", nullable = false)
    private LocalDate ngayLapHoaDon;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maKM", referencedColumnName = "maKM")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private KhuyenMai khuyenMai;

    @Column(name = "TongTien", nullable = false, precision = 15, scale = 2)
    private BigDecimal tongTien;

    @Column(name = "TongGiamGia", nullable = false, precision = 15, scale = 2)
    private BigDecimal tongGiamGia;
}
