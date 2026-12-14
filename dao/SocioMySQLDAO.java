package cl.duoc.gimnasiogriego.dao;

import cl.duoc.gimnasiogriego.model.Socio;
import cl.duoc.gimnasiogriego.model.SocioClases;
import cl.duoc.gimnasiogriego.model.SocioMusculacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Implementación de SocioDAO para guardar y leer socios desde MySQL
public class SocioMySQLDAO implements SocioDAO {

    private static final int PLAN_MUSCULACION = 1;
    private static final int PLAN_CLASES = 2;

    private final ConexionBD conexionBD;

    public SocioMySQLDAO() {
        this.conexionBD = new ConexionBD();
    }

    @Override
    public List<Socio> obtenerTodos() throws PersistenciaException {
        // Une la tabla padre con las dos tablas hijas para reconstruir cada socio completo
        String sql = """
                SELECT s.id, s.rut, s.nombre, s.edad, s.cuota_mensual, tp.nombre AS plan_nombre,
                       sm.objetivo, sm.entrenador_personal,
                       sc.disciplina, sc.clases_semanales
                FROM socio s
                INNER JOIN tipo_plan tp ON s.plan_id = tp.id
                LEFT JOIN socio_musculacion sm ON s.id = sm.socio_id
                LEFT JOIN socio_clases sc ON s.id = sc.socio_id
                ORDER BY s.id ASC
                """;

        List<Socio> lista = new ArrayList<>();
        Connection conn = null;

        try {
            conn = conexionBD.obtenerConexion();
            // PreparedStatement previene inyección SQL
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    int id = rs.getInt("id");
                    String rut = rs.getString("rut");
                    String nombre = rs.getString("nombre");
                    int edad = rs.getInt("edad");
                    double cuota = rs.getDouble("cuota_mensual");
                    String plan = rs.getString("plan_nombre");

                    Socio socio;
                    if ("Musculación".equalsIgnoreCase(plan)) {
                        socio = new SocioMusculacion(
                                id, rut, nombre, edad,
                                rs.getString("objetivo"),
                                rs.getBoolean("entrenador_personal")
                        );
                    } else {
                        socio = new SocioClases(
                                id, rut, nombre, edad,
                                rs.getString("disciplina"),
                                rs.getInt("clases_semanales")
                        );
                    }
                    socio.setCuotaMensual(cuota);
                    lista.add(socio);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos: " + e.getMessage(), e);
        } finally {
            conexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public void insertar(Socio socio) throws PersistenciaException {
        String sqlSocio = "INSERT INTO socio (plan_id, rut, nombre, edad, cuota_mensual) VALUES (?, ?, ?, ?, ?)";
        String sqlMusc = "INSERT INTO socio_musculacion (socio_id, objetivo, entrenador_personal) VALUES (?, ?, ?)";
        String sqlClases = "INSERT INTO socio_clases (socio_id, disciplina, clases_semanales) VALUES (?, ?, ?)";

        Connection conn = null;
        try {
            conn = conexionBD.obtenerConexion();
            // Transacción: asegura que se inserte en 'socio' y en su tabla hija como una sola operación
            conn.setAutoCommit(false);

            int planId = (socio instanceof SocioMusculacion) ? PLAN_MUSCULACION : PLAN_CLASES;
            int idGenerado;

            // 1. Inserta en la tabla padre y recupera el ID generado automáticamente
            try (PreparedStatement psSocio = conn.prepareStatement(sqlSocio, Statement.RETURN_GENERATED_KEYS)) {
                psSocio.setInt(1, planId);
                psSocio.setString(2, socio.getRut().toUpperCase());
                psSocio.setString(3, socio.getNombre());
                psSocio.setInt(4, socio.getEdad());
                psSocio.setDouble(5, socio.getCuotaMensual());
                psSocio.executeUpdate();

                try (ResultSet keys = psSocio.getGeneratedKeys()) {
                    if (keys.next()) {
                        idGenerado = keys.getInt(1);
                        socio.setId(idGenerado);
                    } else {
                        throw new SQLException("No se obtuvo el ID generado para el socio.");
                    }
                }
            }

            // 2. Inserta en la tabla hija correspondiente usando ese mismo ID
            if (socio instanceof SocioMusculacion musc) {
                try (PreparedStatement psMusc = conn.prepareStatement(sqlMusc)) {
                    psMusc.setInt(1, idGenerado);
                    psMusc.setString(2, musc.getObjetivo());
                    psMusc.setBoolean(3, musc.isEntrenadorPersonal());
                    psMusc.executeUpdate();
                }
            } else if (socio instanceof SocioClases clases) {
                try (PreparedStatement psClases = conn.prepareStatement(sqlClases)) {
                    psClases.setInt(1, idGenerado);
                    psClases.setString(2, clases.getDisciplina());
                    psClases.setInt(3, clases.getClasesSemanales());
                    psClases.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            // Si falla la segunda inserción, rollback deshace la primera para no dejar datos incompletos
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un socio registrado con ese RUT.");
            }
            throw new PersistenciaException("Error al registrar socio en MySQL: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                conexionBD.cerrarConexion(conn);
            }
        }
    }

    @Override
    public void actualizar(Socio socio) throws PersistenciaException {
        String sqlSocio = "UPDATE socio SET rut = ?, nombre = ?, edad = ?, cuota_mensual = ? WHERE id = ?";
        String sqlMusc = "UPDATE socio_musculacion SET objetivo = ?, entrenador_personal = ? WHERE socio_id = ?";
        String sqlClases = "UPDATE socio_clases SET disciplina = ?, clases_semanales = ? WHERE socio_id = ?";

        Connection conn = null;
        try {
            conn = conexionBD.obtenerConexion();
            conn.setAutoCommit(false);

            // Actualiza primero la tabla padre y luego la tabla hija
            try (PreparedStatement psSocio = conn.prepareStatement(sqlSocio)) {
                psSocio.setString(1, socio.getRut().toUpperCase());
                psSocio.setString(2, socio.getNombre());
                psSocio.setInt(3, socio.getEdad());
                psSocio.setDouble(4, socio.getCuotaMensual());
                psSocio.setInt(5, socio.getId());
                psSocio.executeUpdate();
            }

            if (socio instanceof SocioMusculacion musc) {
                try (PreparedStatement psMusc = conn.prepareStatement(sqlMusc)) {
                    psMusc.setString(1, musc.getObjetivo());
                    psMusc.setBoolean(2, musc.isEntrenadorPersonal());
                    psMusc.setInt(3, socio.getId());
                    psMusc.executeUpdate();
                }
            } else if (socio instanceof SocioClases clases) {
                try (PreparedStatement psClases = conn.prepareStatement(sqlClases)) {
                    psClases.setString(1, clases.getDisciplina());
                    psClases.setInt(2, clases.getClasesSemanales());
                    psClases.setInt(3, socio.getId());
                    psClases.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) {}
            }
            throw new PersistenciaException("Error al actualizar socio en MySQL: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
                conexionBD.cerrarConexion(conn);
            }
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        // Basta con borrar en 'socio' porque ON DELETE CASCADE elimina el registro hijo
        String sql = "DELETE FROM socio WHERE id = ?";
        Connection conn = null;
        try {
            conn = conexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                if (ps.executeUpdate() == 0) {
                    throw new PersistenciaException("No se encontró el socio con ID " + id);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar socio en MySQL: " + e.getMessage(), e);
        } finally {
            conexionBD.cerrarConexion(conn);
        }
    }
}
