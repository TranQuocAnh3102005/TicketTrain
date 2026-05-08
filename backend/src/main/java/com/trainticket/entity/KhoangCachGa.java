package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "KhoangCachGa")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class KhoangCachGa {

    @EmbeddedId
    private KhoangCachGaId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("maGaDi")
    @JoinColumn(name = "maGaDi")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private GaTau gaDi;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("maGaDen")
    @JoinColumn(name = "maGaDen")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private GaTau gaDen;

    @Column(name = "khoangCach", nullable = false, precision = 10, scale = 2)
    private BigDecimal khoangCach;
}
