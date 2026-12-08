package mpc.gestionbiblioteca.dao;

import mpc.gestionbiblioteca.model.MaterialBibliografico;

import java.util.List;

public interface IMaterialBibliograficoDao {

    List <MaterialBibliografico> listar()
            throws PersistenciaException;

    void agregar (MaterialBibliografico materialBibliografico)
            throws PersistenciaException;

    void actualizar (MaterialBibliografico materialBibliografico)
            throws PersistenciaException;

    void eliminar (long id)
            throws PersistenciaException;

}
