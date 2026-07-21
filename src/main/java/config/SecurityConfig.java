package config;

import service.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtUtil jwtUtil;
    public SecurityConfig(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth/**",
                                "/index.html",
                                "/dashboard.html",
                                "/",
                                "/static/**",
                                "/favicon.ico"
                        ).permitAll()
                        .requestMatchers("/api/admin/users/**").hasRole("ADMIN")
                        .requestMatchers("/upload").hasAnyRole("ADMIN", "EMPLOYEE") // Dosya yükleme
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/coordinates").hasAnyRole("ADMIN", "EMPLOYEE") // Harita verileri
                        .requestMatchers("/api/koordinatlar", "/api/rotalar").authenticated()
                        .requestMatchers("/api/settings/cost").authenticated() // Fiyatı herkes okuyabilir (hesaplama için)
                        .requestMatchers(HttpMethod.POST, "/api/settings/cost").hasRole("ADMIN") // Fiyatı sadece ADMIN güncelleyebilir
                        .requestMatchers("/api/settings/cost", "/api/settings/coupons/validate").authenticated() // Kullanıcılar kupon doğrulayabilir
                        .anyRequest().authenticated()
                );
        http.addFilterBefore(new JwtFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}