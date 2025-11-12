package com.gar.project.employee_management_system.service;

import com.gar.project.employee_management_system.dto.EmployeeRequestDTO;
import com.gar.project.employee_management_system.dto.EmployeeResponseDTO;
import com.gar.project.employee_management_system.exception.ResourceNotFoundException;
import com.gar.project.employee_management_system.model.Employee;
import com.gar.project.employee_management_system.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmployeeServiceImpl.class);
    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public EmployeeResponseDTO saveEmployee(EmployeeRequestDTO employeeRequestDTO) {
        logger.info("Creating new employee with email: {}", employeeRequestDTO.getEmail());
        
        Employee employee = convertToEntity(employeeRequestDTO);
        Employee savedEmployee = employeeRepository.save(employee);
        
        logger.info("Employee created successfully with ID: {}", savedEmployee.getId());
        return convertToDTO(savedEmployee);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponseDTO> getAllEmployees(Pageable pageable) {
        logger.info("Fetching all employees with pagination - page: {}, size: {}", 
                   pageable.getPageNumber(), pageable.getPageSize());
        
        Page<Employee> employees = employeeRepository.findAll(pageable);
        logger.info("Found {} employees", employees.getTotalElements());
        
        return employees.map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponseDTO getEmployeeById(Long id) {
        logger.info("Fetching employee with ID: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Employee not found with ID: {}", id);
                    return new ResourceNotFoundException("Employee", "id", id);
                });
        
        return convertToDTO(employee);
    }

    @Override
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO employeeRequestDTO) {
        logger.info("Updating employee with ID: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Employee not found with ID: {} for update", id);
                    return new ResourceNotFoundException("Employee", "id", id);
                });
        
        employee.setFirstName(employeeRequestDTO.getFirstName());
        employee.setLastName(employeeRequestDTO.getLastName());
        employee.setEmail(employeeRequestDTO.getEmail());
        employee.setDepartment(employeeRequestDTO.getDepartment());
        
        // Save will trigger @UpdateTimestamp automatically in database
        employeeRepository.save(employee);
        
        // Reload from database to get the updated timestamp in the response
        // The timestamp is updated in DB by @UpdateTimestamp, but entity in memory doesn't have it yet
        Employee updatedEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", id));
        
        logger.info("Employee updated successfully with ID: {}", id);
        
        return convertToDTO(updatedEmployee);
    }

    @Override
    public void deleteEmployee(Long id) {
        logger.info("Deleting employee with ID: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Employee not found with ID: {} for deletion", id);
                    return new ResourceNotFoundException("Employee", "id", id);
                });
        
        employeeRepository.delete(employee);
        logger.info("Employee deleted successfully with ID: {}", id);
    }
    
    private Employee convertToEntity(EmployeeRequestDTO dto) {
        Employee employee = new Employee();
        employee.setFirstName(dto.getFirstName());
        employee.setLastName(dto.getLastName());
        employee.setEmail(dto.getEmail());
        employee.setDepartment(dto.getDepartment());
        return employee;
    }
    
    private EmployeeResponseDTO convertToDTO(Employee employee) {
        EmployeeResponseDTO dto = new EmployeeResponseDTO();
        dto.setId(employee.getId());
        dto.setFirstName(employee.getFirstName());
        dto.setLastName(employee.getLastName());
        dto.setEmail(employee.getEmail());
        dto.setDepartment(employee.getDepartment());
        dto.setCreatedAt(employee.getCreatedAt());
        dto.setUpdatedAt(employee.getUpdatedAt());
        return dto;
    }
}
