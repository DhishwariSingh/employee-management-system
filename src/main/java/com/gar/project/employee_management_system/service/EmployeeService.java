package com.gar.project.employee_management_system.service;

import com.gar.project.employee_management_system.dto.EmployeeRequestDTO;
import com.gar.project.employee_management_system.dto.EmployeeResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {
    EmployeeResponseDTO saveEmployee(EmployeeRequestDTO employeeRequestDTO);

    Page<EmployeeResponseDTO> getAllEmployees(Pageable pageable);

    EmployeeResponseDTO getEmployeeById(Long id);

    EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO employeeRequestDTO);

    void deleteEmployee(Long id);
}
