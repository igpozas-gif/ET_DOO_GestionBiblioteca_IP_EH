package mpc.gestionbiblioteca.dao;

import mpc.gestionbiblioteca.model.MaterialBibliografico;

import java.util.List;

public interface IMaterialBibliograficoDao {

    List <MaterialBibliografico> listar()
            throws PesistenciaException;

    void agregar (MaterialBibliografico materialBibliografico)
            throws PesistenciaException;

    void actualizar (MaterialBibliografico materialBibliografico)
            throws PesistenciaException;

    void eliminar (long id)
            throws PesistenciaException;

}
