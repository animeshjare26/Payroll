package com.animesh.JobPortal.security.jwt;


import com.animesh.JobPortal.enums.TokenType;
import com.animesh.JobPortal.security.service.UserDetailsImpl;
import com.animesh.JobPortal.security.service.UserDetailsServiceImpl;
import com.animesh.JobPortal.service.impl.TokenBlacklistService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.Map;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private HandlerExceptionResolver handlerExceptionResolver;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private TokenBlacklistService tokenBlacklistService;


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {


        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")){
            filterChain.doFilter(request,response);
            return;
        }

        try {

            String token = authHeader.substring(7);

            // 🔥 ADD THIS BLOCK — Blacklist Check
            if (tokenBlacklistService.isTokenBlacklisted(token)) {
                // token is blacklisted → do NOT authenticate user
                filterChain.doFilter(request, response);
                return;
            }
            // Validate access token (signature + expiry)
            if (!jwtUtils.validateAccessToken(token)) {
                // invalid/expired token — do not stop chain here; let Spring's entry point handle unauthorized responses
                filterChain.doFilter(request, response);
                return;
            }
            String email = jwtUtils.extractEmailFromAccessToken(token);

            UserDetailsImpl userDetails = (UserDetailsImpl) this.userDetailsService.loadUserByUsername(email);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());

            SecurityContextHolder.getContext().setAuthentication(authentication);
            request.setAttribute("userId",userDetails.getId());
            filterChain.doFilter(request,response);
        }catch (Exception e){
            handlerExceptionResolver.resolveException(request,response,null,e);
        }
    }
}
