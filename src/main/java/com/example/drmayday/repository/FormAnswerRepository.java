package com.example.drmayday.repository;

import com.example.drmayday.entity.FormAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FormAnswerRepository extends JpaRepository<FormAnswer, Long> {

    void deleteByMedicalRecordId(Long medicalRecordId);

    List<FormAnswer> findByMedicalRecordId(Long medicalRecordId);
}
