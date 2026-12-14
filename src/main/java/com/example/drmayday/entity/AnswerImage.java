package com.example.drmayday.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "anhcautraloi")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnswerImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_anh_cau_tra_loi", nullable = false)
    private Long answerImageId;

    @Column(name = "ma_cau_tra_loi", nullable = false)
    private Long answerId;

    @Column(name = "ma_tep_dinh_kem", nullable = false)
    private Long attachmentId;

    @Column(name = "gia_tri_lua_chon", length = 255)
    private String optionValue;

    @Column(name = "thoi_diem_tao", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "thoi_diem_cap_nhat", nullable = false)
    private OffsetDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_cau_tra_loi", referencedColumnName = "ma_cau_tra_loi", insertable = false, updatable = false)
    private FormAnswer answer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ma_tep_dinh_kem", referencedColumnName = "ma_tep_dinh_kem", insertable = false, updatable = false)
    private Attachment attachment;
}
