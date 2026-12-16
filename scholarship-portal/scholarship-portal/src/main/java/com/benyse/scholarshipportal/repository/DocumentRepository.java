
package com.benyse.scholarshipportal.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.benyse.scholarshipportal.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long> {
}
