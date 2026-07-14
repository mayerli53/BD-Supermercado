package DAO;

import entidades.DetalleVenta;
import entidades.Pago;
import entidades.Venta;
import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

public class VentaDAO {
    public boolean registrarVenta(Venta venta, List<DetalleVenta> detalles) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            // INSERT VENTA
            String sqlVenta = """
                INSERT INTO Venta
                (numero_ticket,fecha_venta,hora_venta,id_cliente,id_empleado)
                VALUES(?,?,?,?,?)
                """;

            PreparedStatement psVenta = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            psVenta.setString(1, venta.getNumeroTicket());
            psVenta.setString(2, venta.getFechaVenta());
            psVenta.setString(3, venta.getHoraVenta());
            psVenta.setInt(4, venta.getIdCliente());
            psVenta.setInt(5, venta.getIdEmpleado());

            psVenta.executeUpdate();
            ResultSet rsVenta = psVenta.getGeneratedKeys();
            rsVenta.next();
            int idVenta = rsVenta.getInt(1);

            // INSERT DETALLE VENTA
            String sqlDetalle = """
                INSERT INTO Detalle_Venta
                (id_venta,id_producto,cantidad_producto,precio_aplicado)
                VALUES(?,?,?,?)
                """;

            for (DetalleVenta detalle : detalles) {
                PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
                psDetalle.setInt(1, idVenta);
                psDetalle.setInt(2, detalle.getIdProducto());
                psDetalle.setInt(3, detalle.getCantidadProducto());
                psDetalle.setDouble(4, detalle.getPrecioAplicado());
                psDetalle.executeUpdate();
            }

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

    public boolean registrarVentaConPago(Venta venta, List<DetalleVenta> detalles, Pago pago) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            // INSERT VENTA
            String sqlVenta = """
            INSERT INTO Venta
            (numero_ticket,fecha_venta,hora_venta,id_cliente,id_empleado)
            VALUES(?,?,?,?,?)
            """;

            PreparedStatement psVenta = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            psVenta.setString(1, venta.getNumeroTicket());
            psVenta.setString(2, venta.getFechaVenta());
            psVenta.setString(3, venta.getHoraVenta());
            psVenta.setInt(4, venta.getIdCliente());
            psVenta.setInt(5, venta.getIdEmpleado());

            psVenta.executeUpdate();
            ResultSet rsVenta = psVenta.getGeneratedKeys();
            rsVenta.next();
            int idVenta = rsVenta.getInt(1);

            // INSERT DETALLE VENTA (con descuento) Y DESCONTAR STOCK
            String sqlDetalle = """
            INSERT INTO Detalle_Venta
            (id_venta,id_producto,cantidad_producto,precio_aplicado)
            VALUES(?,?,?,?)
            """;

            String sqlStock = """
                UPDATE Inventario
                SET stock_actual = stock_actual - ?
                WHERE id_producto = ?
                """;

            for (DetalleVenta detalle : detalles) {
                PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
                psDetalle.setInt(1, idVenta);
                psDetalle.setInt(2, detalle.getIdProducto());
                psDetalle.setInt(3, detalle.getCantidadProducto());
                psDetalle.setDouble(4, detalle.getPrecioAplicado());
                psDetalle.executeUpdate();
                //Verificar stock
                String sqlVerificar = """
                SELECT stock_actual
                FROM Inventario
                WHERE id_producto=?
                """;

                PreparedStatement psVerificar = con.prepareStatement(sqlVerificar);
                psVerificar.setInt(1, detalle.getIdProducto());

                ResultSet rs = psVerificar.executeQuery();

                if(rs.next()){

                    int stock = rs.getInt("stock_actual");

                    if(stock < detalle.getCantidadProducto()){

                        throw new Exception(
                                "No existe suficiente stock del producto ID "
                                        + detalle.getIdProducto());

                    }

                }
                //Descontar stock
                PreparedStatement psStock = con.prepareStatement(sqlStock);
                psStock.setInt(1, detalle.getCantidadProducto());
                psStock.setInt(2, detalle.getIdProducto());
                psStock.executeUpdate();
            }

