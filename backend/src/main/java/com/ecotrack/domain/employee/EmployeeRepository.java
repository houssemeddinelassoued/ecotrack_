package com.ecotrack.domain.employee;

import java.util.List;

public interface EmployeeRepository {

    Employee save(Employee employee);

    List<Employee> findByCompanyId(Integer companyId);
}