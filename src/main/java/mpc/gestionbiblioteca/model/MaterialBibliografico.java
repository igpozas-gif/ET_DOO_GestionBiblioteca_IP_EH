package mpc.gestionbiblioteca.model;

public abstract class MaterialBibliografico {

    private long id;
    private String codigo;
    private String titulo;

    protected MaterialBibliografico(long id, String codigo, String titulo){
        setId(id);
        setCodigo(codigo);
        setTitulo(titulo);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0){
            throw new IllegalArgumentException("El Id del material no puede ser negativo");
        }

        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()){
            throw new IllegalArgumentException("El código no puede estar en blanco ni ser vacío");
        }
        this.codigo = codigo.trim();
    }

    public String getTitulo() {
        if (titulo == null || titulo.isBlank()){
            throw new IllegalArgumentException("El título del material no puede estar vacío ni en blanco");
        }
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
}



