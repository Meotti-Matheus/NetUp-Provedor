package br.edu.unoesc.netup.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuração de segurança da nossa API.
 *
 * O login continua sendo feito pelo Supabase lá no site. Depois que a pessoa entra,
 * o site manda o token dela junto em cada pedido, e aqui a gente pede pro Spring
 * conferir se esse token foi mesmo assinado pelo Supabase da NetUp.
 * Só as rotas de saúde e de planos ficam liberadas sem login.
 *
 * @author Grupo NetUp
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Define quais rotas precisam de login e quais são abertas.
     *
     * @param http objeto do Spring onde montamos as regras
     * @return as regras de segurança prontas
     * @throws Exception se der algum problema ao montar a configuração
     */
    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http
            // como o token vai no cabeçalho e não usamos sessão, o csrf não faz sentido aqui
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(regras -> regras
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/saude", "/api/planos").permitAll()
                .anyRequest().authenticated())
            // aqui é onde o token do supabase é conferido em todo pedido protegido
            .oauth2ResourceServer(servidor -> servidor.jwt(Customizer.withDefaults()));

        return http.build();
    }
}
