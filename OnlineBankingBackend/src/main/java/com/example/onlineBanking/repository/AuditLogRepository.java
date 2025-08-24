package com.example.onlineBanking.repository;

import com.example.onlineBanking.modal.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Integer> {
    
    List<AuditLog> findAllByOrderByTimestampDesc();
    
    List<AuditLog> findByTableName(String tableName);
    
    List<AuditLog> findByModifiedBy(String modifiedBy);
}
