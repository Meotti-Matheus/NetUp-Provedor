package br.edu.unoesc.netup.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Configuração do CORS.
 *
 * O navegador só deixa uma página chamar uma API que está em outro endereço se a
 * API deixar. Então aqui liberamos só o nosso site na Vercel e o Live Server que a
 * gente usa pra testar no pc. A lista fica na propriedade netup.cors.origens.
 *
 * @author Grupo NetUp
 */
@Configuration
public class CorsConfig {

    /**
     * Cria a regra de CORS pras rotas que começam com /api/.
     *
     * @param origens endereços dos sites que podem chamar a API, separados por vírgula
     * @return a configuração que o Spring Security vai usar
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
