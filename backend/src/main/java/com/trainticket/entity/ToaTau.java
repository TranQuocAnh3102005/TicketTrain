package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Toa")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ToaTau {

    @Id
    @Column(name = "maToa", length = 20)
    private String maToa;

    @Column(name = "soToa", nullable = false)
    private int soToa;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "loaiToa", referencedColumnName = "maLoaiToa")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private LoaiToa loaiToa;

    @Column(name = "soLuongGhe", nullable = false)
    private int soLuongGhe;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maTau", referencedColumnName = "maTau")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Tau tau;
}
