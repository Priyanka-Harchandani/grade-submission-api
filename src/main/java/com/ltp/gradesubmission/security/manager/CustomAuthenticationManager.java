package com.ltp.gradesubmission.security.manager;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import com.ltp.gradesubmission.entity.User;
import com.ltp.gradesubmission.service.UserService;
 
import lombok.AllArgsConstructor;

@Component   // to create a bean and inject into auth filter and save the auth object on successful authentication
@AllArgsConstructor
public class CustomAuthenticationManager implements AuthenticationManager{

    private BCryptPasswordEncoder bCryptPasswordEncoder;
    private UserService userServiceImpl;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        // use the username entered by the user from auth object so that we can use the stored password for comparison
        // if not present then unwrap function will handle the scenario
        // from unwrap, it will not go to Application Enception Handler because the exception happened in filter and request has not reached to DS till now
        // Instead it will go to Exception Handler Filter and throw 400 Bad Request which is incorrect
        // It should throw 404 not found because the details are not present in DB for the entered username
        User user = userServiceImpl.getUser(authentication.getName());  
        
        // authentication.getCredentials().toString() - plain text password entered by user
        // user.getPassword() - Password stored in DB
        // matches() - get the salt and algorithm from the stored password and used to encode the plain text pass
        // now compare both the hash pass 

        if(!bCryptPasswordEncoder.matches(authentication.getCredentials().toString(),user.getPassword())){
            // in case of NO match, unsuccessful auth method gets invoked
            throw new BadCredentialsException("You provided an incorrect password.");
        }

        // on getting a match, returning the correct credentials so that successful auth method gets invoked
        return new UsernamePasswordAuthenticationToken(authentication.getName(), user.getPassword()); 
        // since user.getPassword() is in the hashed version, so sending back tha hashed version

    }
    
}
