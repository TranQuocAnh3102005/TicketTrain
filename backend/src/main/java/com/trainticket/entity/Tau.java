package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Tau")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Tau {

    @Id
    @Column(name = "maTau", length = 10)
    private String maTau;

    @Column(name = "tenTau", nullable = false, length = 100)
    private String tenTau;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maLoaiTau", referencedColumnName = "maLoaiTau")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private LoaiTau loaiTau;

    @Column(name = "trangThai", nullable = false)
    private boolean trangThai;
}
