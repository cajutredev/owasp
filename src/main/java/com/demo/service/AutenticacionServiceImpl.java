package com.demo.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.demo.entity.Usuario;
import com.demo.entity.IntentoAutenticacion;
import com.demo.repository.IntentoAutenticacionRepository;
import com.demo.repository.UsuarioRepository;
import com.demo.repository.UsuarioRepositoryData;
import com.demo.security.JakartaPasswordHasher;
import com.demo.security.PasswordHasherSha256;
import com.demo.security.ValidAuthenticationInput;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;

@ApplicationScoped
@Named("AutenticacionService")
public class AutenticacionServiceImpl implements AutenticacionService {

    private static final Logger LOGGER = LogManager.getLogger(AutenticacionServiceImpl.class);
    private static final int ALERT_THRESHOLD = 5;

    @Inject
    private UsuarioRepository usuarioRepository;
    @Inject
    private UsuarioRepositoryData usuarioRepositoryData;
    @Inject
    private JakartaPasswordHasher jakartaPasswordHasher;
    @Inject
    private IntentoAutenticacionRepository intentoAutenticacionRepository;
    @Inject 
    private EmailService emailService;

    // TODO Metodo correcto de autenticacion
    @Override
    @ValidAuthenticationInput 
    @Transactional 
    public Usuario autenticar(String email, String password) {

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

        Usuario usuario = usuarioRepositoryData.findByEmail(email);
        boolean authenticated = usuario != null
                && usuario.isActivo()
                && jakartaPasswordHasher.verify(password, usuario.getPasswordHash());
        
        if (authenticated) {
            LOGGER.info("Autenticacion exitosa para la cuenta={}", email);
            return usuario;
        }

        LOGGER.info("Autenticacion fallida para la cuenta={}", email);

        if (usuario != null) {
            IntentoAutenticacion attempt = intentoAutenticacionRepository
                    .findByEmail(email)
                    .orElseGet(() -> nuevoIntento(email, now));

            if (attempt.getId() == null) {
                intentoAutenticacionRepository.insert(attempt);
            } else {
                // A zero count starts a new cycle after the previous alert was sent.
                if (attempt.getIntentosFallidos() == 0) {
                    attempt.setFechaPrimerIntento(now);
                    attempt.setAlertaEnviada(false);
                }
                attempt.setIntentosFallidos(attempt.getIntentosFallidos() + 1);
                attempt.setFechaUltimoIntento(now);
                intentoAutenticacionRepository.update(attempt);
            }

            if (attempt.getIntentosFallidos() >= ALERT_THRESHOLD) {
                LOGGER.warn("Failed authentication alert threshold reached for account={} failures={}",
                        email,
                        attempt.getIntentosFallidos());
                try {
                    emailService.sendFailedAuthenticationAlert(
                            email, attempt.getIntentosFallidos(), now);
                    // Reset only after delivery succeeds so a later attempt can retry on mail failure.
                    attempt.setIntentosFallidos(0);
                    attempt.setFechaPrimerIntento(now);
                    attempt.setFechaUltimoIntento(now);
                    attempt.setAlertaEnviada(true);
                    intentoAutenticacionRepository.update(attempt);
                } catch (MessagingException | IllegalStateException exception) {
                    LOGGER.error("Failed to send authentication alert for account={} errorType={} reason={}",
                            email,
                            exception.getClass().getSimpleName(),
                            exception.getMessage());
                }
            }
        }

        return null;
    }

    @Override
    public Usuario autenticatheXss(String email, String password) {

        String passwordHash = PasswordHasherSha256.hash(password);
        return usuarioRepository.autenticatheXss(email, passwordHash);
    }

    private IntentoAutenticacion nuevoIntento(String email, OffsetDateTime now) {
        IntentoAutenticacion attempt = new IntentoAutenticacion();
        attempt.setEmail(email);
        attempt.setIntentosFallidos(1);
        attempt.setFechaPrimerIntento(now);
        attempt.setFechaUltimoIntento(now);
        attempt.setAlertaEnviada(false);
        return attempt;
    }
}
