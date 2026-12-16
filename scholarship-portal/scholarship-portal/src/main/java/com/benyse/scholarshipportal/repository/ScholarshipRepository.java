
package com.benyse.scholarshipportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.benyse.scholarshipportal.entity.Scholarship;

public interface ScholarshipRepository
        extends JpaRepository<Scholarship, Long> {

    List<Scholarship> findByActiveTrue();

}
