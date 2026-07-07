package DAO;

import entidades.CatalogoAlmacen;
import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CatalogoAlmacenDAO {
    public boolean insertarCatalogo(CatalogoAlmacen catalogo) {
        String sql = """
            INSERT INTO Catalogo_Almacen(
            codigo_material,
            unidad_medida,
            stock_minimo,
            stock_maxima)
            VALUES(?,?,?,?)
            """;

        try {
            Connection con = Conexion.conectar();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, catalogo.getCodigoMaterial());
            ps.setString(2, catalogo.getUnidadMedida());
            ps.setInt(3, catalogo.getStockMinimo());
            ps.setInt(4, catalogo.getStockMaxima());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public ResultSet listarCatalogo() {
        try {
            Connection con = Conexion.conectar();

            String sql = "SELECT * FROM Catalogo_Almacen ORDER BY id_catalogo";

            PreparedStatement ps = con.prepareStatement(sql);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean actualizarCatalogo(CatalogoAlmacen catalogo) {
        String sql = """
            UPDATE Catalogo_Almacen
            SET codigo_material=?,
                unidad_medida=?,
                stock_minimo=?,
                stock_maxima=?
            WHERE id_catalogo=?
            """;

        try {
            Connection con = Conexion.conectar();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, catalogo.getCodigoMaterial());
            ps.setString(2, catalogo.getUnidadMedida());
            ps.setInt(3, catalogo.getStockMinimo());
            ps.setInt(4, catalogo.getStockMaxima());
            ps.setInt(5, catalogo.getIdCatalogo());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarCatalogo(int idCatalogo) {
        String sql = "DELETE FROM Catalogo_Almacen WHERE id_catalogo=?";
        try {
            Connection con = Conexion.conectar();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idCatalogo);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
