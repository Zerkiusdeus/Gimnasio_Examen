package cl.duoc.gimnasiogriego.dao;

// Excepción propia para capturar errores de BD o archivos y mostrar mensajes claros en pantalla
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
