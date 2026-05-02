package com.eprs.api.qa;

import com.eprs.api.common.ApiException;
import com.eprs.api.forms.FormService;
import com.eprs.api.forms.FormSubmission;
import com.eprs.api.patients.PatientRecord;
import com.eprs.api.patients.PatientRecordService;
import com.eprs.api.security.SecurityUtils;
import com.eprs.api.users.Role;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class QaService {
    private final QaReviewRepository reviews;
    private final PatientRecordService patients;
    private final FormService forms;

    public QaService(QaReviewRepository reviews, PatientRecordService patients, FormService forms) {
        this.reviews = reviews;
        this.patients = patients;
        this.forms = forms;
    }

    public List<QaReview> list() {
        if (SecurityUtils.isAdmin()) {
            return reviews.findAll().stream().sorted((a, b) -> b.updatedAt.compareTo(a.updatedAt)).toList();
        }
        return reviews.findByOrganizationIdOrderByUpdatedAtDesc(SecurityUtils.currentUser().organizationId());
    }

    public QaReview create(QaReview payload) {
        enforceQaRole();
        String organizationId = resolveTargetOrganization(payload.targetType, payload.targetId);
        if (!SecurityUtils.isAdmin() && !organizationId.equals(SecurityUtils.currentUser().organizationId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot review records outside your organization");
        }
        payload.id = null;
        payload.organizationId = organizationId;
        payload.reviewerId = SecurityUtils.currentUser().user().id;
        payload.reviewerName = SecurityUtils.currentUser().user().name;
        payload.createdAt = Instant.now();
        payload.updatedAt = payload.createdAt;
        QaReview saved = reviews.save(payload);
        updateTargetStatus(saved.targetType, saved.targetId, saved.status.name());
        return saved;
    }

    public QaReview update(String id, QaReview payload) {
        enforceQaRole();
        QaReview existing = getAccessible(id);
        existing.status = payload.status;
        existing.comments = payload.comments;
        existing.updatedAt = Instant.now();
        QaReview saved = reviews.save(existing);
        updateTargetStatus(saved.targetType, saved.targetId, saved.status.name());
        return saved;
    }

    private QaReview getAccessible(String id) {
        QaReview review = reviews.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "QA review not found"));
        if (!SecurityUtils.isAdmin() && !review.organizationId.equals(SecurityUtils.currentUser().organizationId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot access QA outside your organization");
        }
        return review;
    }

    private String resolveTargetOrganization(String targetType, String targetId) {
        return switch (targetType) {
            case "PATIENT" -> {
                PatientRecord patient = patients.getAccessible(targetId);
                yield patient.organizationId;
            }
            case "FORM_SUBMISSION" -> {
                FormSubmission submission = forms.getAccessibleSubmission(targetId);
                yield submission.organizationId;
            }
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported QA target type");
        };
    }

    private void updateTargetStatus(String targetType, String targetId, String status) {
        if ("PATIENT".equals(targetType)) {
            patients.saveQaStatus(targetId, status);
            return;
        }
        if ("FORM_SUBMISSION".equals(targetType)) {
            forms.saveQaStatus(targetId, status);
        }
    }

    private void enforceQaRole() {
        Role role = SecurityUtils.currentUser().role();
        if (role == Role.MEDICAL_PERSONNEL) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Medical personnel cannot perform QA reviews");
        }
    }
}
