package com.churnsight.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para documentación de la API
 * 
 * Acceder a la documentación en: http://localhost:8080/swagger-ui.html
 * 
 * @author ChurnInsight Team
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI churnsightOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("🎯 ChurnInsight API")
                        .version("1.0.0")
                        .description("""
                            ## API de Predicción de Churn para Telecomunicaciones
                            
                            **ChurnInsight** es una solución inteligente para predecir qué clientes 
                            están en riesgo de cancelar su servicio, permitiendo tomar acciones 
                            preventivas de retención.
                            
                            ### Funcionalidades:
                            - ✅ **Predicción individual**: Evalúa el riesgo de churn de un cliente
                            - ✅ **Predicción batch**: Procesa múltiples clientes desde CSV
                            - ✅ **Priorización**: Lista clientes ordenados por riesgo
                            - ✅ **Dashboard**: Métricas y estadísticas del churn
                            - ✅ **Recomendaciones**: Acciones de retención personalizadas
                            
                            ### Formato de Respuesta:
                            ```json
                            {
                              "prevision": "Va a cancelar",
                              "probabilidad": 0.81
                            }
                            ```
                            
                            ### Hackathon IBM 2024
                            Desarrollado como parte del hackathon de innovación tecnológica.
                            """)
                        .contact(new Contact()
                                .name("ChurnInsight Team")
                                .email("churnsight@hackathon.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Servidor de desarrollo")
                ));
    }
}
