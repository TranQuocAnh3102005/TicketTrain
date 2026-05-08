package com.trainticket.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Ga")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GaTau {

    @Id
    @Column(name = "maGa", length = 10)
    private String maGa;

    @Column(name = "tenGa", nullable = false, length = 100)
    private String tenGa;

    @Column(name = "diaChi", length = 200)
    private String diaChi;

    @Column(name = "trangThaiGa", nullable = false)
    private boolean trangThaiGa;
}
