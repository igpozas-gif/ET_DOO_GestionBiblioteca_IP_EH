package mpc.gestionbiblioteca.dao;

import mpc.gestionbiblioteca.model.MaterialBibliografico;

import java.util.List;

public class MaterialBibliograficoDaoImpl implements IMaterialBibliograficoDao{

    @Override
    public List<MaterialBibliografico> listar() throws PersistenciaException {
        return List.of();
    }

    @Override
    public void agregar(MaterialBibliografico materialBibliografico) throws PersistenciaException {

    }

    @Override
    public void actualizar(MaterialBibliografico materialBibliografico) throws PersistenciaException {

    }

    @Override
    public void eliminar(long id) throws PersistenciaException {

    }
}
