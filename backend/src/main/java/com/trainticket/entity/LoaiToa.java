package com.trainticket.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "LoaiToa")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoaiToa {

    @Id
    @Column(name = "maLoaiToa", length = 5)
    private String maLoaiToa;

    @Column(name = "tenLoaiToa", nullable = false, length = 50)
    private String tenLoaiToa;
}
