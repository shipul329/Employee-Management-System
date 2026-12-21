package com.shipul.ems.service;
import com.shipul.ems.dto.*;
import com.shipul.ems.exception.*;
import com.shipul.ems.model.*;
import com.shipul.ems.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional
public class EmployeeService {
    private final EmployeeRepository employees;
    private final DepartmentRepository departments;
    public EmployeeService(EmployeeRepository employees, DepartmentRepository departments){this.employees=employees;this.departments=departments;}
    @Transactional(readOnly=true)
    public List<EmployeeResponse> list(){return employees.findAllByOrderByNameAsc().stream().map(this::response).toList();}
    @Transactional(readOnly=true)
    public EmployeeResponse get(Long id){return response(find(id));}
    public EmployeeResponse create(EmployeeRequest r){
        String email=normalize(r.email());
        if(employees.existsByEmailIgnoreCase(email)) throw new ConflictException("Employee email already exists.");
        return response(employees.save(new Employee(r.name().trim(),email,department(r.departmentId()),r.jobTitle().trim(),r.status(),r.hireDate())));
    }
    public EmployeeResponse update(Long id, EmployeeRequest r){
        Employee e=find(id);
        String email=normalize(r.email());
        if(employees.existsByEmailIgnoreCaseAndIdNot(email,id)) throw new ConflictException("Employee email already exists.");
        e.update(r.name().trim(),email,department(r.departmentId()),r.jobTitle().trim(),r.status(),r.hireDate());
        return response(employees.save(e));
    }
    public void delete(Long id){employees.delete(find(id));}
    private Employee find(Long id){return employees.findById(id).orElseThrow(()->new ResourceNotFoundException("Employee not found."));}
    private Department department(Long id){return departments.findById(id).orElseThrow(()->new ResourceNotFoundException("Department not found."));}
    private String normalize(String s){return s.trim().toLowerCase(Locale.ROOT);}
    private EmployeeResponse response(Employee e){return new EmployeeResponse(e.getId(),e.getName(),e.getEmail(),e.getDepartment().getId(),e.getDepartment().getName(),e.getJobTitle(),e.getStatus(),e.getHireDate());}
}
