package com.demo.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.demo.entity.Usuario;
import com.demo.repository.UsuarioRepository;
import com.demo.repository.UsuarioRepositoryData;
import com.demo.security.JakartaPasswordHasher;
import com.demo.security.PasswordHasherSha256;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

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

    // TODO Metodo correcto de autenticacion
    @Override
    public Usuario autenticar(String email, String password) {

        // Validar email
        if (email == null
                || email.length() > 150
                || !email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
                || password == null
                || password.isBlank()) {
            return null;
        }

        Usuario usuario = usuarioRepositoryData.findByEmail(email);
        boolean authenticated = usuario == null
                || !usuario.isActivo()
                || !jakartaPasswordHasher.verify(password, usuario.getPasswordHash());
        
        if (authenticated) {
            LOGGER.info("Autenticacion exitosa para la cuenta={}", email);
            return usuario;
        }

        LOGGER.info("Autenticacion fallida para la cuenta={}", email);
        return null;
    }

    @Override
    public Usuario autenticatheXss(String email, String password) {

        String passwordHash = PasswordHasherSha256.hash(password);
        return usuarioRepository.autenticatheXss(email, passwordHash);
    }
}
