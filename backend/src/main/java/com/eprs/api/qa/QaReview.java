package com.eprs.api.qa;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document("qa_reviews")
public class QaReview {
    @Id
    public String id;
    public String targetType;
    public String targetId;
    public String organizationId;
    public String reviewerId;
    public String reviewerName;
    public QaStatus status = QaStatus.PENDING;
    public List<QaComment> comments = new ArrayList<>();
    public Instant createdAt;
    public Instant updatedAt;

    public static class QaComment {
        public String fieldPath;
        public String message;
    }
}
