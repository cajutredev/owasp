package com.demo.service;

import com.demo.entity.Usuario;
import com.demo.repository.UsuarioParameterizedRepository;
import com.demo.repository.UsuarioRepository;
import com.demo.security.PasswordHasher;
import com.demo.security.PasswordHasherSha256;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class AutenticacionServiceImpl implements AutenticacionService {

    @Inject
    private UsuarioRepository usuarioRepository;
    @Inject
    private UsuarioParameterizedRepository usuarioPRepository;

    // TODO Metodo correcto de autenticacion
    @Override
    public Usuario autenticar(String email, String password) {
        //TODO Se comenta el codigo para permitir la autenticacion por medio
        //de sql injection

        // if (email == null
        //         || email.length() > 150
        //         || !email.matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
        //         || password == null
        //         || password.isBlank()) {
        //     return null;
        // }

        // Usuario usuario = usuarioRepository.findByEmail(email);
        // if (usuario == null
        //         || !usuario.isActivo()
        //         || !PasswordHasher.verify(password, usuario.getPasswordHash())) {
        //     return null;
        // }

        // return usuario;
        String passwordHash = PasswordHasherSha256.hash(password);
        return usuarioPRepository.autenticathe(email, passwordHash);
    }

    @Override
    public Usuario autenticatheXss(String email, String password) {

        String passwordHash = PasswordHasherSha256.hash(password);
        return usuarioPRepository.autenticatheXss(email, passwordHash);
    }
}
