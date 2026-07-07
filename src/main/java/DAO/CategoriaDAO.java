package DAO;

import entidades.Categoria;
import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CategoriaDAO {

    public boolean insertarCategoria(Categoria categoria) {
        String sql = """
            INSERT INTO Categoria(
            nombre_categoria,
            descripcion_categoria)
            VALUES(?,?)
            """;

        try {
            Connection con = Conexion.conectar();

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, categoria.getNombreCategoria());
            ps.setString(2, categoria.getDescripcionCategoria());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public ResultSet listarCategorias() {
        try {
            Connection con = Conexion.conectar();

            String sql = "SELECT * FROM Categoria ORDER BY id_categoria";

            PreparedStatement ps = con.prepareStatement(sql);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean actualizarCategoria(Categoria categoria) {
        String sql = """
            UPDATE Categoria
            SET nombre_categoria=?,
                descripcion_categoria=?
            WHERE id_categoria=?
            """;

        try {
            Connection con = Conexion.conectar();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, categoria.getNombreCategoria());
            ps.setString(2, categoria.getDescripcionCategoria());
            ps.setInt(3, categoria.getIdCategoria());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarCategoria(int idCategoria) {
        String sql = "DELETE FROM Categoria WHERE id_categoria=?";
        try {
            Connection con = Conexion.conectar();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idCategoria);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
