package com.shipul.ems;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shipul.ems.dto.AccountRequest;
import com.shipul.ems.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import java.time.LocalDate;
import java.util.Map;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={
    "spring.datasource.url=jdbc:h2:mem:ems-test;DB_CLOSE_DELAY=-1",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "ems.admin.password=TestPassword123!",
    "ems.demo-data=false"
})
@AutoConfigureMockMvc
class EmployeeManagementIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired AccountService accounts;
    private String adminToken;
    private String viewerToken;
    @BeforeEach void login() throws Exception {
        adminToken=token("admin@ems.com","TestPassword123!");
        try{accounts.get("viewer@example.com");}catch(com.shipul.ems.exception.ResourceNotFoundException e){
            accounts.create(new AccountRequest("Viewer","viewer@example.com","ViewerPassword123!","VIEWER"));
        }
        viewerToken=token("viewer@example.com","ViewerPassword123!");
    }
    private String token(String email,String password)throws Exception{
        String body=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(Map.of("email",email,"password",password))))
            .andExpect(status().isOk()).andExpect(jsonPath("$.user.email").value(email))
            .andReturn().getResponse().getContentAsString();
        return "Bearer "+json.readTree(body).get("token").asText();
    }
    @Test void authenticationAndAuthorization() throws Exception{
        mvc.perform(get("/api/employees")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/employees").header("Authorization","Bearer invalid.token")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\":\"admin@ems.com\",\"password\":\"wrong\"}")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/auth/me").header("Authorization",adminToken)).andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));
        mvc.perform(get("/api/employees").header("Authorization",viewerToken)).andExpect(status().isOk());
        mvc.perform(post("/api/departments").header("Authorization",viewerToken).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Denied\"}")).andExpect(status().isForbidden());
        mvc.perform(get("/api/accounts").header("Authorization",viewerToken)).andExpect(status().isForbidden());
        mvc.perform(get("/api/accounts").header("Authorization",adminToken)).andExpect(status().isOk()).andExpect(jsonPath("$[0].password").doesNotExist());
    }
    @Test void employeeAndDepartmentLifecycle() throws Exception{
        String deptBody=mvc.perform(post("/api/departments").header("Authorization",adminToken).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Engineering Test\"}"))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long dept=json.readTree(deptBody).get("id").asLong();
        mvc.perform(post("/api/departments").header("Authorization",adminToken).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"engineering test\"}")).andExpect(status().isConflict());
        mvc.perform(put("/api/departments/"+dept).header("Authorization",adminToken).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Platform Test\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Platform Test"));
        String request=json.writeValueAsString(Map.of("name","Test Employee","email","employee@example.com","departmentId",dept,"jobTitle","Engineer","status","ACTIVE","hireDate", LocalDate.now().minusDays(2).toString()));
        String result=mvc.perform(post("/api/employees").header("Authorization",adminToken).contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isCreated()).andExpect(jsonPath("$.departmentName").value("Platform Test")).andReturn().getResponse().getContentAsString();
        long emp=json.readTree(result).get("id").asLong();
        mvc.perform(get("/api/employees/"+emp).header("Authorization",viewerToken)).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("employee@example.com"));
        mvc.perform(post("/api/employees").header("Authorization",adminToken).contentType(MediaType.APPLICATION_JSON).content(request)).andExpect(status().isConflict());
        mvc.perform(delete("/api/departments/"+dept).header("Authorization",adminToken)).andExpect(status().isConflict());
        mvc.perform(put("/api/employees/"+emp).header("Authorization",adminToken).contentType(MediaType.APPLICATION_JSON).content(request.replace("ACTIVE","ON_LEAVE"))).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ON_LEAVE"));
        mvc.perform(get("/api/departments/"+dept).header("Authorization",viewerToken)).andExpect(status().isOk()).andExpect(jsonPath("$.employeeCount").value(1));
        mvc.perform(delete("/api/employees/"+emp).header("Authorization",viewerToken)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/employees/"+emp).header("Authorization",adminToken)).andExpect(status().isNoContent());
        mvc.perform(get("/api/employees/"+emp).header("Authorization",adminToken)).andExpect(status().isNotFound());
        mvc.perform(delete("/api/departments/"+dept).header("Authorization",adminToken)).andExpect(status().isNoContent());
    }
    @Test void validationAndAccountCreation() throws Exception{
        mvc.perform(post("/api/employees").header("Authorization",adminToken).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"email\":\"invalid\"}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.email").exists());
        mvc.perform(get("/api/departments/999999").header("Authorization",adminToken)).andExpect(status().isNotFound());
        mvc.perform(post("/api/accounts").header("Authorization",adminToken).contentType(MediaType.APPLICATION_JSON)
            .content(json.writeValueAsString(Map.of("name","New Viewer","email","newviewer@example.com","password","AnotherPassword123!","role","VIEWER"))))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.role").value("VIEWER")).andExpect(jsonPath("$.password").doesNotExist());
        token("newviewer@example.com","AnotherPassword123!");
    }
}
