package com.shipul.ems.security;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.Customizer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {
    @Bean public SecurityFilterChain filterChain(HttpSecurity http,JwtUtil jwt,UserDetailsService details) throws Exception {
        return http.csrf(c->c.disable()).cors(Customizer.withDefaults())
            .sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e->e.authenticationEntryPoint((req,res,ex)->{
                res.setStatus(401);res.setContentType("application/json");res.getWriter().write("{\"message\":\"Please sign in again.\"}");
            }).accessDeniedHandler((req,res,ex)->{
                res.setStatus(403);res.setContentType("application/json");res.getWriter().write("{\"message\":\"You do not have permission for this action.\"}");
            }))
            .authorizeHttpRequests(a->a
                .requestMatchers(HttpMethod.OPTIONS,"/**").permitAll()
                .requestMatchers(HttpMethod.POST,"/api/auth/login","/api/auth/authenticate").permitAll()
                .requestMatchers("/test","/error","/swagger-ui/**","/swagger-ui.html","/v3/api-docs/**").permitAll()
                .requestMatchers("/api/accounts/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,"/api/employees/**","/api/departments/**","/api/auth/me").hasAnyRole("ADMIN","VIEWER")
                .requestMatchers("/api/employees/**","/api/departments/**").hasRole("ADMIN")
                .anyRequest().denyAll())
            .addFilterBefore(new JwtAuthenticationFilter(jwt,details), UsernamePasswordAuthenticationFilter.class).build();
    }
    @Bean public AuthenticationManager authenticationManager(AuthenticationConfiguration config)throws Exception{return config.getAuthenticationManager();}
    @Bean public PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
}
