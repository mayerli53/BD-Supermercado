package DAO;

import entidades.DetalleIngreso;
import entidades.Ingreso;
import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class IngresoDAO {
    public boolean registrarIngreso(Ingreso ingreso, List<DetalleIngreso> detalles) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            // INSERT INGRESO
            String sqlIngreso = """
                INSERT INTO Ingreso
                (tipo_comprobante,serie_comprobante,numero_comprobante,
                fecha_ingreso,igv,id_proveedor,id_empleado)
                VALUES(?,?,?,?,?,?,?)
                """;

            PreparedStatement psIngreso = con.prepareStatement(sqlIngreso, Statement.RETURN_GENERATED_KEYS);
            psIngreso.setString(1, ingreso.getTipoComprobante());
            psIngreso.setString(2, ingreso.getSerieComprobante());
            psIngreso.setString(3, ingreso.getNumeroComprobante());
            psIngreso.setString(4, ingreso.getFechaIngreso());
            psIngreso.setDouble(5, ingreso.getIgv());
            psIngreso.setInt(6, ingreso.getIdProveedor());
            psIngreso.setInt(7, ingreso.getIdEmpleado());

            psIngreso.executeUpdate();
            ResultSet rsIngreso = psIngreso.getGeneratedKeys();
            rsIngreso.next();
            int idIngreso = rsIngreso.getInt(1);

            // INSERT DETALLE INGRESO
            String sqlDetalle = """
                INSERT INTO Detalle_Ingreso
                (id_ingreso,id_producto,cantidad,precio_compra,descuento)
                VALUES(?,?,?,?,?)
                """;

            PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
            for (DetalleIngreso detalle : detalles) {
                psDetalle.setInt(1, idIngreso);
                psDetalle.setInt(2, detalle.getIdProducto());
                psDetalle.setInt(3, detalle.getCantidad());
                psDetalle.setDouble(4, detalle.getPrecioCompra());
                psDetalle.setDouble(5, detalle.getDescuento());
                psDetalle.addBatch();
            }
            psDetalle.executeBatch();

            con.commit();
            return true;
        } catch (Exception e) {
            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public ResultSet listarIngresos() {
        try {
            Connection con = Conexion.conectar();
            String sql = """
            SELECT
                i.id_ingreso,
                i.tipo_comprobante,
                i.serie_comprobante,
                i.numero_comprobante,
                i.fecha_ingreso,
                i.igv,
                pr.nombre_proveedor,
                CONCAT(p.nombre, ' ', p.apellido_paterno) AS empleado
            FROM Ingreso i
            INNER JOIN Proveedor pr
                ON i.id_proveedor = pr.id_proveedor
            INNER JOIN Empleado e
                ON i.id_empleado = e.id_empleado
            INNER JOIN Persona p
                ON e.id_persona = p.id_persona
            ORDER BY i.id_ingreso
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResultSet obtenerDetalleIngreso(int idIngreso) {
        try {
            Connection con = Conexion.conectar();
            String sql = """
            SELECT
                p.nombre_producto,
                di.cantidad,
                di.precio_compra,
                di.descuento,
                (di.cantidad * di.precio_compra - di.descuento) AS subtotal
            FROM Detalle_Ingreso di
            INNER JOIN Producto p
                ON di.id_producto = p.id_producto
            WHERE di.id_ingreso = ?
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idIngreso);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean eliminarIngreso(int idIngreso) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            // DETALLE INGRESO
            String sqlDetalle = """
                DELETE FROM Detalle_Ingreso
                WHERE id_ingreso=?
                """;
            PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
            psDetalle.setInt(1, idIngreso);
            psDetalle.executeUpdate();

            // INGRESO
            String sqlIngreso = """
                DELETE FROM Ingreso
                WHERE id_ingreso=?
                """;
            PreparedStatement psIngreso = con.prepareStatement(sqlIngreso);
            psIngreso.setInt(1, idIngreso);
            psIngreso.executeUpdate();

            con.commit();
            return true;
        } catch (Exception e) {
            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
