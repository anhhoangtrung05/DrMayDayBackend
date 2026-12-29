package com.example.drmayday.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.domain.Persistable;
import java.time.*;

/** Catalog medicine (thuoc). The string id is chosen by the admin, so it implements Persistable. */
@Entity
@Table(name = "thuoc")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Medication implements Persistable<String> {
    @Id
    @Column(name = "ma_thuoc", nullable = false, length = 50) private String medicationId;
    @Column(name = "ten_thuoc", nullable = false, length = 255) private String medicationName;
    @Column(name = "hoat_chat", length = 255) private String activeIngredient;
    @Column(name = "nhom_dieu_tri", length = 100) private String treatmentGroup;
    @Column(name = "thoi_diem_tao", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "thoi_diem_cap_nhat", nullable = false) private OffsetDateTime updatedAt;

    /** Makes save() insert a new medicine; without it, a concurrent create would overwrite the existing row. */
    @Transient
    @Builder.Default
    private boolean newEntity = true;

    @Override
    public boolean isNew() {
        return newEntity;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        this.newEntity = false;
    }

    @Override
    public String getId() {
        return medicationId;
    }
}
