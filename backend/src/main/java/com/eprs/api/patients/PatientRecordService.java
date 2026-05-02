package com.eprs.api.patients;

import com.eprs.api.common.ApiException;
import com.eprs.api.security.AppUserDetails;
import com.eprs.api.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class PatientRecordService {
    private final PatientRecordRepository patients;

    public PatientRecordService(PatientRecordRepository patients) {
        this.patients = patients;
    }

    public List<PatientRecord> list() {
        AppUserDetails currentUser = SecurityUtils.currentUser();
        if (SecurityUtils.isAdmin()) {
            return patients.findAll().stream().sorted((a, b) -> b.updatedAt.compareTo(a.updatedAt)).toList();
        }
        return patients.findByOrganizationIdOrderByUpdatedAtDesc(currentUser.organizationId());
    }

    public PatientRecord create(PatientRecord payload) {
        AppUserDetails currentUser = SecurityUtils.currentUser();
        payload.id = null;
        payload.organizationId = SecurityUtils.isAdmin() && payload.organizationId != null ? payload.organizationId : currentUser.organizationId();
        if (payload.organizationId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Organization is required");
        }
        if (payload.organizationName == null) {
            payload.organizationName = payload.organizationId;
        }
        payload.medicalPersonnelId = currentUser.user().id;
        payload.medicalPersonnelName = currentUser.user().name;
        payload.qaStatus = payload.qaStatus == null ? "PENDING" : payload.qaStatus;
        payload.createdAt = Instant.now();
        payload.updatedAt = payload.createdAt;
        return patients.save(payload);
    }

    public PatientRecord update(String id, PatientRecord payload) {
        PatientRecord existing = getAccessible(id);
        existing.patient = payload.patient;
        existing.transport = payload.transport;
        existing.medicalHistory = payload.medicalHistory;
        existing.diagnosis = payload.diagnosis;
        existing.treatmentProvided = payload.treatmentProvided;
        existing.medications = payload.medications;
        existing.updatedAt = Instant.now();
        return patients.save(existing);
    }

    public PatientRecord saveQaStatus(String id, String status) {
        PatientRecord existing = getAccessible(id);
        existing.qaStatus = status;
        existing.updatedAt = Instant.now();
        return patients.save(existing);
    }

    public void delete(String id) {
        patients.delete(getAccessible(id));
    }

    public PatientRecord getAccessible(String id) {
        PatientRecord record = patients.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Patient record not found"));
        if (!SecurityUtils.isAdmin() && !record.organizationId.equals(SecurityUtils.currentUser().organizationId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot access records outside your organization");
        }
        return record;
    }
}
