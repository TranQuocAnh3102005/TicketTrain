package com.trainticket.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "LoaiTau")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoaiTau {

    @Id
    @Column(name = "maLoaiTau", length = 10)
    private String maLoaiTau;

    @Column(name = "tenLoaiTau", nullable = false, length = 50)
    private String tenLoaiTau;
}
