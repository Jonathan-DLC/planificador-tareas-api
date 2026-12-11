package co.escampa.api.service;

import co.escampa.api.dto.LoginRequest;
import co.escampa.api.dto.RegistroRequest;
import co.escampa.api.dto.TokenResponse;
import co.escampa.api.dto.UsuarioResponse;
import co.escampa.api.exception.CredencialesInvalidasException;
import co.escampa.api.exception.ReglaDeNegocioException;
import co.escampa.api.model.Usuario;
import co.escampa.api.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private UsuarioRepository usuarioRepository;
    private TokenService tokenService;
    private AuthService authService;

    @BeforeEach
    void preparar() {
        usuarioRepository = mock(UsuarioRepository.class);
        tokenService = mock(TokenService.class);
        when(tokenService.generar(any(Usuario.class))).thenAnswer(invocacion -> {
            Usuario usuario = invocacion.getArgument(0);
            return new TokenResponse("token", Instant.now(), UsuarioResponse.desde(usuario));
        });
        authService = new AuthService(usuarioRepository, passwordEncoder, tokenService);
    }

    @Test
    void registrarGuardaElCorreoEnMinusculasYLaClaveComoHash() {
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        authService.registrar(new RegistroRequest(" Jonathan ", " Jonathan@Ejemplo.com ", "unaClaveSegura123"));

        ArgumentCaptor<Usuario> guardado = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(guardado.capture());
        assertThat(guardado.getValue().getNombre()).isEqualTo("Jonathan");
        assertThat(guardado.getValue().getEmail()).isEqualTo("jonathan@ejemplo.com");
        assertThat(guardado.getValue().getClaveHash()).isNotEqualTo("unaClaveSegura123");
        assertThat(passwordEncoder.matches("unaClaveSegura123", guardado.getValue().getClaveHash())).isTrue();
    }

    @Test
    void noRegistraUnCorreoQueYaTieneCuenta() {
        when(usuarioRepository.existsByEmail("jonathan@ejemplo.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrar(
                new RegistroRequest("Jonathan", "jonathan@ejemplo.com", "unaClaveSegura123")))
                .isInstanceOf(ReglaDeNegocioException.class)
                .hasMessage("Ya existe una cuenta con ese correo");
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void iniciaSesionConLaClaveCorrecta() {
        Usuario usuario = new Usuario("Jonathan", "jonathan@ejemplo.com", passwordEncoder.encode("unaClaveSegura123"));
        when(usuarioRepository.findByEmail("jonathan@ejemplo.com")).thenReturn(Optional.of(usuario));

        TokenResponse respuesta = authService.iniciarSesion(new LoginRequest("JONATHAN@ejemplo.com", "unaClaveSegura123"));

        assertThat(respuesta.usuario().nombre()).isEqualTo("Jonathan");
    }

    @Test
    void unaClaveIncorrectaYUnCorreoSinCuentaDanElMismoError() {
        Usuario usuario = new Usuario("Jonathan", "jonathan@ejemplo.com", passwordEncoder.encode("unaClaveSegura123"));
        when(usuarioRepository.findByEmail("jonathan@ejemplo.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.findByEmail("nadie@ejemplo.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.iniciarSesion(new LoginRequest("jonathan@ejemplo.com", "otraClave")))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("Correo o contraseña incorrectos");
        assertThatThrownBy(() -> authService.iniciarSesion(new LoginRequest("nadie@ejemplo.com", "otraClave")))
                .isInstanceOf(CredencialesInvalidasException.class)
                .hasMessage("Correo o contraseña incorrectos");
    }
}
