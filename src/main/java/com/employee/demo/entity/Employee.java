package com.employee.demo.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="employee")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY )
    private int id;
    private String name;
    private String department;
    @NonNull
    private double salary;
//    @Column(name = "file_name")
//    private String fileName;
//
//    @Column(name = "created_by")
//    private String createdBy;
//    @Column(name = "created_date")
//    private LocalDateTime createDate;
//    @Column(name = "modified_by")
//    private String modifiedBy;
//    @Column(name = "modified_date")
//    private String modifiedDate;
    @Column(name="delete_flag")
    private boolean deleteFlag;
}
