package com.example.drmayday.features.doctorpatient.service.impl;

import com.example.drmayday.common.exception.AppException;
import com.example.drmayday.common.exception.ErrorCode;
import com.example.drmayday.entity.MedicalRecord;
import com.example.drmayday.entity.Patient;
import com.example.drmayday.entity.Person;
import com.example.drmayday.features.doctorpatient.dto.DoctorPatientDetailResponse;
import com.example.drmayday.features.doctorpatient.dto.DoctorPatientPageResponse;
import com.example.drmayday.repository.MedicalRecordRepository;
import com.example.drmayday.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DoctorPatientServiceImplTest {

    private static final Long PATIENT_ID = 9L;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private MedicalRecordRepository medicalRecordRepository;

    private DoctorPatientServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new DoctorPatientServiceImpl(patientRepository, medicalRecordRepository);
    }

    private static Patient patient() {
        Person person = Person.builder()
                .personId(PATIENT_ID)
                .fullName("Nguyễn Thị Mai")
                .birthDate(LocalDate.of(1992, 5, 14))
                .gender("Nu")
                .phoneNumber("0912345678")
                .provinceCity("Hà Nội")
                .communeWard("Phường Bách Khoa")
                .streetAddress("Số 10")
                .build();
        return Patient.builder()
                .patientId(PATIENT_ID)
                .hisCode("HIS-999")
                .occupation("Can bo cong chuc")
                .ethnicity("Kinh")
                .healthInsuranceNumber("BHYT-123")
                .healthInsuranceValidUntil(LocalDate.of(2030, 12, 31))
                .emergencyContactNameAndAddress("Nguyễn Văn B, Hà Nội")
                .emergencyContactPhone("0988888888")
                .person(person)
                .build();
    }

    @Nested
    @DisplayName("DOCPAT_SEARCH_PATIENTS")
    class SearchPatientsTests {

        @Test
        @DisplayName("[Happy Path] Tìm bệnh nhân theo từ khóa dùng lại query tìm kiếm hiện có và phân trang")
        void searchPatients_validKeyword_returnsPagedSummaries() {
            Pageable expectedPageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "patientId"));
            when(patientRepository.searchAdminPatients("Mai", null, expectedPageable))
                    .thenReturn(new PageImpl<>(List.of(patient()), expectedPageable, 1));

            DoctorPatientPageResponse result = service.searchPatients("  Mai ", 1, 20);

            assertThat(result.items()).hasSize(1);
            assertThat(result.items().get(0).patientId()).isEqualTo(PATIENT_ID);
            assertThat(result.items().get(0).fullName()).isEqualTo("Nguyễn Thị Mai");
            assertThat(result.items().get(0).phone()).isEqualTo("0912345678");
            assertThat(result.items().get(0).yearOfBirth()).isEqualTo(1992);
            assertThat(result.items().get(0).gender()).isEqualTo("Nu");
            assertThat(result.totalItems()).isEqualTo(1);
            verify(patientRepository).searchAdminPatients("Mai", null, expectedPageable);
        }

        @Test
        @DisplayName("[Alternate Path] Không có kết quả phù hợp trả danh sách rỗng")
        void searchPatients_noMatch_returnsEmptyPage() {
            when(patientRepository.searchAdminPatients(eq("0999"), eq(null), any(Pageable.class)))
                    .thenReturn(Page.empty());

            DoctorPatientPageResponse result = service.searchPatients("0999", 1, 20);

            assertThat(result.items()).isEmpty();
            assertThat(result.totalItems()).isZero();
        }

        @Test
        @DisplayName("[Unhappy Path] Thiếu hoặc rỗng tham số q báo MISSING_REQUIRED_PARAMETER")
        void searchPatients_missingQuery_throwsMissingRequiredParameter() {
            assertThatThrownBy(() -> service.searchPatients(null, 1, 20))
                    .isInstanceOfSatisfying(AppException.class,
                            ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.MISSING_REQUIRED_PARAMETER));
            assertThatThrownBy(() -> service.searchPatients("   ", 1, 20))
                    .isInstanceOfSatisfying(AppException.class,
                            ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.MISSING_REQUIRED_PARAMETER));
            verifyNoInteractions(patientRepository);
        }

        @Test
        @DisplayName("[Unhappy Path] Tham số phân trang không hợp lệ báo INVALID_PARAMETER_VALUE")
        void searchPatients_invalidPaging_throwsInvalidParameter() {
            assertThatThrownBy(() -> service.searchPatients("Mai", 0, 20))
                    .isInstanceOfSatisfying(AppException.class,
                            ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_PARAMETER_VALUE));
            assertThatThrownBy(() -> service.searchPatients("Mai", 1, 101))
                    .isInstanceOfSatisfying(AppException.class,
                            ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_PARAMETER_VALUE));
            verifyNoInteractions(patientRepository);
        }
    }

    @Nested
    @DisplayName("DOCPAT_GET_PATIENT")
    class GetPatientDetailTests {

        @Test
        @DisplayName("[Happy Path] Lấy chi tiết bệnh nhân kèm mốc khám từ hồ sơ gần nhất")
        void getPatientDetail_withMedicalRecord_returnsDetails() {
            OffsetDateTime firstVisit = OffsetDateTime.parse("2026-10-01T08:30:00Z");
            MedicalRecord latest = MedicalRecord.builder()
                    .medicalRecordId(55L)
                    .patientId(PATIENT_ID)
                    .firstVisitAt(firstVisit)
                    .outpatientTreatmentStartDate(LocalDate.of(2026, 10, 1))
                    .outpatientTreatmentEndDate(LocalDate.of(2026, 10, 15))
                    .build();
            when(patientRepository.findById(PATIENT_ID)).thenReturn(Optional.of(patient()));
            when(medicalRecordRepository.findFirstByPatientIdOrderByMedicalRecordIdDesc(PATIENT_ID))
                    .thenReturn(Optional.of(latest));

            DoctorPatientDetailResponse detail = service.getPatientDetail(PATIENT_ID);

            assertThat(detail.patientId()).isEqualTo(PATIENT_ID);
            assertThat(detail.fullName()).isEqualTo("Nguyễn Thị Mai");
            assertThat(detail.yearOfBirth()).isEqualTo(1992);
            assertThat(detail.healthInsuranceNumber()).isEqualTo("BHYT-123");
            assertThat(detail.firstExaminationAt()).isEqualTo(firstVisit);
            assertThat(detail.outpatientTreatmentStartDate()).isEqualTo(LocalDate.of(2026, 10, 1));
            assertThat(detail.outpatientTreatmentEndDate()).isEqualTo(LocalDate.of(2026, 10, 15));
        }

        @Test
        @DisplayName("[Alternate Path] Bệnh nhân chưa có hồ sơ bệnh án vẫn trả đủ thông tin cá nhân")
        void getPatientDetail_noMedicalRecord_returnsPatientInfoWithNullDates() {
            when(patientRepository.findById(PATIENT_ID)).thenReturn(Optional.of(patient()));
            when(medicalRecordRepository.findFirstByPatientIdOrderByMedicalRecordIdDesc(PATIENT_ID))
                    .thenReturn(Optional.empty());

            DoctorPatientDetailResponse detail = service.getPatientDetail(PATIENT_ID);

            assertThat(detail.patientId()).isEqualTo(PATIENT_ID);
            assertThat(detail.firstExaminationAt()).isNull();
            assertThat(detail.outpatientTreatmentStartDate()).isNull();
            assertThat(detail.outpatientTreatmentEndDate()).isNull();
        }

        @Test
        @DisplayName("[Unhappy Path] Không tìm thấy bệnh nhân báo PATIENT_PROFILE_NOT_FOUND")
        void getPatientDetail_notFound_throwsNotFound() {
            when(patientRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.getPatientDetail(999L))
                    .isInstanceOfSatisfying(AppException.class,
                            ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.PATIENT_PROFILE_NOT_FOUND));
        }

        @Test
        @DisplayName("[Unhappy Path] patient_id không dương báo INVALID_PARAMETER_VALUE")
        void getPatientDetail_nonPositiveId_throwsInvalidParameter() {
            assertThatThrownBy(() -> service.getPatientDetail(0L))
                    .isInstanceOfSatisfying(AppException.class,
                            ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_PARAMETER_VALUE));
            verifyNoInteractions(patientRepository, medicalRecordRepository);
        }
    }
}
