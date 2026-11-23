package br.edu.unoesc.netup.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configuração de CORS (Cross-Origin Resource Sharing).
 *
 * <p>O navegador só deixa uma página chamar uma API de outro endereço se a API
 * autorizar. Aqui são autorizados apenas o site do NetUp na Vercel e o
 * Live Server usado no desenvolvimento, definidos na propriedade
 * {@code netup.cors.origens}.</p>
 *
 * @author Grupo NetUp
 */
@Configuration
public class CorsConfig {

    /**
     * Cria a regra de CORS aplicada a todas as rotas que começam com {@code /api/}.
     *
     * @param origens endereços dos sites autorizados, separados por vírgula
     * @return a configuração de CORS usada pelo Spring Security
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${netup.cors.origens}") List<String> origens) {
        CorsConfiguration regra = new CorsConfiguration();
        regra.setAllowedOrigins(origens);
        regra.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        regra.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        regra.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/api/**", regra);
        return fonte;
    }
}