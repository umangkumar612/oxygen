package com.eprs.api.forms;

import com.eprs.api.common.ApiException;
import com.eprs.api.organizations.OrganizationRepository;
import com.eprs.api.security.AppUserDetails;
import com.eprs.api.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class FormService {
    private final FormDefinitionRepository definitions;
    private final FormSubmissionRepository submissions;
    private final OrganizationRepository organizations;

    public FormService(FormDefinitionRepository definitions, FormSubmissionRepository submissions, OrganizationRepository organizations) {
        this.definitions = definitions;
        this.submissions = submissions;
        this.organizations = organizations;
    }

    public List<FormDefinition> listDefinitions() {
        return definitions.findAll().stream().sorted((a, b) -> a.name.compareToIgnoreCase(b.name)).toList();
    }

    public FormDefinition createDefinition(FormDefinition payload) {
        requireAdmin();
        payload.id = null;
        payload.createdAt = Instant.now();
        payload.updatedAt = payload.createdAt;
        return definitions.save(payload);
    }

    public FormDefinition updateDefinition(String id, FormDefinition payload) {
        requireAdmin();
        FormDefinition existing = definitions.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Form not found"));
        existing.name = payload.name;
        existing.category = payload.category;
        existing.description = payload.description;
        existing.fields = payload.fields;
        existing.updatedAt = Instant.now();
        return definitions.save(existing);
    }

    public List<FormSubmission> listSubmissions() {
        if (SecurityUtils.isAdmin()) {
            return submissions.findAll().stream().sorted((a, b) -> b.createdAt.compareTo(a.createdAt)).toList();
        }
        return submissions.findByOrganizationIdOrderByCreatedAtDesc(SecurityUtils.currentUser().organizationId());
    }

    public FormSubmission createSubmission(String formId, Map<String, Object> payload) {
        FormDefinition form = definitions.findById(formId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Form not found"));
        AppUserDetails currentUser = SecurityUtils.currentUser();
        FormSubmission submission = new FormSubmission();
        submission.formId = form.id;
        submission.formName = form.name;
        submission.category = form.category;
        submission.payload = payload;
        submission.organizationId = currentUser.organizationId();
        submission.organizationName = organizations.findById(currentUser.organizationId()).map(organization -> organization.name).orElse(currentUser.organizationId());
        submission.submittedByUserId = currentUser.user().id;
        submission.submittedByName = currentUser.user().name;
        submission.qaStatus = "PENDING";
        submission.createdAt = Instant.now();
        return submissions.save(submission);
    }

    public FormSubmission saveQaStatus(String id, String status) {
        FormSubmission submission = getAccessibleSubmission(id);
        submission.qaStatus = status;
        return submissions.save(submission);
    }

    public FormSubmission getAccessibleSubmission(String id) {
        FormSubmission submission = submissions.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Submission not found"));
        if (!SecurityUtils.isAdmin() && !submission.organizationId.equals(SecurityUtils.currentUser().organizationId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You cannot access submissions outside your organization");
        }
        return submission;
    }

    private void requireAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only admins can manage form definitions");
        }
    }
}
