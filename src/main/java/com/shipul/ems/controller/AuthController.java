package com.shipul.ems.controller;
import com.shipul.ems.dto.*;
import com.shipul.ems.security.JwtUtil;
import com.shipul.ems.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.Locale;

@RestController @RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationManager manager;
    private final JwtUtil jwt;
    private final AccountService accounts;
    public AuthController(AuthenticationManager manager,JwtUtil jwt,AccountService accounts){this.manager=manager;this.jwt=jwt;this.accounts=accounts;}
    @PostMapping({"/login","/authenticate"})
    public AuthResponse login(@Valid @RequestBody AuthRequest r){
        Authentication auth=manager.authenticate(new UsernamePasswordAuthenticationToken(r.email().trim().toLowerCase(Locale.ROOT), r.password()));
        UserDetails user=(UserDetails)auth.getPrincipal();
        return new AuthResponse(jwt.generateToken(user),accounts.get(user.getUsername()));
    }
    @GetMapping("/me") public AccountResponse me(Authentication auth){return accounts.get(auth.getName());}
}
