package com.trainticket.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ChiTietTuyenDuong")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ChiTietTuyenDuong {

    @EmbeddedId
    private ChiTietTuyenDuongId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("maTuyen")
    @JoinColumn(name = "maTuyen")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ChuyenTau chuyenTau;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "maGa", referencedColumnName = "maGa")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private GaTau ga;
}
