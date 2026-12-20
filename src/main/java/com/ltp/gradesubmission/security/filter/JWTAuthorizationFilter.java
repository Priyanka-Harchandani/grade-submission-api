package com.ltp.gradesubmission.security.filter;

import java.io.IOException;
import java.util.Arrays;
import com.ltp.gradesubmission.security.SecurityConstants;
import lombok.AllArgsConstructor;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

@AllArgsConstructor
public class JWTAuthorizationFilter extends OncePerRequestFilter {

    private SecurityConstants securityConstants;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
                // Authorization : Bearer JWT
        String header = request.getHeader(SecurityConstants.AUTHORIZATION);

        // when a user do /user/register, the code for authenticating the token should not execute 
        // The register method should be publicly available to anybody.
        if(header == null || !header.startsWith(SecurityConstants.BEARER)){
            filterChain.doFilter(request, response);
            return; // so that control does not come again after executing the operation - /user/register
        }

        String token = header.replace(SecurityConstants.BEARER, "");
        // SPECIFY SAME ALGO
        String user = JWT.require(Algorithm.HMAC512(securityConstants.getSecretKey()))      //RETURNS VERIFICATION BUILDER
            .build()
            .verify(token) // verify the token in question
            .getSubject();   // gives the subject (from payload) if verifies successfully 
            // subject is the username (Eg. "sub": "Rayan Slim")
        
        // payload only contains subject (username) and exp (expiry date) and not any sensitive info like password
        // Authentication authentication = new UsernamePasswordAuthenticationToken(user, null);
        
        // This is pathway no. 3
        // 2 argument constructor cannot be used because it will set authenticated flag as false 
        // Hence control goes to Authentication Manager to authenticate the request
        // in pathway no. 2, we have already done that and can lead to exceptions like null pointer exception
        // using 3 arg constructor - principal, credentials and authorities 
        // Can pass 3rd as empty list as There isn't any authority data in the JWT token that would give one user more authority 
        // to perform certain operations over another user.
        // this constructor will set authenticated as true
        Authentication authentication = new UsernamePasswordAuthenticationToken(user, null, Arrays.asList());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        filterChain.doFilter(request, response);
        // from the above code, it will go to next filter in the filter chain... 
        // but since this is the last filter, it's just going to end up performing the operation that they requested (GET/POST...) 
    }
    
} 
