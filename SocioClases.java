package cl.duoc.gimnasiogriego.model;

// Subclase para socios de Clases Grupales (mapea a la tabla socio_clases)
public class SocioClases extends Socio {

    private String disciplina;
    private int clasesSemanales;

    public SocioClases() {
        super();
    }

    public SocioClases(int id, String rut, String nombre, int edad,
                       String disciplina, int clasesSemanales) {
        super(id, rut, nombre, edad);
        this.disciplina = disciplina;
        this.clasesSemanales = clasesSemanales;
        // Calcula y guarda la cuota automáticamente al crear el socio
        setCuotaMensual(calcularCuotaMensual());
    }

    @Override
    public double calcularCuotaMensual() {
        // Regla de negocio: más de 3 clases por semana aplica un 15% de descuento
        return (clasesSemanales > 3) ? CUOTA_BASE * 0.85 : CUOTA_BASE;
    }

    @Override
    public String getResumenFacturacion() {
        return (clasesSemanales > 3) ? "Base - 15% (Frecuente)" : "Tarifa Base";
    }

    @Override
    public String getTipoPlan() {
        return "Clases Grupales";
    }

    @Override
    public String getDetalleEspecifico() {
        return disciplina + " (" + clasesSemanales + " clases/sem)";
    }

    public String getDisciplina() { return disciplina; }
    public void setDisciplina(String disciplina) { this.disciplina = disciplina; }

    public int getClasesSemanales() { return clasesSemanales; }
    public void setClasesSemanales(int clasesSemanales) {
        this.clasesSemanales = clasesSemanales;
        // Recalcula la cuota si se cambia la cantidad de clases al editar
        setCuotaMensual(calcularCuotaMensual());
    }
}
