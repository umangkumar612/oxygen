package com.eprs.api.forms;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FormSubmissionRepository extends MongoRepository<FormSubmission, String> {
    List<FormSubmission> findByOrganizationIdOrderByCreatedAtDesc(String organizationId);
}
