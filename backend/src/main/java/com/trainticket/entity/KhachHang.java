package com.trainticket.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "KhachHang")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KhachHang {

    @Id
    @Column(name = "maKH", length = 10)
    private String maKH;

    @Column(name = "tenKH", nullable = false, length = 100)
    private String tenKH;

    @Column(name = "soCCCD", length = 12)
    private String soCCCD;

    @Column(name = "sdt", length = 15)
    private String sdt;

    @Column(name = "email", length = 100)
    private String email;
}
