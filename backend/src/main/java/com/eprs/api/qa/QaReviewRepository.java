package com.eprs.api.qa;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QaReviewRepository extends MongoRepository<QaReview, String> {
    List<QaReview> findByOrganizationIdOrderByUpdatedAtDesc(String organizationId);
}
