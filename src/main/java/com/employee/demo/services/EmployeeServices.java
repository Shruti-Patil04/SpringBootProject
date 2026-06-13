package com.employee.demo.services;


import com.employee.demo.entity.Employee;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class EmployeeServices {
    private final JdbcTemplate jdbcTemplate;
    public EmployeeServices(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate=jdbcTemplate;
    }

//    public String uploadFile(Long employeeId, String userName, MultipartFile file) throws Exception {
//
//        String uploadDir = "uploads/";
//        Files.createDirectories(Paths.get(uploadDir));
//
//        Path path = Paths.get(uploadDir, file.getOriginalFilename());
//        Files.write(path, file.getBytes());
//
//        String sql =
//                "UPDATE employee " +
//                        "SET file_name=?, modified_by=?, modified_date=? " +
//                        "WHERE id=?";
//
//        int rows = jdbcTemplate.update(
//                sql,
//                file.getOriginalFilename(),
//                userName,
//                LocalDateTime.now(),
//                employeeId
//        );
//
//        log.info("Rows updated = {}", rows);
//
//        if (rows == 0) {
//            return "Employee not found - DB not updated";
//        }
//
//        return "File uploaded and DB updated successfully";
//    }
    //addEmployee
    public int addEmployee(Employee employee){
        log.info("Adding Employee {}",employee.getName());

        String sql = "Insert into employee(name,department,salary) values(?,?,?)";
        log.info("Executing Query to insert employee {} ", sql);

        return jdbcTemplate.update(sql, employee.getName(), employee.getDepartment(), employee.getSalary());
    }
    //Get all employee
    public List<Employee> getAllEmployee(){
        log.info("Fetching all employees");
        String sql = "Select * from employee";
        return jdbcTemplate.query(sql, (rs, rowNum) ->{
            Employee emp=new Employee();
            emp.setId(rs.getInt("id"));
            emp.setName(rs.getString("name"));
            emp.setDepartment(rs.getString("department"));
            emp.setSalary(rs.getDouble("salary"));


            return emp;
        });

    }

    //update employee
    public int updateEmployee(int id,Employee employee){
        log.info("Updating employee with id {}", id);

        String sql="update employee set name=?, department=?, salary=?, file_name=?,modified_by=?, modified_date=? where id=?";
        return jdbcTemplate.update(sql, employee.getName(),employee.getDepartment(),employee.getSalary(), id);

    }

    public int deleteEmployee(int id){
        log.info("Deleting employee with id {}", id);
        String sql="Delete From Employee where id=?";
        return jdbcTemplate.update(sql , id);
    }

}
