package com.shipul.ems.model;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="employees")
public class Employee {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=100)
    private String name;
    @Column(nullable=false, unique=true, length=254)
    private String email;
    @ManyToOne(optional=false)
    @JoinColumn(name="department_id", nullable=false)
    private Department department;
    @Column(nullable=false, length=100)
    private String jobTitle;
    @Column(nullable=false, length=20)
    private String status;
    @Column(nullable=false)
    private LocalDate hireDate;
    protected Employee() {}
    public Employee(String name, String email, Department department, String jobTitle, String status, LocalDate hireDate) {
        update(name,email,department,jobTitle,status,hireDate);
    }
    public void update(String name, String email, Department department, String jobTitle, String status, LocalDate hireDate) {
        this.name=name; this.email=email; this.department=department; this.jobTitle=jobTitle; this.status=status; this.hireDate=hireDate;
    }
    public Long getId(){return id;}
    public String getName(){return name;}
    public String getEmail(){return email;}
    public Department getDepartment(){return department;}
    public String getJobTitle(){return jobTitle;}
    public String getStatus(){return status;}
    public LocalDate getHireDate(){return hireDate;}
}
