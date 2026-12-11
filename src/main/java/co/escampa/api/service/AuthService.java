package co.escampa.api.service;

import co.escampa.api.dto.LoginRequest;
import co.escampa.api.dto.RegistroRequest;
import co.escampa.api.dto.TokenResponse;
import co.escampa.api.exception.CredencialesInvalidasException;
import co.escampa.api.exception.ReglaDeNegocioException;
import co.escampa.api.model.Usuario;
import co.escampa.api.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    /**
     * Crea la cuenta y devuelve un token, para que el usuario quede con la sesión iniciada.
     */
    @Transactional
    public TokenResponse registrar(RegistroRequest request) {
        String email = normalizarEmail(request.email());
        if (usuarioRepository.existsByEmail(email)) {
            throw new ReglaDeNegocioException("email", "Ya existe una cuenta con ese correo");
        }

        Usuario usuario = new Usuario(request.nombre().strip(), email, passwordEncoder.encode(request.clave()));
        return tokenService.generar(usuarioRepository.save(usuario));
    }

    @Transactional(readOnly = true)
    public TokenResponse iniciarSesion(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(request.email()))
                .filter(encontrado -> passwordEncoder.matches(request.clave(), encontrado.getClaveHash()))
                .orElseThrow(CredencialesInvalidasException::new);
        return tokenService.generar(usuario);
    }

    // Jonathan@Ejemplo.com y jonathan@ejemplo.com son la misma cuenta
    private String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
