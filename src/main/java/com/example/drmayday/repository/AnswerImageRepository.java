package com.example.drmayday.repository;

import com.example.drmayday.entity.AnswerImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnswerImageRepository extends JpaRepository<AnswerImage, Long> {

    boolean existsByAnswerIdAndAttachmentId(Long answerId, Long attachmentId);

    boolean existsByAttachmentId(Long attachmentId);

    List<AnswerImage> findByAnswerIdOrderByCreatedAtAscAnswerImageIdAsc(Long answerId);

    @Query("""
            SELECT ai FROM AnswerImage ai
            JOIN FETCH ai.attachment
            WHERE ai.answerId = :answerId
            ORDER BY ai.createdAt ASC, ai.answerImageId ASC
            """)
    List<AnswerImage> findByAnswerIdWithAttachmentOrderByCreatedAtAsc(@Param("answerId") Long answerId);
}
