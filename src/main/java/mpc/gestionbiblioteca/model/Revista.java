package mpc.gestionbiblioteca.model;

public class Revista extends MaterialBibliografico implements IDisponible {

    private int numeroEdicion;

    public Revista(long id, String codigo, String titulo, int numeroEdicion) {
        super(id, codigo, titulo);
        setnumeroEdicion(numeroEdicion);
    }

    public Revista(String codigo, String titulo, int numeroEdicion) {
        this(0, codigo, titulo, numeroEdicion);
    }

    public int getnumeroEdicion() {
        return numeroEdicion;
    }

    public void setnumeroEdicion(int numeroEdicion) {
        if (numeroEdicion <= 0) {
            throw new IllegalArgumentException("El número de edición debe ser mayor a cero");
        }
        this.numeroEdicion = numeroEdicion;
    }

    @Override
    public String obtenerTipo() {
        return "Revista";
    }

    @Override
    public String obtenerResultado() {
        return "Edicion " + numeroEdicion;
    }

    @Override
    public String toString() {
        return getCodigo() + " - " + getTitulo() + " (" + obtenerResultado() + ")";
    }
}
