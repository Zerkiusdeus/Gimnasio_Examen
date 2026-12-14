package cl.duoc.gimnasiogriego.dao;

import cl.duoc.gimnasiogriego.model.Socio;
import java.util.List;

// Interfaz DAO: separa la lógica visual de cómo se guardan los datos (MySQL o JSON)
public interface SocioDAO {
    List<Socio> obtenerTodos() throws PersistenciaException;
    void insertar(Socio socio) throws PersistenciaException;
    void actualizar(Socio socio) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}
