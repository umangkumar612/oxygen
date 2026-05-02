package com.eprs.api.forms;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface FormDefinitionRepository extends MongoRepository<FormDefinition, String> {
}
