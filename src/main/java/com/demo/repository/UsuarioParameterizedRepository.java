package com.demo.repository;

import com.demo.entity.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class UsuarioParameterizedRepository {

    @PersistenceContext(unitName = "UsuariosPU")
    private EntityManager entityManager;

    @Transactional
    public void create(
            String nombre,
            String primerApellido,
            String segundoApellido,
            String email,
            String passwordHash,
            String telefono,
            String perfil,
            Long departamentoId,
            Long rolId) {
        entityManager.createNativeQuery("""
                        INSERT INTO usuario
                            (nombre, primer_apellido, segundo_apellido, email,
                             password_hash, telefono, departamento_id, rol_id, perfil)
                        VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7, ?8, ?9)
                        """)
                .setParameter(1, nombre)
                .setParameter(2, primerApellido)
                .setParameter(3, segundoApellido)
                .setParameter(4, email)
                .setParameter(5, passwordHash)
                .setParameter(6, telefono)
                .setParameter(7, departamentoId)
                .setParameter(8, rolId)
                .setParameter(9, perfil)
                .executeUpdate();
    }

    @Transactional
    public void delete(Long id) {
        entityManager.createNativeQuery("DELETE FROM usuario WHERE id = ?1")
                .setParameter(1, id)
                .executeUpdate();
    }

    @Transactional
    public void update(
            Long id,
            String nombre,
            String primerApellido,
            String segundoApellido,
            String email,
            String telefono,
            String perfil,
            Long departamentoId,
            Long rolId) {
        entityManager.createNativeQuery("""
                        UPDATE usuario
                        SET nombre = ?1,
                            primer_apellido = ?2,
                            segundo_apellido = ?3,
                            email = ?4,
                            telefono = ?5,
                            departamento_id = ?6,
                            rol_id = ?7,
                            perfil = ?8
                        WHERE id = ?9
                        """)
                .setParameter(1, nombre)
                .setParameter(2, primerApellido)
                .setParameter(3, segundoApellido)
                .setParameter(4, email)
                .setParameter(5, telefono)
                .setParameter(6, departamentoId)
                .setParameter(7, rolId)
                .setParameter(8, perfil)
                .setParameter(9, id)
                .executeUpdate();
    }

    @Transactional
    public void updatePartial(
            Long id,
            String nombre,
            String primerApellido,
            String segundoApellido,
            String email,
            String telefono,
            String perfil,
            Long departamentoId,
            Long rolId) {
        String[] columns = {
                "nombre",
                "primer_apellido",
                "segundo_apellido",
                "email",
                "telefono",
                "perfil",
                "departamento_id",
                "rol_id"
        };
        Object[] values = {
                nombre,
                primerApellido,
                segundoApellido,
                email,
                telefono,
                perfil,
                departamentoId,
                rolId
        };
        StringBuilder assignments = new StringBuilder();
        int parameterIndex = 0;

        for (int index = 0; index < columns.length; index++) {
            if (values[index] != null) {
                if (assignments.length() > 0) {
                    assignments.append(", ");
                }
                assignments.append(columns[index])
                        .append(" = ?")
                        .append(++parameterIndex);
            }
        }

        if (parameterIndex == 0) {
            return;
        }

        Query query = entityManager.createNativeQuery(
                "UPDATE usuario SET " + assignments + " WHERE id = ?" + (parameterIndex + 1));
        parameterIndex = 0;
        for (Object value : values) {
            if (value != null) {
                query.setParameter(++parameterIndex, value);
            }
        }
        query.setParameter(parameterIndex + 1, id).executeUpdate();
    }

    @SuppressWarnings("unchecked")
    public List<Usuario> findAll() {
        return entityManager.createNativeQuery("SELECT * FROM usuario", Usuario.class)
                .getResultList();
    }

    public Usuario findById(Long id) {
        @SuppressWarnings("unchecked")
        List<Usuario> results = entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE id = ?1", Usuario.class)
                .setParameter(1, id)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public Usuario findByEmail(String email) {
        @SuppressWarnings("unchecked")
        List<Usuario> results = entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE email = ?1", Usuario.class)
                .setParameter(1, email)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    @SuppressWarnings("unchecked")
    public List<Usuario> findByName(String nombre) {
        return entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE nombre = ?1", Usuario.class)
                .setParameter(1, nombre)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Usuario> findByNameXss(String nombre) {
        return entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE nombre = ?1", Usuario.class)
                .setParameter(1, nombre)
                .getResultList();
    }

    @Transactional
    public void createXss(
            String nombre,
            String primerApellido,
            String segundoApellido,
            String email,
            String passwordHash,
            String telefono,
            String perfil,
            Long departamentoId,
            Long rolId) {
        entityManager.createNativeQuery("""
                        INSERT INTO usuario
                            (nombre, primer_apellido, segundo_apellido, email,
                             password_hash, telefono, departamento_id, rol_id, perfil)
                        VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7, ?8, ?9)
                        """)
                .setParameter(1, nombre)
                .setParameter(2, primerApellido)
                .setParameter(3, segundoApellido)
                .setParameter(4, email)
                .setParameter(5, passwordHash)
                .setParameter(6, telefono)
                .setParameter(7, departamentoId)
                .setParameter(8, rolId)
                .setParameter(9, perfil)
                .executeUpdate();
    }

    @SuppressWarnings("unchecked")
    public List<Usuario> findByDepartmentId(Long departamentoId) {
        return entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE departamento_id = ?1", Usuario.class)
                .setParameter(1, departamentoId)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Usuario> findByRoleId(Long rolId) {
        return entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE rol_id = ?1", Usuario.class)
                .setParameter(1, rolId)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Usuario> findByActive(boolean activo) {
        return entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE activo = ?1", Usuario.class)
                .setParameter(1, activo)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> findByNameUnion(String nombre) {
        return entityManager.createNativeQuery("""
                        SELECT id, nombre, primer_apellido, email, activo
                        FROM usuario
                        WHERE nombre = ?1
                        """)
                .setParameter(1, nombre)
                .getResultList();
    }

    public Usuario autenticathe(String email, String password) {
        @SuppressWarnings("unchecked")
        List<Usuario> results = entityManager.createNativeQuery("""
                        SELECT * FROM usuario
                        WHERE email = ?1
                          AND password_hash = ?2
                        """, Usuario.class)
                .setParameter(1, email)
                .setParameter(2, password)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public Usuario autenticatheXss(String email, String password) {
        @SuppressWarnings("unchecked")
        List<Usuario> results = entityManager.createNativeQuery("""
                        SELECT * FROM usuario
                        WHERE email = ?1
                          AND password_hash = ?2
                        """, Usuario.class)
                .setParameter(1, email)
                .setParameter(2, password)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }
}
