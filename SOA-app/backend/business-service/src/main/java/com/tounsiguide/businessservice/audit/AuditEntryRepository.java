package com.tounsiguide.businessservice.audit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {

    Page<AuditEntry> findAllByPageIdAndActionIn(Long pageId, Collection<AuditAction> actions, Pageable pageable);

    List<AuditEntry> findAllByRequestIdOrderByIdAsc(Long requestId);

    Page<AuditEntry> findAllByPageId(Long pageId, Pageable pageable);

    Optional<AuditEntry> findFirstByPageIdOrderByCreatedAtDescIdDesc(Long pageId);
}
