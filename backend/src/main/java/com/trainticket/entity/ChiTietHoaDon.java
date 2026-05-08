package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ChiTietHoaDon")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChiTietHoaDon {

    @EmbeddedId
    private ChiTietHoaDonId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("maHD")
    @JoinColumn(name = "maHD")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private HoaDon hoaDon;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("maVe")
    @JoinColumn(name = "maVe")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private VeTau veTau;

    @Column(name = "giaVeSauGiam", nullable = false, precision = 15, scale = 2)
    private BigDecimal giaVeSauGiam;

    @Column(name = "soluong", nullable = false)
    private int soluong;
}
