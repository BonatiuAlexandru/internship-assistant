package ro.bonatiu.internship.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// CORS: browserul blochează implicit cererile de pe alt "origin" (ex: site-ul React pe portul 5173
// către serverul de pe 8080). Aici îi spunem serverului că acceptă cererile de la site/telefon.
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE");
    }
}
