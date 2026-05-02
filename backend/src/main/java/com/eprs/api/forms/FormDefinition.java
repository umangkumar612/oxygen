package com.eprs.api.forms;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Document("forms")
public class FormDefinition {
    @Id
    public String id;
    public String name;
    public String category;
    public String description;
    public List<Map<String, Object>> fields = new ArrayList<>();
    public Instant createdAt;
    public Instant updatedAt;
}
