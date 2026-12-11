package co.escampa.api.service;

import co.escampa.api.dto.TokenResponse;
import co.escampa.api.dto.UsuarioResponse;
import co.escampa.api.model.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/**
 * Crea los tokens JWT. El "subject" del token es el id del usuario:
 * así TaskController sabe de quién son las tareas sin consultar la base.
 */
@Service
public class TokenService {

    public static final String EMISOR = "escampa-api";

    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    private final Duration duracion;

    public TokenService(JwtEncoder jwtEncoder, Clock clock,
                        @Value("${app.jwt.duracion}") Duration duracion) {
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.duracion = duracion;
    }

    public TokenResponse generar(Usuario usuario) {
        Instant ahora = clock.instant();
        Instant expiraEn = ahora.plus(duracion);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISOR)
                .issuedAt(ahora)
                .expiresAt(expiraEn)
                .subject(String.valueOf(usuario.getId()))
                .claim("nombre", usuario.getNombre())
                .build();
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(encabezado, claims)).getTokenValue();
        return new TokenResponse(token, expiraEn, UsuarioResponse.desde(usuario));
    }
}