            // INSERT PAGO
            String sqlPago = """
                INSERT INTO Pago
                (id_venta,tipo_pago,monto_pago,fecha_pago)
                VALUES(?,?,?,?)
                """;

            PreparedStatement psPago = con.prepareStatement(sqlPago);
            psPago.setInt(1, idVenta);
            psPago.setString(2, pago.getTipoPago());
            psPago.setDouble(3, pago.getMontoPago());
            psPago.setString(4, pago.getFechaPago());
            psPago.executeUpdate();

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

    public ResultSet listarVentas() {
        try {
            Connection con = Conexion.conectar();
            String sql = """
            SELECT
                v.id_venta,
                v.numero_ticket,
                v.fecha_venta,
                v.hora_venta,
                CONCAT(p_cli.nombre, ' ', p_cli.apellido_paterno) AS cliente,
                CONCAT(p_emp.nombre, ' ', p_emp.apellido_paterno) AS empleado
            FROM Venta v
            INNER JOIN Cliente c
                ON v.id_cliente = c.id_cliente
            INNER JOIN Persona p_cli
                ON c.id_persona = p_cli.id_persona
            INNER JOIN Empleado e
                ON v.id_empleado = e.id_empleado
            INNER JOIN Persona p_emp
                ON e.id_persona = p_emp.id_persona
            ORDER BY v.id_venta
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResultSet listarVentasPorFecha(String fechaDesde, String fechaHasta) {
        try {
            Connection con = Conexion.conectar();
            String sql = """
            SELECT
                v.id_venta,
                v.numero_ticket,
                v.fecha_venta,
                v.hora_venta,
                CONCAT(p_cli.nombre, ' ', p_cli.apellido_paterno) AS cliente,
                CONCAT(p_emp.nombre, ' ', p_emp.apellido_paterno) AS empleado
            FROM Venta v
            INNER JOIN Cliente c
                ON v.id_cliente = c.id_cliente
            INNER JOIN Persona p_cli
                ON c.id_persona = p_cli.id_persona
            INNER JOIN Empleado e
                ON v.id_empleado = e.id_empleado
            INNER JOIN Persona p_emp
                ON e.id_persona = p_emp.id_persona
            WHERE v.fecha_venta BETWEEN ? AND ?
            ORDER BY v.fecha_venta, v.hora_venta
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, fechaDesde);
            ps.setString(2, fechaHasta);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResultSet obtenerDetalleVenta(int idVenta) {
        try {
            Connection con = Conexion.conectar();
            String sql = """
                    SELECT
                    p.codigo_producto,
                    p.nombre_producto,
                    dv.cantidad_producto,
                    dv.precio_aplicado,
                    (dv.cantidad_producto * dv.precio_aplicado) AS subtotal
                    FROM Detalle_Venta dv
                    INNER JOIN Producto p
                    ON dv.id_producto = p.id_producto
                    WHERE dv.id_venta = ?
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idVenta);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean eliminarVenta(int idVenta) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            // PAGO (depende de la venta)
            String sqlPago = """
                DELETE FROM Pago
                WHERE id_venta=?
                """;
            PreparedStatement psPago = con.prepareStatement(sqlPago);
            psPago.setInt(1, idVenta);
            psPago.executeUpdate();

            // DETALLE VENTA
            String sqlDetalle = """
                DELETE FROM Detalle_Venta
                WHERE id_venta=?
                """;
            PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
            psDetalle.setInt(1, idVenta);
            psDetalle.executeUpdate();

            // VENTA
            String sqlVenta = """
                DELETE FROM Venta
                WHERE id_venta=?
                """;
            PreparedStatement psVenta = con.prepareStatement(sqlVenta);
            psVenta.setInt(1, idVenta);
            psVenta.executeUpdate();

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
    public ResultSet resumenPorTipoPago() {
        ResultSet rs = null;

        try {
            Connection con = Conexion.conectar();

            String sql = """
            SELECT
                tipo_pago,
                COUNT(*) AS cantidad_transacciones,
                SUM(monto_pago) AS total_recaudado
            FROM Pago
            GROUP BY tipo_pago
            ORDER BY total_recaudado DESC
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return rs;
    }
}
