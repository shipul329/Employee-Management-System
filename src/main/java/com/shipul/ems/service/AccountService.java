package com.shipul.ems.service;
import com.shipul.ems.dto.*;
import com.shipul.ems.exception.*;
import com.shipul.ems.model.User;
import com.shipul.ems.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.nio.charset.StandardCharsets;

@Service
@Transactional
public class AccountService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public AccountService(UserRepository users,PasswordEncoder encoder){this.users=users;this.encoder=encoder;}
    @Transactional(readOnly=true)
    public AccountResponse get(String email){return response(users.findByEmailIgnoreCase(email).orElseThrow(()->new ResourceNotFoundException("Account not found.")));}
    @Transactional(readOnly=true)
    public List<AccountResponse> list(){return users.findAll().stream().map(this::response).toList();}
    public AccountResponse create(AccountRequest r){
        String email=r.email().trim().toLowerCase(Locale.ROOT);
        if(r.password().getBytes(StandardCharsets.UTF_8).length>72)throw new IllegalArgumentException("Password must contain at most 72 UTF-8 bytes.");
        if(users.findByEmailIgnoreCase(email).isPresent())throw new ConflictException("Account email already exists.");
        User u=new User();u.setName(r.name().trim());u.setEmail(email);u.setPassword(encoder.encode(r.password()));u.setRole(r.role());
        return response(users.save(u));
    }
    private AccountResponse response(User u){return new AccountResponse(u.getId(),u.getName(),u.getEmail(),u.getRole());}
}
