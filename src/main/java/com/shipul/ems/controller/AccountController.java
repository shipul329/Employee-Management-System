package com.shipul.ems.controller;
import com.shipul.ems.dto.*;
import com.shipul.ems.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService service;
    public AccountController(AccountService service){this.service=service;}
    @GetMapping public List<AccountResponse> list(){return service.list();}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public AccountResponse create(@Valid @RequestBody AccountRequest r){return service.create(r);}
}
