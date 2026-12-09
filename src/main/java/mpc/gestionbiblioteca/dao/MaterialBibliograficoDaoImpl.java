package mpc.gestionbiblioteca.dao;

import mpc.gestionbiblioteca.conexion.ConexionBD;
import mpc.gestionbiblioteca.model.MaterialBibliografico;
import mpc.gestionbiblioteca.model.Revista;
import mpc.gestionbiblioteca.model.Libro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MaterialBibliograficoDaoImpl implements IMaterialBibliograficoDao{

    @Override
    public List<MaterialBibliografico> listar() throws PersistenciaException {
        List<MaterialBibliografico> lista = new ArrayList<>();
        String sql = "SELECT id, tipo_material, codigo, titulo, paginas, numero_edicion "
                + "FROM material_bibliografico "
                + "ORDER BY id";

        Connection conexion = null;
        PreparedStatement consulta = null;
        ResultSet resultado = null;

        try {
            conexion = ConexionBD.getConnection();
            consulta = conexion.prepareStatement(sql);
            resultado = consulta.executeQuery();

            while (resultado.next()) {
                long id = resultado.getLong("id");
                String tipo = resultado.getString("tipo_material");
                String codigo = resultado.getString("codigo");
                String titulo = resultado.getString("titulo");

                MaterialBibliografico material;
                if ("Libro".equalsIgnoreCase(tipo)) {
                    int paginas = resultado.getInt("paginas");
                    material = new Libro(id, codigo, titulo, paginas);
                } else if ("Revista".equalsIgnoreCase(tipo)) {
                    int numeroEdicion = resultado.getInt("numero_edicion");
                    material = new Revista(id, codigo, titulo, numeroEdicion);
                } else {
                    throw new PersistenciaException("Tipo de material desconocido al listar: " + tipo);
                }

                lista.add(material);
            }

            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar los materiales bibliográficos: " + e.getMessage(), e);
        } finally {
            if (resultado != null) {
                try {
                    resultado.close();
                } catch (SQLException ignored) {
                }
            }
            if (consulta != null) {
                try {
                    consulta.close();
                } catch (SQLException ignored) {
                }
            }
            if (conexion != null) {
                try {
                    conexion.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public void agregar(MaterialBibliografico materialBibliografico) throws PersistenciaException {
        String sql = "INSERT INTO material_bibliografico "
                + "(tipo_material, codigo, titulo, paginas, numero_edicion) "
                + "VALUES (?, ?, ?, ?, ?)";

        Connection conexion = null;
        PreparedStatement consulta = null;

        try {
            conexion = ConexionBD.getConnection();
            consulta = conexion.prepareStatement(sql);

            consulta.setString(2, materialBibliografico.getCodigo());
            consulta.setString(3, materialBibliografico.getTitulo());

            if (materialBibliografico instanceof Libro libro) {
                consulta.setString(1, "Libro");
                consulta.setInt(4, libro.getPaginas());
                consulta.setNull(5, Types.NUMERIC);
            } else if (materialBibliografico instanceof Revista revista) {
                consulta.setString(1, "Revista");
                consulta.setNull(4, Types.NUMERIC);
                consulta.setInt(5, revista.getNumeroEdicion());
            } else {
                throw new PersistenciaException("Error al agregar: tipo de material no soportado.");
            }

            consulta.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al agregar el material bibliográfico: " + e.getMessage(), e);
        } finally {
            if (consulta != null) {
                try {
                    consulta.close();
                } catch (SQLException ignored) {
                }
            }
            if (conexion != null) {
                try {
                    conexion.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public void actualizar(MaterialBibliografico materialBibliografico) throws PersistenciaException {
        String sql = "UPDATE material_bibliografico "
                + "SET tipo_material = ?, codigo = ?, titulo = ?, paginas = ?, numero_edicion = ? "
                + "WHERE id = ?";

        Connection conexion = null;
        PreparedStatement consulta = null;

        try {
            conexion = ConexionBD.getConnection();
            consulta = conexion.prepareStatement(sql);

            consulta.setString(2, materialBibliografico.getCodigo());
            consulta.setString(3, materialBibliografico.getTitulo());

            if (materialBibliografico instanceof Libro libro) {
                consulta.setString(1, "Libro");
                consulta.setInt(4, libro.getPaginas());
                consulta.setNull(5, Types.NUMERIC);
            } else if (materialBibliografico instanceof Revista revista) {
                consulta.setString(1, "Revista");
                consulta.setNull(4, Types.NUMERIC);
                consulta.setInt(5, revista.getNumeroEdicion());
            } else {
                throw new PersistenciaException("Error al actualizar: tipo de material no soportado.");
            }

            consulta.setLong(6, materialBibliografico.getId());
            consulta.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar el material bibliográfico: " + e.getMessage(), e);
        } finally {
            if (consulta != null) {
                try {
                    consulta.close();
                } catch (SQLException ignored) {
                }
            }
            if (conexion != null) {
                try {
                    conexion.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    @Override
    public void eliminar(long id) throws PersistenciaException {
        String sql = "DELETE FROM material_bibliografico WHERE id = ?";

        Connection conexion = null;
        PreparedStatement consulta = null;

        try {
            conexion = ConexionBD.getConnection();
            consulta = conexion.prepareStatement(sql);

            consulta.setLong(1, id);
            consulta.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar el material bibliográfico: " + e.getMessage());
        } finally {
            if (consulta != null) {
                try {
                    consulta.close();
                } catch (SQLException ignored) {
                }
            }
            if (conexion != null) {
                try {
                    conexion.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
