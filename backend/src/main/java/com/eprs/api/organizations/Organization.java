package com.eprs.api.organizations;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("organizations")
public class Organization {
    @Id
    public String id;
    public String name;
    public String code;
    public String contactEmail;
}
