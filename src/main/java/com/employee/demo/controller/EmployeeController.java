package com.employee.demo.controller;

import com.employee.demo.entity.Employee;
import com.employee.demo.services.EmployeeServices;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.UrlResource;
import org.springframework.core.io.Resource;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/employees")
@Slf4j
public class EmployeeController {
    private final EmployeeServices employeeServices;
    public EmployeeController(EmployeeServices employeeServices){
        this.employeeServices=employeeServices;
    }

    @PostMapping("/add")
    public String addEmployee(@RequestBody Employee employee){
        log.info("POST /employees/add called");
        employeeServices.addEmployee(employee);
        return "Employee Added SuccessFully";
    }

    @GetMapping
    public List<Employee> getAllEmployee(){
        log.info("GET /employees called");
        return employeeServices.getAllEmployee();
    }

    @PutMapping("/{id}")
    public String updateEmployee(@PathVariable  int id, @RequestBody Employee employee){
        log.info("PUT /employees/{} called", id);
        employeeServices.updateEmployee(id,employee);
        return "Employee updated";

    }

    @DeleteMapping("/{id}")
    public String deleteEmployee(@PathVariable int id){
        log.info("DELETE /employees/{} called", id);
        employeeServices.deleteEmployee(id);
        return "Employee DEleted";
    }

//    @PostMapping(value="/upload",consumes = "multipart/form-data")
//    public String uploadFile(@RequestParam Long employeeId,@RequestParam String userName,@RequestParam("file")MultipartFile file)throws Exception{
//        return employeeServices.uploadFile(employeeId,userName,file);
//    }




}
