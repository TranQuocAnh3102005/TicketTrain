package com.trainticket.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class ChiTietHoaDonId implements Serializable {

    @Column(name = "maHD", length = 15)
    private String maHD;

    @Column(name = "maVe", length = 20)
    private String maVe;
}
