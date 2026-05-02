package com.eprs.api.patients;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PatientRecordRepository extends MongoRepository<PatientRecord, String> {
    List<PatientRecord> findByOrganizationIdOrderByUpdatedAtDesc(String organizationId);
}
