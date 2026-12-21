package com.shipul.ems.controller;
import com.shipul.ems.dto.*;
import com.shipul.ems.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentService service;
    public DepartmentController(DepartmentService service){this.service=service;}
    @GetMapping public List<DepartmentResponse> list(){return service.list();}
    @GetMapping("/{id}") public DepartmentResponse get(@PathVariable Long id){return service.get(id);}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public DepartmentResponse create(@Valid @RequestBody DepartmentRequest r){return service.create(r);}
    @PutMapping("/{id}") public DepartmentResponse update(@PathVariable Long id,@Valid @RequestBody DepartmentRequest r){return service.update(id,r);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
}
