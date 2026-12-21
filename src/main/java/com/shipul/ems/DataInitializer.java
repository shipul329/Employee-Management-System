package com.shipul.ems;
import com.shipul.ems.dto.AccountRequest;
import com.shipul.ems.service.AccountService;
import com.shipul.ems.model.*;
import com.shipul.ems.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import java.time.LocalDate;

@Configuration
public class DataInitializer {
    @Bean CommandLineRunner init(AccountService accounts,UserRepository users,DepartmentRepository departments,EmployeeRepository employees,
        @Value("${ems.admin.email:admin@ems.com}") String email,@Value("${ems.admin.password:}") String password,
        @Value("${ems.demo-data:false}") boolean demo){
        return args->{
            if(users.count()==0&&!password.isBlank()){
                if(password.length()<12)throw new IllegalArgumentException("EMS_ADMIN_PASSWORD must contain at least 12 characters.");
                accounts.create(new AccountRequest("Administrator",email,password,"ADMIN"));
            }
            if(demo&&departments.count()==0){
                Department eng=departments.save(new Department("Engineering"));
                Department people=departments.save(new Department("People & Culture"));
                Department finance=departments.save(new Department("Finance"));
                Department operations=departments.save(new Department("Operations"));
                Department product=departments.save(new Department("Product & Design"));
                String[][] sample={
                    {"Ayesha Rahman","Software Engineer","ACTIVE"},{"Tanvir Hasan","Backend Engineer","ACTIVE"},
                    {"Nadia Islam","People Partner","ACTIVE"},{"Arif Chowdhury","Finance Analyst","ON_LEAVE"},
                    {"Farhana Akter","Operations Lead","ACTIVE"},{"Rafi Ahmed","Product Designer","ACTIVE"},
                    {"Sadia Khan","QA Engineer","ACTIVE"},{"Mahin Ali","Product Manager","INACTIVE"},
                    {"Imran Hossain","Accountant","ACTIVE"},{"Tania Sultana","HR Coordinator","ACTIVE"}
                };
                Department[] depts={eng,eng,people,finance,operations,product,eng,product,finance,people};
                for(int i=0;i<sample.length;i++){
                    String[] row=sample[i];
                    employees.save(new Employee(row[0],row[0].toLowerCase(java.util.Locale.ROOT).replace(" ",".")+"@example.com",depts[i],row[1],row[2],LocalDate.now().minusMonths(i+2)));
                }
            }
        };
    }
}
