package com.tecylab.product_api.repository;

import com.tecylab.product_api.model.audit.AuditLog;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository extends MongoRepository<AuditLog, String> {


}
