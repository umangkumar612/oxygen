package com.eprs.api.forms;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Document("form_submissions")
public class FormSubmission {
    @Id
    public String id;
    public String formId;
    public String formName;
    public String category;
    public Map<String, Object> payload = new HashMap<>();
    public String organizationId;
    public String organizationName;
    public String submittedByUserId;
    public String submittedByName;
    public String qaStatus;
    public Instant createdAt;
}
