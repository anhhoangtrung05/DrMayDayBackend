package com.example.drmayday.repository;

import com.example.drmayday.entity.AnswerImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnswerImageRepository extends JpaRepository<AnswerImage, Long> {

    boolean existsByAnswerIdAndAttachmentId(Long answerId, Long attachmentId);

    boolean existsByAttachmentId(Long attachmentId);

    List<AnswerImage> findByAnswerIdOrderByCreatedAtAscAnswerImageIdAsc(Long answerId);
}
