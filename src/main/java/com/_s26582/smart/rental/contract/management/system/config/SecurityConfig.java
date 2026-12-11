package com._s26582.smart.rental.contract.management.system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;

/**
 * LOGIN AND SECURITY (Spring Security with sessions)
 *
 *  - Public pages (no login needed): the home page (a welcome page for visitors), login, register, CSS/JS.
 *  - Every other page needs login. A visitor who opens one is sent to /login,
 *    and after logging in goes back to the page they wanted.
 *  - After login, Spring Security remembers the user in the HTTP SESSION.
 *    The session lasts until the user clicks "Log out" (see application.yaml: 365 days).
 *  - Passwords are saved as BCrypt hashes (never as plain text).
 *  - CSRF protection is ON: every form has a hidden security token (th:action adds it).
 *  - Each landlord sees only their own data (see CurrentUser and the services).
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // Create the CSRF token at the start of each request
        // (otherwise big pages can fail with "Cannot create a session after the response has been committed").
        CsrfTokenRequestAttributeHandler csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null);

        // Remember the page the visitor wanted, to go back to it after login
        // (without adding "?continue" to the link).
        HttpSessionRequestCache requestCache = new HttpSessionRequestCache();
        requestCache.setMatchingRequestParameterName(null);

        http
            // ----- Which pages need login -----
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/icons/**", "/error").permitAll()
                .anyRequest().authenticated())

            // ----- Our own login page (templates/login.html) -----
            .formLogin(form -> form
                .loginPage("/login")               // GET: show the page.  POST: Spring Security checks the password
                .defaultSuccessUrl("/", false)     // after login: the page they wanted, or the home page
                .failureUrl("/login?error")        // wrong username or password
                .permitAll())

            // ----- Log out: ends the session -----
            .logout(logout -> logout
                .logoutUrl("/logout")              // POST /logout (a form with a button, protected by CSRF)
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID"))

            .requestCache(cache -> cache.requestCache(requestCache))
            .csrf(csrf -> csrf.csrfTokenRequestHandler(csrfHandler));

        return http.build();
    }

    /** BCrypt: turns a password into a hash that cannot be turned back into the password. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
