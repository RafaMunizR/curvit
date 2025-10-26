package es.seresco.paca.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.OAuthFlow;
import io.swagger.v3.oas.annotations.security.OAuthFlows;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@OpenAPIDefinition( 
	info = @Info(title = "Documentación PACAweb",
				description = "Documentación de la API - REST",
				version = "${build.version}"
				),
	security = @SecurityRequirement(name = "KeycloakPrincipado")
)
@SecurityScheme(
	name = "KeycloakPrincipado",

		//Opcion1 -- descomentar según preferencias.
//			type = SecuritySchemeType.OPENIDCONNECT,
//			openIdConnectUrl = "${springdoc.openIdConnect.configUrl}"
		
		//Opcion2 -- descomentar según preferencias.
			type = SecuritySchemeType.OAUTH2,
			flows = @OAuthFlows(
						authorizationCode = @OAuthFlow(
												authorizationUrl = "${springdoc.oAuthFlow.authorizationUrl}",
												tokenUrl = "${springdoc.oAuthFlow.tokenUrl}"
											)
					)
)
public class SwaggerConfiguration {

}
