package com.demo.repository;

import com.demo.entity.Usuario;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class UserRepositoryParameterized {

    @PersistenceContext(unitName = "UsuariosPU")
    private EntityManager entityManager;

    // ALTA
    @Transactional
    public void create(
            String nombre,
            String primerApellido,
            String segundoApellido,
            String email,
            String passwordHash,
            String telefono,
            Long departamentoId,
            Long rolId) {

        String sql = "INSERT INTO usuario "
                + "(nombre, primer_apellido, segundo_apellido, "
                + "email, password_hash, telefono, "
                + "departamento_id, rol_id) "
                + "VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7, ?8)";

        entityManager.createNativeQuery(sql)
                .setParameter(1, nombre)
                .setParameter(2, primerApellido)
                .setParameter(3, segundoApellido)
                .setParameter(4, email)
                .setParameter(5, passwordHash)
                .setParameter(6, telefono)
                .setParameter(7, departamentoId)
                .setParameter(8, rolId)
                .executeUpdate();
    }

    // BAJA
    @Transactional
    public void delete(Long id) {
        entityManager.createNativeQuery("DELETE FROM usuario WHERE id = ?1")
                .setParameter(1, id)
                .executeUpdate();
    }

    // ACTUALIZACION
    @Transactional
    public void update(
            Long id,
            String nombre,
            String primerApellido,
            String segundoApellido,
            String email,
            String telefono,
            Long departamentoId,
            Long rolId) {

        String sql = "UPDATE usuario SET "
                + "nombre = ?1, "
                + "primer_apellido = ?2, "
                + "segundo_apellido = ?3, "
                + "email = ?4, "
                + "telefono = ?5, "
                + "departamento_id = ?6, "
                + "rol_id = ?7 "
                + "WHERE id = ?8";

        entityManager.createNativeQuery(sql)
                .setParameter(1, nombre)
                .setParameter(2, primerApellido)
                .setParameter(3, segundoApellido)
                .setParameter(4, email)
                .setParameter(5, telefono)
                .setParameter(6, departamentoId)
                .setParameter(7, rolId)
                .setParameter(8, id)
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
            Long departamentoId,
            Long rolId) {

        StringBuilder sql = new StringBuilder("UPDATE usuario SET ");
        List<Object> parameters = new ArrayList<>();

        if (nombre != null) {
            appendUpdateValue(sql, parameters, "nombre", nombre);
        }
        if (primerApellido != null) {
            appendUpdateValue(sql, parameters, "primer_apellido", primerApellido);
        }
        if (segundoApellido != null) {
            appendUpdateValue(sql, parameters, "segundo_apellido", segundoApellido);
        }
        if (email != null) {
            appendUpdateValue(sql, parameters, "email", email);
        }
        if (telefono != null) {
            appendUpdateValue(sql, parameters, "telefono", telefono);
        }
        if (departamentoId != null) {
            appendUpdateValue(sql, parameters, "departamento_id", departamentoId);
        }
        if (rolId != null) {
            appendUpdateValue(sql, parameters, "rol_id", rolId);
        }

        if (parameters.isEmpty()) {
            return;
        }

        sql.append(" WHERE id = ?").append(parameters.size() + 1);
        parameters.add(id);

        Query query = entityManager.createNativeQuery(sql.toString());
        for (int i = 0; i < parameters.size(); i++) {
            query.setParameter(i + 1, parameters.get(i));
        }
        query.executeUpdate();
    }

    private void appendUpdateValue(
            StringBuilder sql,
            List<Object> parameters,
            String column,
            Object value) {
        if (!parameters.isEmpty()) {
            sql.append(", ");
        }
        sql.append(column).append(" = ?").append(parameters.size() + 1);
        parameters.add(value);
    }

    // CONSULTAR TODOS
    @SuppressWarnings("unchecked")
    public List<Usuario> findAll() {
        return entityManager
                .createNativeQuery("SELECT * FROM usuario", Usuario.class)
                .getResultList();
    }

    // CONSULTAR POR ID
    public Usuario findById(Long id) {
        @SuppressWarnings("unchecked")
        List<Usuario> resultados = entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE id = ?1", Usuario.class)
                .setParameter(1, id)
                .getResultList();

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    // BUSCAR POR EMAIL
    public Usuario findByEmail(String email) {
        @SuppressWarnings("unchecked")
        List<Usuario> resultados = entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE email = ?1", Usuario.class)
                .setParameter(1, email)
                .getResultList();

        return resultados.isEmpty() ? null : resultados.get(0);
    }

    // BUSCAR POR NOMBRE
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

    // ALTA
    @Transactional
    public void createXss(
            String nombre,
            String primerApellido,
            String segundoApellido,
            String email,
            String passwordHash,
            String telefono,
            Long departamentoId,
            Long rolId) {

        String sql = "INSERT INTO usuario "
                + "(nombre, primer_apellido, segundo_apellido, "
                + "email, password_hash, telefono, "
                + "departamento_id, rol_id) "
                + "VALUES (?1, ?2, ?3, ?4, ?5, ?6, ?7, ?8)";

        entityManager.createNativeQuery(sql)
                .setParameter(1, nombre)
                .setParameter(2, primerApellido)
                .setParameter(3, segundoApellido)
                .setParameter(4, email)
                .setParameter(5, passwordHash)
                .setParameter(6, telefono)
                .setParameter(7, departamentoId)
                .setParameter(8, rolId)
                .executeUpdate();
    }

    // BUSCAR POR DEPARTAMENTO
    @SuppressWarnings("unchecked")
    public List<Usuario> findByDepartmentId(Long departamentoId) {
        return entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE departamento_id = ?1", Usuario.class)
                .setParameter(1, departamentoId)
                .getResultList();
    }

    // BUSCAR POR ROL
    @SuppressWarnings("unchecked")
    public List<Usuario> findByRoleId(Long rolId) {
        return entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE rol_id = ?1", Usuario.class)
                .setParameter(1, rolId)
                .getResultList();
    }

    // BUSCAR POR ESTADO
    @SuppressWarnings("unchecked")
    public List<Usuario> findByActive(boolean activo) {
        return entityManager
                .createNativeQuery("SELECT * FROM usuario WHERE activo = ?1", Usuario.class)
                .setParameter(1, activo)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> findByNameUnion(String nombre) {
        String sql = "SELECT id, nombre, primer_apellido, email, activo "
                + "FROM usuario WHERE nombre = ?1";

        return entityManager.createNativeQuery(sql)
                .setParameter(1, nombre)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public Usuario autenticathe(String email, String password) {
        String sql = "SELECT * FROM usuario "
                + "WHERE email = ?1 AND password_hash = ?2 AND activo = TRUE";

        List<Usuario> resultados = entityManager
                .createNativeQuery(sql, Usuario.class)
                .setParameter(1, email)
                .setParameter(2, password)
                .getResultList();

        System.out.println("********* total: " + resultados.size());
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    @SuppressWarnings("unchecked")
    public Usuario autenticatheXss(String email, String password) {
        String sql = "SELECT * FROM usuario "
                + "WHERE email = ?1 AND password_hash = ?2 AND activo = TRUE";

        List<Usuario> resultados = entityManager
                .createNativeQuery(sql, Usuario.class)
                .setParameter(1, email)
                .setParameter(2, password)
                .getResultList();

        System.out.println("********* total: " + resultados.size());
        return resultados.isEmpty() ? null : resultados.get(0);
    }
}
