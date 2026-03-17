package com.aml.scanner.repository;

import com.aml.scanner.model.BlacklistEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BlacklistRepository extends JpaRepository<BlacklistEntry, Long> {
    
    List<BlacklistEntry> findByActiveTrue();
    
    List<BlacklistEntry> findByActiveTrueOrderByCreatedAtDesc();
    
    List<BlacklistEntry> findAllByOrderByCreatedAtDesc();
    
    @Query("SELECT b FROM BlacklistEntry b WHERE b.active = true AND b.name LIKE %:keyword%")
    List<BlacklistEntry> searchByName(String keyword);
    
    long countByActiveTrue();
}
