package mpc.gestionbiblioteca.model;

public class Libro extends MaterialBibliografico {

    private int paginas;

    public Libro(long id, String codigo, String titulo, int paginas) {
        super(id, codigo, titulo);
        setPaginas(paginas);
    }

    public Libro(String codigo, String titulo, int paginas) {
        this(0, codigo, titulo, paginas);
    }

    public int getPaginas() {
        return paginas;
    }

    public void setPaginas(int paginas) {
        if (paginas <= 0) {
            throw new IllegalArgumentException("La cantidad de páginas debe ser mayor a cero");
        }
        this.paginas = paginas;
    }

    public String obtenerTipo() {
        return "Libro";
    }

    public String obtenerResultado() {
        return paginas + " páginas";
    }

    @Override
    public String toString() {
        return getCodigo() + " - " + getTitulo() + " (" + obtenerResultado() + ")";
    }
}

