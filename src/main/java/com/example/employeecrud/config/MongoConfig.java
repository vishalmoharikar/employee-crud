package com.example.employeecrud.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * Enables MongoDB Auditing so @CreatedDate and @LastModifiedDate
 * annotations on the Employee model are automatically populated.
 */
@Configuration
@EnableMongoAuditing
public class MongoConfig {
}
