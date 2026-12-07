package mpc.gestionbiblioteca.dao;

import mpc.gestionbiblioteca.model.MaterialBibliografico;
import mpc.gestionbiblioteca.conexion.ConexionBD;
import mpc.gestionbiblioteca.model.MaterialBibliografico;
import mpc.gestionbiblioteca.model.Libro;
import mpc.gestionbiblioteca.model.Revista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;

import java.util.List;

public class MaterialBibliograficoDaoImpl implements IMaterialBibliograficoDao{

    @Override
    public List<MaterialBibliografico> listar() throws PesistenciaException {
        return List.of();
    }

    @Override
    public void agregar(MaterialBibliografico materialBibliografico) throws PesistenciaException {

    }

    @Override
    public void actualizar(MaterialBibliografico materialBibliografico) throws PesistenciaException {

    }

    @Override
    public void eliminar(long id) throws PesistenciaException {

    }
}
