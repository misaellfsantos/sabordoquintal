
package com.br.sabordoquintal.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminAuthInterceptor adminAuthInterceptor;

    public WebConfig(AdminAuthInterceptor adminAuthInterceptor) {
        this.adminAuthInterceptor = adminAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(adminAuthInterceptor)

                // Protege o painel e todas as páginas administrativas
                .addPathPatterns(
                        "/admin",
                        "/admin/**"
                )

                // Permite abrir a tela de login sem estar autenticado
                .excludePathPatterns(
                        "/admin/login",
                        "/admin/login/**"
                );
    }
}
