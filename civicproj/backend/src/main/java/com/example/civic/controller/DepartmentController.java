package com.example.civic.controller;

import com.example.civic.model.Department;
import com.example.civic.repository.DepartmentRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/departments")
public class DepartmentController {
    private final DepartmentRepository deptRepo;

    public DepartmentController(DepartmentRepository deptRepo) {
        this.deptRepo = deptRepo;
    }

    @PostMapping
    public Department create(@RequestBody Department dept) {
        return deptRepo.save(dept);
    }

    @GetMapping
    public List<Department> all() {
        return deptRepo.findAll();
    }
}
