
package com.benyse.scholarshipportal.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.benyse.scholarshipportal.entity.Application;
import com.benyse.scholarshipportal.entity.User;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByStudent(User student);

    boolean existsByStudentIdAndScholarshipId(Long studentId, Long scholarshipId);
}
