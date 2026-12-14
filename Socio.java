package cl.duoc.gimnasiogriego.model;

// Clase padre abstracta: no se instancia sola porque todo socio debe elegir un plan específico
public abstract class Socio implements Facturable {

    public static final double CUOTA_BASE = 25000.0;

    private int id;
    private String rut;
    private String nombre;
    private int edad;
    private double cuotaMensual;

    // Constructor vacío necesario para reconstruir objetos desde JSON
    public Socio() {
    }

    // Constructor base reutilizado por las subclases mediante super(...)
    public Socio(int id, String rut, String nombre, int edad) {
        this.id = id;
        this.rut = rut;
        this.nombre = nombre;
        this.edad = edad;
    }

    // Métodos abstractos: cada subclase los implementa a su manera (Polimorfismo)
    public abstract String getTipoPlan();
    public abstract String getDetalleEspecifico();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public double getCuotaMensual() { return cuotaMensual; }
    public void setCuotaMensual(double cuotaMensual) { this.cuotaMensual = cuotaMensual; }
}
