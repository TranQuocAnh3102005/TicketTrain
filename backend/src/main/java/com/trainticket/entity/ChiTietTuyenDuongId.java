package com.trainticket.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class ChiTietTuyenDuongId implements Serializable {

    @Column(name = "maTuyen", length = 15)
    private String maTuyen;

    @Column(name = "thuTu")
    private int thuTu;
}
