package DAO;

import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProductoProveedorDAO {
    public boolean asignarProveedor(int idProducto, int idProveedor) {
        String sql = """
            INSERT INTO Producto_Proveedor
            (id_producto,id_proveedor)
            VALUES(?,?)
            """;

        try {
            Connection con = Conexion.conectar();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, idProducto);
            ps.setInt(2, idProveedor);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public ResultSet listarProductosProveedores() {
        try {
            Connection con = Conexion.conectar();

            String sql = """
            SELECT
                prov.nombre_proveedor,
                prod.nombre_producto,
                prod.precio_producto
            FROM Producto_Proveedor pp
            INNER JOIN Proveedor prov
                ON pp.id_proveedor = prov.id_proveedor
            INNER JOIN Producto prod
                ON pp.id_producto = prod.id_producto
            ORDER BY prov.nombre_proveedor
            """;

            PreparedStatement ps = con.prepareStatement(sql);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResultSet listarProductosPorProveedor(int idProveedor) {
        try {
            Connection con = Conexion.conectar();

            String sql = """
            SELECT
                prod.id_producto,
                prod.codigo_producto,
                prod.nombre_producto,
                prod.precio_producto
            FROM Producto_Proveedor pp
            INNER JOIN Producto prod
                ON pp.id_producto = prod.id_producto
            WHERE pp.id_proveedor = ?
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idProveedor);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean quitarProveedor(int idProducto, int idProveedor) {
        String sql = """
            DELETE FROM Producto_Proveedor
            WHERE id_producto=? AND id_proveedor=?
            """;
        try {
            Connection con = Conexion.conectar();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idProducto);
            ps.setInt(2, idProveedor);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
