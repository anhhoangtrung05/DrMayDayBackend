package com.example.drmayday.features.doctorpatient.dto;

import com.example.drmayday.entity.MedicalRecord;
import com.example.drmayday.entity.Patient;
import com.example.drmayday.entity.Person;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record DoctorPatientDetailResponse(
        @JsonProperty("patient_id") Long patientId,
        @JsonProperty("full_name") String fullName,
        @JsonProperty("year_of_birth") Integer yearOfBirth,
        @JsonProperty("gender") String gender,
        @JsonProperty("phone") String phone,
        @JsonProperty("province_city") String provinceCity,
        @JsonProperty("ward_commune") String wardCommune,
        @JsonProperty("street_address") String streetAddress,
        @JsonProperty("occupation") String occupation,
        @JsonProperty("ethnicity") String ethnicity,
        @JsonProperty("health_insurance_number") String healthInsuranceNumber,
        @JsonProperty("health_insurance_valid_until") LocalDate healthInsuranceValidUntil,
        @JsonProperty("emergency_contact_name_and_address") String emergencyContactNameAndAddress,
        @JsonProperty("emergency_contact_phone_number") String emergencyContactPhoneNumber,
        @JsonProperty("first_examination_at") OffsetDateTime firstExaminationAt,
        @JsonProperty("outpatient_treatment_start_date") LocalDate outpatientTreatmentStartDate,
        @JsonProperty("outpatient_treatment_end_date") LocalDate outpatientTreatmentEndDate) {

    public static DoctorPatientDetailResponse from(Patient patient, MedicalRecord latestRecord) {
        Person person = patient.getPerson();
        return new DoctorPatientDetailResponse(
                patient.getPatientId(),
                person != null ? person.getFullName() : null,
                person != null && person.getBirthDate() != null ? person.getBirthDate().getYear() : null,
                person != null ? person.getGender() : null,
                person != null ? person.getPhoneNumber() : null,
                person != null ? person.getProvinceCity() : null,
                person != null ? person.getCommuneWard() : null,
                person != null ? person.getStreetAddress() : null,
                patient.getOccupation(),
                patient.getEthnicity(),
                patient.getHealthInsuranceNumber(),
                patient.getHealthInsuranceValidUntil(),
                patient.getEmergencyContactNameAndAddress(),
                patient.getEmergencyContactPhone(),
                latestRecord != null ? latestRecord.getFirstVisitAt() : null,
                latestRecord != null ? latestRecord.getOutpatientTreatmentStartDate() : null,
                latestRecord != null ? latestRecord.getOutpatientTreatmentEndDate() : null);
    }
}
