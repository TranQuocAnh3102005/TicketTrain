package com.trainticket.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;
import java.io.Serializable;

@Embeddable
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @EqualsAndHashCode
public class KhoangCachGaId implements Serializable {

    @Column(name = "maGaDi", length = 10)
    private String maGaDi;

    @Column(name = "maGaDen", length = 10)
    private String maGaDen;
}
