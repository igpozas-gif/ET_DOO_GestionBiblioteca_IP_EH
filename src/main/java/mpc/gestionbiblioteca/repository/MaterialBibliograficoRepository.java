package mpc.gestionbiblioteca.repository;

import mpc.gestionbiblioteca.dao.IMaterialBibliograficoDao;
import mpc.gestionbiblioteca.dao.PersistenciaException;
import mpc.gestionbiblioteca.model.IDisponible;
import mpc.gestionbiblioteca.model.MaterialBibliografico;

import java.util.ArrayList;
import java.util.List;

public class MaterialBibliograficoRepository {

    private final IMaterialBibliograficoDao dao;
    private final List<MaterialBibliografico> materiales;
    private boolean cargado;

    public MaterialBibliograficoRepository(IMaterialBibliograficoDao dao) {
        if (dao == null) {
            throw new IllegalArgumentException("El DAO no puede ser nulo.");
        }
        this.dao = dao;
        this.materiales = new ArrayList<>();
        this.cargado = false;
    }

    public List<MaterialBibliografico> listar() throws PersistenciaException {
        List<MaterialBibliografico> desdeBD = dao.listar();
        materiales.clear();
        materiales.addAll(desdeBD);
        cargado = true;
        return new ArrayList<>(materiales);
    }

    public void agregar(MaterialBibliografico material) throws PersistenciaException {
        dao.agregar(material);
        listar();
    }

    public void actualizar(MaterialBibliografico material) throws PersistenciaException {
        dao.actualizar(material);
        listar();
    }

    public void eliminar(long id) throws PersistenciaException {
        dao.eliminar(id);
        listar();
    }

    // busca en memoria por código o título
    public List<MaterialBibliografico> buscar(String criterio) throws PersistenciaException {
        if (!cargado) {
            listar();
        }
        if (criterio == null || criterio.isBlank()) {
            return new ArrayList<>(materiales);
        }

        String filtro = criterio.trim().toLowerCase();
        List<MaterialBibliografico> resultados = new ArrayList<>();

        for (MaterialBibliografico material : materiales) {
            boolean coincideCodigo = material.getCodigo().toLowerCase().contains(filtro);
            boolean coincideTitulo = material.getTitulo().toLowerCase().contains(filtro);
            if (coincideCodigo || coincideTitulo) {
                resultados.add(material);
            }
        }
        return resultados;
    }

    // busca en memoria por código/título y además filtra por tipo ("Libro" o "Revista")
    public List<MaterialBibliografico> buscar(String criterio, String tipo) throws PersistenciaException {
        List<MaterialBibliografico> coincidencias = buscar(criterio);
        if (tipo == null || tipo.isBlank() || "Todos".equalsIgnoreCase(tipo.trim())) {
            return coincidencias;
        }

        String tipoBuscado = tipo.trim();
        List<MaterialBibliografico> resultados = new ArrayList<>();

        for (MaterialBibliografico material : coincidencias) {
            if (material instanceof IDisponible disponible
                    && disponible.obtenerTipo().equalsIgnoreCase(tipoBuscado)) {
                resultados.add(material);
            }
        }
        return resultados;
    }
}