package com.eprs.api.dashboard;

import com.eprs.api.forms.FormSubmissionRepository;
import com.eprs.api.organizations.OrganizationRepository;
import com.eprs.api.patients.PatientRecordRepository;
import com.eprs.api.qa.QaReviewRepository;
import com.eprs.api.security.SecurityUtils;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {
    private final PatientRecordRepository patients;
    private final FormSubmissionRepository submissions;
    private final QaReviewRepository reviews;
    private final OrganizationRepository organizations;

    public DashboardService(PatientRecordRepository patients, FormSubmissionRepository submissions, QaReviewRepository reviews, OrganizationRepository organizations) {
        this.patients = patients;
        this.submissions = submissions;
        this.reviews = reviews;
        this.organizations = organizations;
    }

    public Map<String, Object> snapshot() {
        String organizationId = SecurityUtils.isAdmin() ? null : SecurityUtils.currentUser().organizationId();
        long patientCount = organizationId == null ? patients.count() : patients.findByOrganizationIdOrderByUpdatedAtDesc(organizationId).size();
        long submissionCount = organizationId == null ? submissions.count() : submissions.findByOrganizationIdOrderByCreatedAtDesc(organizationId).size();
        List<Map<String, Object>> qaStatus = reviews.findAll().stream()
                .filter(review -> organizationId == null || organizationId.equals(review.organizationId))
                .collect(Collectors.groupingBy(review -> review.status.name(), LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> metric(entry.getKey(), entry.getValue()))
                .toList();
        List<Map<String, Object>> organizationStats = organizations.findAll().stream()
                .map(organization -> organizationMetric(
                        organization.name,
                        patients.findByOrganizationIdOrderByUpdatedAtDesc(organization.id).size(),
                        submissions.findByOrganizationIdOrderByCreatedAtDesc(organization.id).size()
                ))
                .toList();
        return Map.of(
                "totalRecords", patientCount + submissionCount,
                "patientRecords", patientCount,
                "dynamicRecords", submissionCount,
                "qaReviews", organizationId == null ? reviews.count() : reviews.findByOrganizationIdOrderByUpdatedAtDesc(organizationId).size(),
                "organizations", organizations.count(),
                "qaStatus", qaStatus,
                "organizationStats", organizationStats
        );
    }

    private Map<String, Object> metric(String name, Object value) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", name);
        map.put("value", value);
        return map;
    }

    private Map<String, Object> organizationMetric(String name, int patients, int forms) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("name", name);
        map.put("patients", patients);
        map.put("forms", forms);
        return map;
    }
}
