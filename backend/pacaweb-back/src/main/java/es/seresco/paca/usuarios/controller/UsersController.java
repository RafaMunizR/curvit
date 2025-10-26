package es.seresco.paca.usuarios.controller;

import javax.annotation.security.RolesAllowed;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.seresco.core.controller.AbstractBaseController;
import es.seresco.curvit.dto.perfil.PersonaDto;
import es.seresco.paca.authentication.AppAccount;
import es.seresco.paca.utils.AuthenticationUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@Tag(name = "users")
@RestController
@Slf4j
@RequestMapping(value = AbstractBaseController.API_BASE + "/users")
public class UsersController extends AbstractBaseController {
	

//	@PreAuthorize("hasAuthority('GESTION_USUARIOS_RW') and hasAuthority('GESTION_VET_RW') and hasRole('ADMIN')")
	@RolesAllowed("ADMIN")
	@Operation(summary = "Usuario logueado", description = "Obtiene información sobre el usuario logueado.")
	@GetMapping(path="/me")
	public ResponseEntity<PersonaDto> me(){
		
		AuthenticationUtils.getAuthentication().getAuthorities().forEach(authority -> log.info(authority.toString()));
		
		AppAccount pacaUserDetails = AuthenticationUtils.getDatosUsuarioPaca();
		
		return new ResponseEntity<>(pacaUserDetails.getUsuarioLogueado(), HttpStatus.OK) ;
	}

	
}

