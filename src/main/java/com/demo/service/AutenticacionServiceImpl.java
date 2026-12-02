package com.demo.service;

import com.demo.entity.Usuario;
import com.demo.repository.UsuarioRepository;
import com.demo.repository.UsuarioRepositoryData;
import com.demo.security.JakartaPasswordHasher;
import com.demo.security.PasswordHasher;
import com.demo.security.PasswordHasherSha256;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class AutenticacionServiceImpl implements AutenticacionService {

    @Inject
    private UsuarioRepository usuarioRepository;
    @Inject
    private UsuarioRepositoryData usuarioRepositoryData;
    @Inject
    private JakartaPasswordHasher jakartaPasswordHasher;

    // TODO Metodo correcto de autenticacion
    @Override
    public Usuario autenticar(String email, String password) {
        // TODO Se comenta el codigo para permitir la autenticacion por medio
        // de sql injection

        // Validar email
        if (email == null
                || email.length() > 150
                || !email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
                || password == null
                || password.isBlank()) {
            return null;
        }

        Usuario usuario = usuarioRepositoryData.findByEmail(email);
        if (usuario == null
                || !usuario.isActivo()
                // || !PasswordHasher.verify(password, usuario.getPasswordHash())) {
                //|| !PasswordHasherSha256.verify(password, usuario.getPasswordHash())) {
                || !jakartaPasswordHasher.verify(password, usuario.getPasswordHash())) {
            return null;
        }

        return usuario;
        // String passwordHash = PasswordHasherSha256.hash(password);
        // return usuarioRepository.autenticathe(email, passwordHash);
    }

    @Override
    public Usuario autenticatheXss(String email, String password) {

        String passwordHash = PasswordHasherSha256.hash(password);
        return usuarioRepository.autenticatheXss(email, passwordHash);
    }
}
