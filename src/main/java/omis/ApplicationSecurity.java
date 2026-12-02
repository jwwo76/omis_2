package omis;

import omis.domain.Role;
import omis.service.AccountService;
import omis.storage.Data;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class ApplicationSecurity {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService users(Data.Users data) {
        return email -> {
            var entry = data.findByEmail(AccountService.normalize(email))
                    .orElseThrow(() -> new UsernameNotFoundException("Account not found."));
            String[] roles = entry.getRole() == Role.ADMINISTRATOR
                    ? new String[]{"ADMIN"} : new String[]{"BUYER", "SELLER"};
            return User.withUsername(entry.getEmail()).password(entry.passwordHash()).roles(roles).build();
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(rules -> rules
                        .requestMatchers("/login", "/register", "/css/**", "/js/**", "/error").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/seller/**").hasRole("SELLER")
                        .requestMatchers("/catalog/**", "/orders/**").hasRole("BUYER")
                        .requestMatchers("/support/**").hasAnyRole("BUYER", "SELLER")
                        .anyRequest().authenticated())
                .formLogin(login -> login.loginPage("/login").usernameParameter("email")
                        .defaultSuccessUrl("/", true).failureUrl("/login?error"))
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }
}
