package com.example.drmayday.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

@Entity
@Table(name = "cautraloi")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FormAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_cau_tra_loi", nullable = false)
    private Long answerId;

    @Column(name = "ma_ho_so", nullable = false)
    private Long medicalRecordId;

    @Column(name = "ma_cau_hoi", nullable = false, length = 50)
    private String questionId;

    @Column(name = "ma_lua_chon")
    private Long questionOptionId;

    @Column(name = "noi_dung_tra_loi")
    private String answerText;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "gia_tri_tra_loi", columnDefinition = "jsonb")
    private Object answerValue;

    @Column(name = "ma_nguoi_tra_loi")
    private Long answeredBy;

    @Column(name = "thoi_diem_tao", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "thoi_diem_cap_nhat", nullable = false)
    private OffsetDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_ho_so", referencedColumnName = "ma_ho_so", insertable = false, updatable = false)
    private MedicalRecord medicalRecord;
}
