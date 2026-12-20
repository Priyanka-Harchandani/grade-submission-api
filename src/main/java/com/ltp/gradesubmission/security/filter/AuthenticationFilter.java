package com.ltp.gradesubmission.security.filter;
import com.ltp.gradesubmission.security.SecurityConstants;
import java.io.IOException;
import java.util.Date;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ltp.gradesubmission.entity.User;
import com.ltp.gradesubmission.security.manager.CustomAuthenticationManager;
import lombok.AllArgsConstructor;
 
// when a user do /user/register, then all these methods gets skipped as nothing will be called here
@AllArgsConstructor
public class AuthenticationFilter extends UsernamePasswordAuthenticationFilter{

    private CustomAuthenticationManager customAuthenticationManager;
    private SecurityConstants securityConstants;
    // this method will invoke first
    // that's why after doFilter control goes to filterTwo and below methods gets skipped
    // @Override
    // public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
    //         throws IOException, ServletException {
    //     chain.doFilter(request, response);
    // }

    // By default, Spring Security uses "/login" as the login endpoint when 
    // you're using form login or the default UsernamePasswordAuthenticationFilter

    // after changing the same from config, "/authenticate" is the new path
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        
        // request.getInputStream() //This will retrieve the body of the request as binary data
        // ObjectMapper - a class from the Jackson library.
        // Its job is:
        // JSON → Java Object
        // Java Object → JSON
        // readValue() - Read the JSON from the request body and convert it into a User object.

        try{

            // An exception is thrown if the JSON is malformed or cannot be deserialized.
            // for eg someone entered passworddd instead og password in payload
            User user = new ObjectMapper().readValue(request.getInputStream(), User.class);
            // also payload should match the pojo class' variables and if they are not same 
            // then instead of throwing exception, the unmatched fields are simply left unset
            // here it will throw 403 status code 

            // send authentication object
            Authentication authentication = new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword());
            return customAuthenticationManager.authenticate(authentication);

        } catch(IOException e){
            throw new RuntimeException();
        }
        
        
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response, FilterChain chain,
            Authentication authResult) throws IOException, ServletException {
        System.out.println("Wohoo!! Auth worked");
        
        // since response payload will contain subject and expiry date (2 hours from current time)
        String token = JWT.create()
                .withSubject(authResult.getName())
                .withExpiresAt(new Date(System.currentTimeMillis() + SecurityConstants.TOKEN_EXPIRATION))
                .sign(Algorithm.HMAC512(securityConstants.getSecretKey()));

        response.addHeader(SecurityConstants.AUTHORIZATION, SecurityConstants.BEARER + token);
    }

    // Basic Auth => Authorization : Basic Username:Password
    // Token based => Authorization : Bearer JWT

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException failed) throws IOException, ServletException {
        
        System.out.println("Bohoo!! Auth didn't worked");

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write(failed.getMessage());    // the message saved in authenticate() method in custom AM on throwing exception
        response.getWriter().flush();

    }
}
