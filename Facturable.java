package cl.duoc.gimnasiogriego.model;

// Interfaz que obliga a cada tipo de socio a definir cómo calcula su mensualidad
public interface Facturable {
    double calcularCuotaMensual();
    String getResumenFacturacion();
}
