package mk.ukim.finki.wp.lab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {
    private final PasswordEncoder passwordEncoder;

    public WebSecurityConfig(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        "/h2/**", "/servlet/**"
                ))
                .headers(headers -> headers
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
                )
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(
                                "/", "/login", "/error",
                                "/access-denied", "/css/**"
                        ).permitAll()
                        .requestMatchers("/workshops").permitAll()
                        .requestMatchers(
                                "/workshops/workshop-form",
                                "/workshops/add",
                                "/workshops/workshop-form/{id}",
                                "/workshops/edit/{id}"
                        ).hasAnyRole("ADMIN", "INSTRUCTOR")
                        .requestMatchers(
                                HttpMethod.POST, "/workshops/delete/{id}"
                        ).hasRole("ADMIN")
                        .requestMatchers("/h2/**", "/servlet/**")
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.POST, "/registration/**"
                        ).hasRole("USER")
                        .requestMatchers("/my-registrations/**")
                        .hasRole("USER")
                        .requestMatchers("/my-workshops/**")
                        .hasRole("INSTRUCTOR")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll()
                        .failureUrl("/login?error")
                        .successHandler((request, response, authentication) -> {
                            boolean isInstructor = authentication.getAuthorities().stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"));
                            response.sendRedirect(isInstructor ? "/my-workshops" : "/workshops");
                        })
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .clearAuthentication(true)
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessUrl("/login?logout")
                )
                .exceptionHandling(exceptions -> exceptions
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails john = User.builder()
                .username("john.defoe")
                .password(this.passwordEncoder.encode("jd"))
                .roles("INSTRUCTOR")
                .build();
        UserDetails alex = User.builder()
                .username("alex.baena")
                .password(this.passwordEncoder.encode("ab"))
                .roles("INSTRUCTOR")
                .build();
        UserDetails diego = User.builder()
                .username("diego.maradona")
                .password(this.passwordEncoder.encode("dm"))
                .roles("INSTRUCTOR")
                .build();
        UserDetails admin = User.builder()
                .username("admin")
                .password(this.passwordEncoder.encode("admin"))
                .roles("ADMIN")
                .build();
        UserDetails user1 = User.builder()
                .username("user1")
                .password(this.passwordEncoder.encode("user1"))
                .roles("USER")
                .build();
        UserDetails user2 = User.builder()
                .username("user2")
                .password(this.passwordEncoder.encode("user2"))
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(john, alex, diego, admin, user1, user2);
    }
}

