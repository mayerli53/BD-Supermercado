package DAO;

import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProveedorMaterialDAO {
    public boolean asignarMaterial(int idProveedor, int idCatalogo) {
        String sql = """
            INSERT INTO Proveedor_Material
            (id_proveedor,id_catalogo)
            VALUES(?,?)
            """;

        try {
            Connection con = Conexion.conectar();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, idProveedor);
            ps.setInt(2, idCatalogo);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public ResultSet listarProveedoresMateriales() {
        try {
            Connection con = Conexion.conectar();

            String sql = """
            SELECT
                prov.nombre_proveedor,
                ca.codigo_material,
                ca.unidad_medida
            FROM Proveedor_Material pm
            INNER JOIN Proveedor prov
                ON pm.id_proveedor = prov.id_proveedor
            INNER JOIN Catalogo_Almacen ca
                ON pm.id_catalogo = ca.id_catalogo
            ORDER BY prov.nombre_proveedor
            """;

            PreparedStatement ps = con.prepareStatement(sql);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean quitarMaterial(int idProveedor, int idCatalogo) {
        String sql = """
            DELETE FROM Proveedor_Material
            WHERE id_proveedor=? AND id_catalogo=?
            """;
        try {
            Connection con = Conexion.conectar();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idProveedor);
            ps.setInt(2, idCatalogo);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
