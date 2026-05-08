package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "LichTrinh")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LichTrinh {

    @Id
    @Column(name = "maLichTrinh", length = 15)
    private String maLichTrinh;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maChuyenTau", referencedColumnName = "maChuyenTau")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ChuyenTau chuyenTau;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maTau", referencedColumnName = "maTau")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Tau tau;

    @Column(name = "ThoiGianKhoiHanh")
    private LocalDateTime thoiGianKhoiHanh;

    @Column(name = "ThoiGianDuKienDen")
    private LocalDateTime thoiGianDuKienDen;

    @Column(name = "trangThai", nullable = false)
    private boolean trangThai;
}
