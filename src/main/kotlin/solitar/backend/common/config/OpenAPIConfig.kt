package solitar.backend.common.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import org.springframework.boot.info.BuildProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration(proxyBeanMethods = false)
class OpenAPIConfig {

    @Bean
    fun openApi(buildProperties: BuildProperties): OpenAPI =
        OpenAPI()
            .info(
                Info().title("Solitar API").version(buildProperties.version),
            )
}
