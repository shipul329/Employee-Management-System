package com.shipul.ems.service;
import com.shipul.ems.dto.*;
import com.shipul.ems.exception.*;
import com.shipul.ems.model.Department;
import com.shipul.ems.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class DepartmentService {
    private final DepartmentRepository departments;
    private final EmployeeRepository employees;
    public DepartmentService(DepartmentRepository departments, EmployeeRepository employees){this.departments=departments;this.employees=employees;}
    @Transactional(readOnly=true)
    public List<DepartmentResponse> list(){return departments.findAllByOrderByNameAsc().stream().map(this::response).toList();}
    @Transactional(readOnly=true)
    public DepartmentResponse get(Long id){return response(find(id));}
    public DepartmentResponse create(DepartmentRequest r){
        String name=r.name().trim();
        if(departments.existsByNameIgnoreCase(name))throw new ConflictException("Department name already exists.");
        return response(departments.save(new Department(name)));
    }
    public DepartmentResponse update(Long id,DepartmentRequest r){
        Department d=find(id);String name=r.name().trim();
        if(departments.existsByNameIgnoreCaseAndIdNot(name,id))throw new ConflictException("Department name already exists.");
        d.setName(name);return response(departments.save(d));
    }
    public void delete(Long id){
        Department d=find(id);
        if(employees.countByDepartmentId(id)>0)throw new ConflictException("Move employees to another department before deleting this one.");
        departments.delete(d);
    }
    private Department find(Long id){return departments.findById(id).orElseThrow(()->new ResourceNotFoundException("Department not found."));}
    private DepartmentResponse response(Department d){return new DepartmentResponse(d.getId(),d.getName(),employees.countByDepartmentId(d.getId()));}
}
