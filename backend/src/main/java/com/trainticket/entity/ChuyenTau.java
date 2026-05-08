package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ChuyenTau")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChuyenTau {

    @Id
    @Column(name = "maChuyenTau", length = 15)
    private String maChuyenTau;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "gaDi", referencedColumnName = "maGa")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private GaTau gaDi;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "gaDen", referencedColumnName = "maGa")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private GaTau gaDen;

    @Column(name = "trangThai", nullable = false)
    private boolean trangThai;
}
