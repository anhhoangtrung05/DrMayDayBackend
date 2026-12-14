package com.example.drmayday.features.media.service;

import com.example.drmayday.features.media.dto.AnswerImageResponse;
import com.example.drmayday.features.media.dto.CreateAnswerImageRequest;

public interface AnswerImageService {

    /**
     * MEDIA_CREATE_ANSWER_IMAGE - Links an uploaded answer image attachment to an accessible form answer.
     */
    AnswerImageResponse createAnswerImage(CreateAnswerImageRequest request);

    /**
     * MEDIA_DELETE_ANSWER_IMAGE - Unlinks an answer image without deleting the shared attachment or stored file.
     */
    void deleteAnswerImage(Long answerImageId);
}
