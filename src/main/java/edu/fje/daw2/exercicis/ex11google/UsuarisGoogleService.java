package edu.fje.daw2.exercicis.ex11google;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * S'executa quan Google ja ha identificat l'usuari i decideix si el deixem entrar.
 * Com que demanem el permís "openid", ha de ser un OidcUserService:
 * Spring ignoraria un OAuth2UserService i el control del domini no s'aplicaria.
 *
 * @version 3.0 - 29/12/2026
 * @author sergi.grau@fje.edu
 */
@Service
public class UsuarisGoogleService extends OidcUserService {

    private final UsuariGoogleRepository usuaris;
    private final String domini;

    public UsuarisGoogleService(UsuariGoogleRepository usuaris, @Value("${app.google.domini}") String domini) {
        this.usuaris = usuaris;
        this.domini = domini;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest peticio) {
        return comprovarIDesar(super.loadUser(peticio));
    }

    OidcUser comprovarIDesar(OidcUser usuari) {
        // "hd" és el domini de Google Workspace que certifica Google; els comptes personals no en tenen
        if (!domini.isBlank() && !domini.equalsIgnoreCase(usuari.getClaimAsString("hd"))) {
            throw new OAuth2AuthenticationException(new OAuth2Error("domini_no_autoritzat"),
                    "Només s'accepten comptes del domini " + domini);
        }
        usuaris.save(new UsuariGoogle(usuari.getSubject(), usuari.getEmail(), usuari.getFullName(), Instant.now()));
        return usuari;
    }
}
