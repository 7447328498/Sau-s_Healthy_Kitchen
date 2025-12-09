package com.ecom.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    @Autowired
    private AuthenticationSuccessHandler authenticationSuccessHandler;

    @Autowired
    @Lazy
    private AuthenticationFailureHandler authenticationFailureHandler;

    // CHANGED: Get remember-me key from properties file for better security
    @Value("${remember.me.key:uniqueAndSecretKey123}")
    private String rememberMeKey;

    // Password encoder
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // UserDetailsService
    @Bean
    public UserDetailsService userDetailsService() {
        return new UserDetailsServiceImpl();
    }

    // Authentication provider
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    // Security filter chain
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Admin pages require ADMIN role
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // User pages require USER or ADMIN
                .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")
                // Public pages accessible to all
                .requestMatchers(
                    "/", "/home", "/products", "/product/**", 
                    "/register", "/saveUser", "/login", "/signin",
                    "/forgot-password", "/reset-password", "/search",
                    "/user/privacy-policy", "/user/terms",
                    "/user/about", "/user/contact", "/user/feedback",
                    "/user/legal", "/user/cookie-policy",
                    "/css/**", "/js/**", "/img/**", "/images/**", 
                    "/fonts/**", "/favicon.ico"
                ).permitAll()
                .anyRequest().authenticated()
            )
            // FIXED: Single formLogin configuration (removed duplicate)
            .formLogin(form -> form
                .loginPage("/signin")                 // single login page
                .loginProcessingUrl("/login")         // POST URL
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(authenticationSuccessHandler)
                .failureHandler(authenticationFailureHandler)
                .permitAll()
            )
            // ADDED: Session management for better security
            .sessionManagement(session -> session
                .sessionFixation().migrateSession()
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
            )
            // Access denied handling
            .exceptionHandling(exception -> exception
                .accessDeniedPage("/access-denied")
            )
            // CHANGED: Remember-me now uses property value
            .rememberMe(remember -> remember
                .key(rememberMeKey)
                .tokenValiditySeconds(7 * 24 * 60 * 60)
                .userDetailsService(userDetailsService())
            )
            // CHANGED: Logout redirects to /signin and cleans up properly
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/signin?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID", "remember-me")
                .permitAll()
            );

        return http.build();
    }
}