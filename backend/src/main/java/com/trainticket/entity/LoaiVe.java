package com.trainticket.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "LoaiVe")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoaiVe {

    @Id
    @Column(name = "maLoaiVe", length = 10)
    private String maLoaiVe;

    @Column(name = "tenLoaiVe", nullable = false, length = 50)
    private String tenLoaiVe;

    @Column(name = "mucGiamGia", nullable = false, precision = 3, scale = 2)
    private BigDecimal mucGiamGia;
}
