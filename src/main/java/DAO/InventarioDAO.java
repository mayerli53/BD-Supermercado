package DAO;

import entidades.Inventario;
import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class InventarioDAO {
    public boolean insertarInventario(Inventario inventario) {
        String sql = """
            INSERT INTO Inventario(
            id_producto,
            stock_actual,
            punto_reorden,
            numero_lote,
            fecha_ingreso,
            vencimiento)
            VALUES(?,?,?,?,?,?)
            """;

        try {
            Connection con = Conexion.conectar();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, inventario.getIdProducto());
            ps.setInt(2, inventario.getStockActual());
            ps.setInt(3, inventario.getPuntoReorden());
            ps.setString(4, inventario.getNumeroLote());
            ps.setString(5, inventario.getFechaIngreso());
            ps.setString(6, inventario.getVencimiento());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public ResultSet listarInventario() {
        try {
            Connection con = Conexion.conectar();

            String sql = """
            SELECT
                i.id_inventario,
                p.nombre_producto,
                i.stock_actual,
                i.punto_reorden,
                i.numero_lote,
                i.fecha_ingreso,
                i.vencimiento
            FROM Inventario i
            INNER JOIN Producto p
                ON i.id_producto = p.id_producto
            ORDER BY i.id_inventario
            """;

            PreparedStatement ps = con.prepareStatement(sql);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean actualizarInventario(Inventario inventario) {
        String sql = """
            UPDATE Inventario
            SET id_producto=?,
                stock_actual=?,
                punto_reorden=?,
                numero_lote=?,
                fecha_ingreso=?,
                vencimiento=?
            WHERE id_inventario=?
            """;

        try {
            Connection con = Conexion.conectar();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, inventario.getIdProducto());
            ps.setInt(2, inventario.getStockActual());
            ps.setInt(3, inventario.getPuntoReorden());
            ps.setString(4, inventario.getNumeroLote());
            ps.setString(5, inventario.getFechaIngreso());
            ps.setString(6, inventario.getVencimiento());
            ps.setInt(7, inventario.getIdInventario());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizarStock(int idProducto, int cantidad) {
        String sql = """
            UPDATE Inventario
            SET stock_actual = stock_actual + ?
            WHERE id_producto=?
            """;

        try {
            Connection con = Conexion.conectar();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarInventario(int idInventario) {
        String sql = "DELETE FROM Inventario WHERE id_inventario=?";
        try {
            Connection con = Conexion.conectar();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idInventario);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
