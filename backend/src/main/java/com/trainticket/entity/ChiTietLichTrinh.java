package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;

@Entity
@Table(name = "ChiTietLichTrinh")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChiTietLichTrinh {

    @Id
    @Column(name = "maChiTietLichTrinh", length = 20)
    private String maChiTietLichTrinh;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maLichTrinh", referencedColumnName = "maLichTrinh")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private LichTrinh lichTrinh;

    @Column(name = "thuTuGa", nullable = false)
    private int thuTuGa;

    @Column(name = "gioDi")
    private LocalTime gioDi;

    @Column(name = "gioDen")
    private LocalTime gioDen;
}
