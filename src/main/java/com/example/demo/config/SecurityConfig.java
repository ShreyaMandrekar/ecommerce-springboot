package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable()).
				authorizeHttpRequests(auth -> auth
						.requestMatchers("/",  "/home","/login", "/register", "/adduser", "/css/**", "/js/**", "/images/**", "/uploads/**", 
								"/forgot-password","/reset-password","/product/**","/category/**","/categories").permitAll()
						.requestMatchers("/admin/dashboard").hasRole("ADMIN")
						.requestMatchers("/admin/**").hasRole("ADMIN")
						.requestMatchers("/user").hasRole("USER")
						.requestMatchers("/user/**").hasRole("USER")
						.anyRequest().authenticated())
				.formLogin(login -> login.loginPage("/login").loginProcessingUrl("/login")
						.successHandler(customSuccessHandler()).failureUrl("/login?error=true").permitAll())
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout=true"))
		         .exceptionHandling(exception -> exception.accessDeniedPage("/error/403"))
		         .rememberMe(remember -> remember
		                 .key("${REMEMBER_ME_KEY}")  
		                 .tokenValiditySeconds(7 * 24 * 60 * 60) // 7 days
		             );

		return http.build();

	}

	@Bean
	public BCryptPasswordEncoder bCryptPasswordEncoder() {
		return new BCryptPasswordEncoder();

	}
	
	@Bean
    public AuthenticationSuccessHandler customSuccessHandler() {
        return new CustomAuthenticationSuccessHandler();
    }
}
