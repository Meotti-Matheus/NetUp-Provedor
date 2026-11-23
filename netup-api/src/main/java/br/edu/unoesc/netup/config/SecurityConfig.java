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
 * Configuração de segurança da API do NetUp.
 *
 * <p>O login continua sendo feito pelo Supabase Auth no navegador. Depois do login,
 * o navegador envia o token (JWT) no cabeçalho {@code Authorization: Bearer ...}
 * e esta classe faz o Spring Security conferir a assinatura do token com a
 * chave pública do Supabase, configurada em {@code application.properties}.</p>
 *
 * <p>Rotas públicas: {@code /api/saude} e {@code /api/planos}.
 * Todas as outras exigem um token válido.</p>
 *
 * @author Grupo NetUp
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Define as regras de acesso de cada rota da API.
     *
     * @param http objeto do Spring usado para montar as regras de segurança
     * @return a cadeia de filtros de segurança pronta
     * @throws Exception se a configuração não puder ser montada
     */
    @Bean
    public SecurityFilterChain filtroDeSeguranca(HttpSecurity http) throws Exception {
        http
            // API sem sessão nem formulário: o CSRF não se aplica (o token vai no cabeçalho)
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(regras -> regras
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/saude", "/api/planos").permitAll()
                .anyRequest().authenticated())
            // Confere o token JWT do Supabase em toda requisição protegida
            .oauth2ResourceServer(servidor -> servidor.jwt(Customizer.withDefaults()));

        return http.build();
    }
}