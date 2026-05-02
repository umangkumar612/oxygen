package com.eprs.api.patients;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document("patients")
public class PatientRecord {
    @Id
    public String id;
    public PatientDetails patient = new PatientDetails();
    public TransportDetails transport = new TransportDetails();
    public String medicalHistory;
    public String diagnosis;
    public String treatmentProvided;
    public List<String> medications = new ArrayList<>();
    public String organizationId;
    public String organizationName;
    public String medicalPersonnelId;
    public String medicalPersonnelName;
    public String qaStatus;
    public Instant createdAt;
    public Instant updatedAt;

    public static class PatientDetails {
        public String name;
        public Integer age;
        public String gender;
        public String contact;
    }

    public static class TransportDetails {
        public String pickupLocation;
        public String destination;
        public String unitNumber;
        public String incidentTime;
    }
}
