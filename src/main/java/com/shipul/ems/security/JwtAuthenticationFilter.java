package com.shipul.ems.security;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtUtil jwt;
    private final UserDetailsService details;
    public JwtAuthenticationFilter(JwtUtil jwt,UserDetailsService details){this.jwt=jwt;this.details=details;}
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException {
        String header=request.getHeader("Authorization");
        if(header!=null&&header.startsWith("Bearer ")&&SecurityContextHolder.getContext().getAuthentication()==null){
            try{
                String subject=jwt.extractUsername(header.substring(7));
                UserDetails user=details.loadUserByUsername(subject);
                if(user.isEnabled()&&user.isAccountNonLocked()&&user.isAccountNonExpired()&&user.isCredentialsNonExpired()){
                    SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(user,null,user.getAuthorities()));
                }
            }catch(JwtException|IllegalArgumentException|UsernameNotFoundException e){SecurityContextHolder.clearContext();}
        }
        chain.doFilter(request,response);
    }
}
