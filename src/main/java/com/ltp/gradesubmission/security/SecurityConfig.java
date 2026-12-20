package com.ltp.gradesubmission.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import com.ltp.gradesubmission.security.filter.AuthenticationFilter;
import com.ltp.gradesubmission.security.filter.ExceptionHandlerFilter;
import com.ltp.gradesubmission.security.filter.JWTAuthorizationFilter;
import com.ltp.gradesubmission.security.manager.CustomAuthenticationManager;
import lombok.AllArgsConstructor;
import org.springframework.security.config.http.SessionCreationPolicy;

@Configuration
@AllArgsConstructor
public class SecurityConfig {

    CustomAuthenticationManager customAuthenticationManager;
    SecurityConstants securityConstants;
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        AuthenticationFilter authenticationFilter = new AuthenticationFilter(customAuthenticationManager, securityConstants);
        authenticationFilter.setFilterProcessesUrl("/authenticate");

        // http        
        //     .headers().frameOptions().disable() // New Line: the h2 console runs on a "frame". By default, Spring Security prevents rendering within an iframe. This line disables its prevention.
        //     .and()
        //     .csrf().disable()
        //     .authorizeRequests()
        //     .antMatchers("/h2/**").permitAll() // New Line: allows us to access the h2 console without the need to authenticate. ' ** '  instead of ' * ' because multiple path levels will follow /h2.
        //     .antMatchers(HttpMethod.POST, SecurityConstants.REGISTER_PATH).permitAll()   // any request made on this path will not require authentication
        //     .anyRequest().authenticated()              // any request other than above all will require authentication
        //     .and()
        //     //.addFilterBefore(new FilterOne(), AuthenticationFilter.class)  // redirecting to go to AuthenticationFilter.class
        //     .addFilterBefore(new ExceptionHandlerFilter(), AuthenticationFilter.class)
        //     .addFilter(authenticationFilter)
        //     //.addFilterAfter(new FilterTwo(), AuthenticationFilter.class)
        //     .addFilterAfter(new JWTAuthorizationFilter(), AuthenticationFilter.class)
        //     .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        http 
            .headers(headers -> headers.frameOptions().disable())
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authorize -> authorize  
            .antMatchers("/h2/**").permitAll()
            .antMatchers(HttpMethod.POST, SecurityConstants.REGISTER_PATH).permitAll()
            .anyRequest().authenticated())
            .addFilterBefore(new ExceptionHandlerFilter(), AuthenticationFilter.class)
            .addFilter(authenticationFilter)
            .addFilterAfter(new JWTAuthorizationFilter(securityConstants), AuthenticationFilter.class)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)); 
        return http.build();
    }
    
}