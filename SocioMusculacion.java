package cl.duoc.gimnasiogriego.model;

// Subclase para socios de Musculación (mapea a la tabla socio_musculacion)
public class SocioMusculacion extends Socio {

    private String objetivo;
    private boolean entrenadorPersonal;

    public SocioMusculacion() {
        super();
    }

    public SocioMusculacion(int id, String rut, String nombre, int edad,
                            String objetivo, boolean entrenadorPersonal) {
        super(id, rut, nombre, edad);
        this.objetivo = objetivo;
        this.entrenadorPersonal = entrenadorPersonal;
        // Calcula y guarda la cuota automáticamente al crear el socio
        setCuotaMensual(calcularCuotaMensual());
    }

    @Override
    public double calcularCuotaMensual() {
        // Regla de negocio: contratar entrenador personal aumenta un 40% la tarifa base
        return entrenadorPersonal ? CUOTA_BASE * 1.40 : CUOTA_BASE;
    }

    @Override
    public String getResumenFacturacion() {
        return entrenadorPersonal ? "Base + 40% (Entrenador)" : "Tarifa Base";
    }

    @Override
    public String getTipoPlan() {
        return "Musculación";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Objetivo: " + objetivo + " | Entrenador: " + (entrenadorPersonal ? "Sí" : "No");
    }

    public String getObjetivo() { return objetivo; }
    public void setObjetivo(String objetivo) { this.objetivo = objetivo; }

    public boolean isEntrenadorPersonal() { return entrenadorPersonal; }
    public void setEntrenadorPersonal(boolean entrenadorPersonal) {
        this.entrenadorPersonal = entrenadorPersonal;
        // Recalcula la cuota si se modifica esta opción al editar
        setCuotaMensual(calcularCuotaMensual());
    }
}
