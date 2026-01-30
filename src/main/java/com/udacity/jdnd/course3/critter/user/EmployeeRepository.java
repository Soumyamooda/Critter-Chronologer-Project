package com.udacity.jdnd.course3.critter.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    // Find employees available on a specific day
    List<Employee> findAllByDaysAvailableContaining(DayOfWeek day);

    // Optional: Method to find employees with specific skills
    // We'll handle skill filtering in service layer
}