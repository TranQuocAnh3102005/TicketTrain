package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ChoNgoi")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChoNgoi {

    @Id
    @Column(name = "maChoNgoi", length = 30)
    private String maChoNgoi;

    @Column(name = "tang")
    private int tang;

    @Column(name = "khoang")
    private int khoang;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "toa", referencedColumnName = "maToa")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ToaTau toaTau;

    @Column(name = "soGhe")
    private int soGhe;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaLoaiToa", referencedColumnName = "maLoaiToa")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private LoaiToa loaiChoNgoi;

    @Column(name = "trangThaiCho", length = 30)
    private String trangThaiCho;

    @Column(name = "giaChoNgoi", nullable = false)
    private double giaChoNgoi;
}
