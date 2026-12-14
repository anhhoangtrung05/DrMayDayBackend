package com.example.drmayday.features.doctorpatient.service.impl;

import com.example.drmayday.common.exception.AppException;
import com.example.drmayday.common.exception.ErrorCode;
import com.example.drmayday.entity.MedicalRecord;
import com.example.drmayday.entity.Patient;
import com.example.drmayday.features.doctorpatient.dto.DoctorPatientDetailResponse;
import com.example.drmayday.features.doctorpatient.dto.DoctorPatientPageResponse;
import com.example.drmayday.features.doctorpatient.dto.DoctorPatientSummaryResponse;
import com.example.drmayday.features.doctorpatient.service.DoctorPatientService;
import com.example.drmayday.repository.MedicalRecordRepository;
import com.example.drmayday.repository.PatientRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DoctorPatientServiceImpl implements DoctorPatientService {

    private final PatientRepository patientRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    public DoctorPatientServiceImpl(PatientRepository patientRepository,
                                    MedicalRecordRepository medicalRecordRepository) {
        this.patientRepository = patientRepository;
        this.medicalRecordRepository = medicalRecordRepository;
    }

    /**
     * DOCPAT_SEARCH_PATIENTS - Reuses the admin patient keyword search query with one-based pagination.
     */
    @Override
    @Transactional(readOnly = true)
    public DoctorPatientPageResponse searchPatients(String query, int page, int pageSize) {
        if (query == null || query.isBlank()) {
            throw new AppException(ErrorCode.MISSING_REQUIRED_PARAMETER, "Thiếu tham số tìm kiếm q");
        }
        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw new AppException(ErrorCode.INVALID_PARAMETER_VALUE,
                    "page phải >= 1 và page_size phải nằm trong khoảng 1 đến 100");
        }

        Page<Patient> patients = patientRepository.searchAdminPatients(
                query.trim(),
                null,
                PageRequest.of(page - 1, pageSize, Sort.by(Sort.Direction.ASC, "patientId")));

        return new DoctorPatientPageResponse(
                patients.map(DoctorPatientSummaryResponse::from).getContent(),
                page,
                pageSize,
                patients.getTotalElements(),
                patients.getTotalPages());
    }

    /**
     * DOCPAT_GET_PATIENT - Loads clinician-visible patient details and latest examination dates without exposing account fields.
     */
    @Override
    @Transactional(readOnly = true)
    public DoctorPatientDetailResponse getPatientDetail(Long patientId) {
        if (patientId == null || patientId <= 0) {
            throw new AppException(ErrorCode.INVALID_PARAMETER_VALUE, "patient_id phải là số nguyên dương");
        }

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new AppException(ErrorCode.PATIENT_PROFILE_NOT_FOUND));
        MedicalRecord latestRecord = medicalRecordRepository
                .findFirstByPatientIdOrderByMedicalRecordIdDesc(patientId)
                .orElse(null);

        return DoctorPatientDetailResponse.from(patient, latestRecord);
    }
}
