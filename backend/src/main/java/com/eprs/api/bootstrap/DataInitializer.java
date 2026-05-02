package com.eprs.api.bootstrap;

import com.eprs.api.forms.FormDefinition;
import com.eprs.api.forms.FormDefinitionRepository;
import com.eprs.api.organizations.Organization;
import com.eprs.api.organizations.OrganizationRepository;
import com.eprs.api.patients.PatientRecord;
import com.eprs.api.patients.PatientRecordRepository;
import com.eprs.api.qa.QaReview;
import com.eprs.api.qa.QaReviewRepository;
import com.eprs.api.qa.QaStatus;
import com.eprs.api.users.Role;
import com.eprs.api.users.User;
import com.eprs.api.users.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final OrganizationRepository organizations;
    private final PatientRecordRepository patients;
    private final FormDefinitionRepository forms;
    private final QaReviewRepository qaReviews;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository users, OrganizationRepository organizations, PatientRecordRepository patients, FormDefinitionRepository forms, QaReviewRepository qaReviews, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.organizations = organizations;
        this.patients = patients;
        this.forms = forms;
        this.qaReviews = qaReviews;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) {
            return;
        }

        Organization north = new Organization();
        north.name = "Northwind EMS";
        north.code = "NEMS";
        north.contactEmail = "ops@northwindems.local";
        north = organizations.save(north);

        Organization south = new Organization();
        south.name = "SouthCare Ambulance";
        south.code = "SCAR";
        south.contactEmail = "dispatch@southcare.local";
        south = organizations.save(south);

        saveUser("System Admin", "admin@eprs.local", "Password123!", Role.ADMIN, null, "Administrator");
        User provider = saveUser("Northwind Supervisor", "provider@eprs.local", "Password123!", Role.PROVIDER_ORG, north.id, "Operations Lead");
        User medic = saveUser("Dr. Maya Singh", "medic@eprs.local", "Password123!", Role.MEDICAL_PERSONNEL, north.id, "Emergency Physician");

        PatientRecord patient = new PatientRecord();
        patient.patient.name = "Ravi Kumar";
        patient.patient.age = 47;
        patient.patient.gender = "Male";
        patient.patient.contact = "+91-9876543210";
        patient.transport.pickupLocation = "Industrial Zone 14";
        patient.transport.destination = "City Trauma Center";
        patient.transport.unitNumber = "AMB-204";
        patient.transport.incidentTime = "2026-05-02T18:20:00";
        patient.medicalHistory = "Hypertension";
        patient.diagnosis = "Chest pain under investigation";
        patient.treatmentProvided = "Oxygen, ECG, IV access";
        patient.medications = List.of("Aspirin", "Nitroglycerin");
        patient.organizationId = north.id;
        patient.organizationName = north.name;
        patient.medicalPersonnelId = medic.id;
        patient.medicalPersonnelName = medic.name;
        patient.qaStatus = "PENDING";
        patient.createdAt = Instant.now();
        patient.updatedAt = patient.createdAt;
        patient = patients.save(patient);

        FormDefinition incident = new FormDefinition();
        incident.name = "Incident Reporting";
        incident.category = "Incident";
        incident.description = "Incident review workflow";
        incident.fields = List.of(
                field("name", "incidentType", "label", "Incident Type", "type", "select", "required", true, "options", List.of("Clinical", "Safety", "Collision")),
                field("name", "summary", "label", "Summary", "type", "textarea", "required", true),
                field("name", "severity", "label", "Severity", "type", "select", "options", List.of("Low", "Medium", "High"))
        );
        incident.createdAt = Instant.now();
        incident.updatedAt = incident.createdAt;
        forms.save(incident);

        FormDefinition medication = new FormDefinition();
        medication.name = "Medication Logs";
        medication.category = "Medication";
        medication.description = "Medication administration record";
        medication.fields = List.of(
                field("name", "medicationName", "label", "Medication", "type", "text", "required", true),
                field("name", "dose", "label", "Dose", "type", "text", "required", true),
                field("name", "route", "label", "Route", "type", "select", "options", List.of("PO", "IV", "IM", "Nebulized"))
        );
        medication.createdAt = Instant.now();
        medication.updatedAt = medication.createdAt;
        forms.save(medication);

        QaReview review = new QaReview();
        review.targetType = "PATIENT";
        review.targetId = patient.id;
        review.organizationId = north.id;
        review.reviewerId = provider.id;
        review.reviewerName = provider.name;
        review.status = QaStatus.REQUIRES_REVISION;
        QaReview.QaComment comment = new QaReview.QaComment();
        comment.fieldPath = "transport.unitNumber";
        comment.message = "Confirm transport unit against dispatch log";
        review.comments = List.of(comment);
        review.createdAt = Instant.now();
        review.updatedAt = review.createdAt;
        qaReviews.save(review);
    }

    private User saveUser(String name, String email, String password, Role role, String organizationId, String profession) {
        User user = new User();
        user.name = name;
        user.email = email;
        user.passwordHash = passwordEncoder.encode(password);
        user.role = role;
        user.organizationId = organizationId;
        user.profession = profession;
        return users.save(user);
    }

    private Map<String, Object> field(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }
}
