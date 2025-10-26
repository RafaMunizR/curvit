package es.seresco.paca.config;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import es.seresco.paca.authentication.AppAccount;
import es.seresco.paca.authentication.service.LoginUserDetailsService;
import es.seresco.paca.utils.AppConstantKeys;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class SecurityConfiguration {
	
	private static final Logger AUDITLOG = LoggerFactory.getLogger(AppConstantKeys.AUDIT_LOG_NAME);
	
	private LoginUserDetailsService loginUserDetailsService;


	public SecurityConfiguration(LoginUserDetailsService loginUserDetailsService) {
		this.loginUserDetailsService = loginUserDetailsService;
	}
	

    @Bean
    protected SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(cors -> cors.configure(http))
        	.csrf(csrf -> csrf.disable())
            .sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(requests -> requests
//            	.antMatchers(HttpMethod.GET, "/api/users/**").hasAuthority("SCOPE_unScopeDelKeycloak")
//            	.antMatchers(HttpMethod.GET, "/api/users/**").hasAuthority("unPermisoDeBaseDeDatos")
//            	.antMatchers(HttpMethod.GET, "/api/users/**").hasRole("Role_unRolDeLaBaseDeDatosOdelKeycloak")
           		.antMatchers("/**").permitAll()
        		.antMatchers("/public/**").permitAll()
        		.antMatchers("/api/**").permitAll()
                .antMatchers(HttpMethod.GET, "/actuator/**").permitAll()
                .antMatchers("/swagger-ui/**").permitAll()
                .antMatchers("/swagger-ui.html").permitAll()
                .antMatchers(HttpMethod.GET, "/v3/api-docs/**").permitAll()
                .antMatchers(HttpMethod.GET, "/favicon.ico").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(appAuthenticationConverter())));
        
        return http.build();
    }
    
    @Bean
    public WebMvcConfigurer corsConfigurer()
    {
       String[] allowDomains = new String[2];
       allowDomains[0] = "http://localhost:4200";
       allowDomains[1] = "http://localhost:8080";

       System.out.println("CORS configuration....");
       return new WebMvcConfigurer() {
          @Override
          public void addCorsMappings(CorsRegistry registry) {
             registry.addMapping("/**").allowedOrigins(allowDomains);
          }
       };
    }
    
    private JwtAuthenticationConverter appAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setPrincipalClaimName("name"); //El nombre completo en los tokens del Keycloak del Principado viene en el claim "name"
	    converter.setJwtGrantedAuthoritiesConverter(jwt -> findGrantedAuthorities(jwt));
        return converter;
    }


    private Collection<GrantedAuthority> findGrantedAuthorities(Jwt jwt) {
		
		// Realizamos esta validación aquí para evitar complicar más la configuración sobreescribiendo el @bean JwtDecoder.
		// El Keycloak del Principado ante un error de autenticación
		// devuelve un token válido pero que contiene "error" como preferred_username.
		String username = jwt.getClaim("preferred_username");
		if (StringUtils.isBlank(username) || "error".equalsIgnoreCase(username)) {
			AUDITLOG.error("Se ha bloqueado la petición con usuario: '{}' en el token.", username);
			throw new InvalidBearerTokenException("El token contiene \"error\" como usuario autenticado.");
		}
		
		AppAccount userAppAccount = loginUserDetailsService.getApplicationAccountDetails(username);
		if (userAppAccount == null) {
			throw new InvalidBearerTokenException("El usuario no existe en la base de datos de PACAweb.");
		}
				
		Collection<GrantedAuthority> authorities = extractAuthoritiesFromToken(jwt);
		authorities.addAll(extractAuthoritiesFromDataBase(userAppAccount));
		return authorities;
	}
    
    
    private Collection<GrantedAuthority> extractAuthoritiesFromToken(Jwt jwt) {
    	
    	// Obtenemos la authorities del usuario logueado.
		Set<GrantedAuthority> authorities = new HashSet<>();
		
		if (jwt.getClaim("realm_access") != null) {
            Map<String, List<String>> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess.containsKey("roles")) {
                authorities.addAll(realmAccess.get("roles").stream()
			                       .map(role -> new SimpleGrantedAuthority("ROLE_" + role)).collect(Collectors.toSet()));
            }
        }
        
        String scopes = null;
        if (jwt.getClaim("scope") != null) {
            scopes = jwt.getClaim("scope");
        } else if (jwt.getClaim("scp") != null) {
        	scopes = jwt.getClaim("scp");
        }
        if (StringUtils.isNotBlank(scopes)) {
	        authorities.addAll(Arrays.stream(scopes.split(" "))
	    			.map(scope -> new SimpleGrantedAuthority("SCOPE_" + scope)).collect(Collectors.toSet()));
        }
        
        return authorities;
	}
    
    
    private Collection<GrantedAuthority> extractAuthoritiesFromDataBase(AppAccount userAppAccount) {
    	Set<GrantedAuthority> authorities = new HashSet<>();
    	authorities.addAll(userAppAccount.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role)).collect(Collectors.toSet()));
    	
    	authorities.addAll(userAppAccount.getPermisos().stream()
                .map(grant -> new SimpleGrantedAuthority(/*"GRANT_" +*/ grant)).collect(Collectors.toSet()));
    	
        return authorities;
	}

}

