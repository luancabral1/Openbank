package open.bank.api.security;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/**").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/clientes/me").hasRole("CLIENTE")
                        .requestMatchers("/api/clientes/me/**").hasRole("CLIENTE")
                        .requestMatchers(HttpMethod.GET, "/api/tipos-conta").hasAnyRole("FUNCIONARIO", "ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/api/tipos-conta").hasAnyRole("FUNCIONARIO", "ADMINISTRADOR")
                        .requestMatchers("/api/relatorios/**").hasAnyRole("FUNCIONARIO", "ADMINISTRADOR")
                        .requestMatchers("/api/clientes/**").hasAnyRole("FUNCIONARIO", "ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/api/contas").hasAnyRole("FUNCIONARIO", "ADMINISTRADOR")
                        .requestMatchers(HttpMethod.PATCH, "/api/contas/*/estado").hasAnyRole("FUNCIONARIO", "ADMINISTRADOR")
                        .requestMatchers("/api/contas/**").hasAnyRole("FUNCIONARIO", "ADMINISTRADOR")
                        .requestMatchers(HttpMethod.POST, "/api/transferencias").hasAnyRole("FUNCIONARIO", "ADMINISTRADOR")
                        .anyRequest().authenticated()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) ->
                                escreverErroSeguranca(response, HttpServletResponse.SC_UNAUTHORIZED, "Autenticacao necessaria."))
                        .accessDeniedHandler((request, response, accessDeniedException) ->
                                escreverErroSeguranca(response, HttpServletResponse.SC_FORBIDDEN, "Acesso negado."))
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    private void escreverErroSeguranca(HttpServletResponse response, int status, String mensagem) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"status\":" + status + ",\"erro\":\"" + mensagem + "\"}");
    }
}
