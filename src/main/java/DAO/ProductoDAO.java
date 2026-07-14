package DAO;

import entidades.Producto;
import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class ProductoDAO {
    public boolean insertarProducto(Producto producto) {

        String sql = """
            INSERT INTO Producto(
            codigo_producto,
            nombre_producto,
            descripcion_producto,
            precio_producto,
            id_categoria,
            id_catalogo)
            VALUES(?,?,?,?,?,?)
            """;

        try {

            Connection con = Conexion.conectar();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, producto.getCodigoProducto());
            ps.setString(2, producto.getNombreProducto());
            ps.setString(3, producto.getDescripcionProducto());
            ps.setDouble(4, producto.getPrecioProducto());
            ps.setInt(5, producto.getIdCategoria());
            ps.setInt(6, producto.getIdCatalogo());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }
    public ResultSet listarProductos() {

        try {
            Connection con = Conexion.conectar();

            String sql = "SELECT * FROM Producto";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            return ps.executeQuery();

        } catch (Exception e) {

            e.printStackTrace();
            return null;
        }
    }
    public boolean actualizarProducto(Producto producto) {
        String sql = """
            UPDATE Producto
            SET codigo_producto=?,
                nombre_producto=?,
                descripcion_producto=?,
                precio_producto=?,
                id_categoria=?,
                id_catalogo=?
            WHERE id_producto=?
            """;

        try {

            Connection con = Conexion.conectar();

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, producto.getCodigoProducto());
            ps.setString(2, producto.getNombreProducto());
            ps.setString(3, producto.getDescripcionProducto());
            ps.setDouble(4, producto.getPrecioProducto());
            ps.setInt(5, producto.getIdCategoria());
            ps.setInt(6, producto.getIdCatalogo());
            ps.setInt(7, producto.getIdProducto());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }
    public boolean eliminarProducto(int idProducto) {
        String sql = "DELETE FROM Producto WHERE id_producto=?";
        try {
            Connection con = Conexion.conectar();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idProducto);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }

    // Lista productos con categoria, proveedor, stock y ultimo precio de compra
    public ResultSet buscarProductos(String codigo, String nombre, String descripcion, int idCategoria) {
        try {
            Connection con = Conexion.conectar();

            String sql = """
                SELECT
                    pr.id_producto,
                    pr.codigo_producto,
                    pr.nombre_producto,
                    pr.descripcion_producto,
                    pr.precio_producto,
                    pr.id_categoria,
                    pr.id_catalogo,
                    c.nombre_categoria,
                    (SELECT prov.nombre_proveedor
                     FROM Producto_Proveedor pp
                     INNER JOIN Proveedor prov ON pp.id_proveedor = prov.id_proveedor
                     WHERE pp.id_producto = pr.id_producto
                     LIMIT 1) AS proveedor,
                    (SELECT pp2.id_proveedor
                     FROM Producto_Proveedor pp2
                     WHERE pp2.id_producto = pr.id_producto
                     LIMIT 1) AS id_proveedor,
                    (SELECT SUM(i.stock_actual)
                     FROM Inventario i
                     WHERE i.id_producto = pr.id_producto) AS stock_actual,
                    (SELECT MAX(i.punto_reorden)
                     FROM Inventario i
                     WHERE i.id_producto = pr.id_producto) AS stock_minimo,
                    (SELECT di.precio_compra
                     FROM Detalle_Ingreso di
                     INNER JOIN Ingreso ing ON di.id_ingreso = ing.id_ingreso
                     WHERE di.id_producto = pr.id_producto
                     ORDER BY ing.fecha_ingreso DESC
                     LIMIT 1) AS precio_compra
                FROM Producto pr
                INNER JOIN Categoria c ON pr.id_categoria = c.id_categoria
                WHERE pr.codigo_producto LIKE ?
                  AND pr.nombre_producto LIKE ?
                  AND pr.descripcion_producto LIKE ?
                  AND (? = 0 OR pr.id_categoria = ?)
                ORDER BY pr.id_producto
                """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + codigo + "%");
            ps.setString(2, "%" + nombre + "%");
            ps.setString(3, "%" + descripcion + "%");
            ps.setInt(4, idCategoria);
            ps.setInt(5, idCategoria);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResultSet listarProductosDetallado() {
        return buscarProductos("", "", "", 0);
    }

    // Registra producto + proveedor + inventario en una sola transaccion
    public boolean registrarProductoCompleto(Producto producto, int idProveedor, int stock, int stockMinimo) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            String sqlProducto = """
                INSERT INTO Producto
                (codigo_producto,nombre_producto,descripcion_producto,
                precio_producto,id_categoria,id_catalogo)
                VALUES(?,?,?,?,?,?)
                """;

            PreparedStatement psProducto = con.prepareStatement(sqlProducto, Statement.RETURN_GENERATED_KEYS);
            psProducto.setString(1, producto.getCodigoProducto());
            psProducto.setString(2, producto.getNombreProducto());
            psProducto.setString(3, producto.getDescripcionProducto());
            psProducto.setDouble(4, producto.getPrecioProducto());
            psProducto.setInt(5, producto.getIdCategoria());
            psProducto.setInt(6, producto.getIdCatalogo());
            psProducto.executeUpdate();

            ResultSet rsProducto = psProducto.getGeneratedKeys();
            rsProducto.next();
            int idProducto = rsProducto.getInt(1);

            String sqlProveedor = """
                INSERT INTO Producto_Proveedor
                (id_producto,id_proveedor)
                VALUES(?,?)
                """;

            PreparedStatement psProveedor = con.prepareStatement(sqlProveedor);
            psProveedor.setInt(1, idProducto);
            psProveedor.setInt(2, idProveedor);
            psProveedor.executeUpdate();

            String sqlInventario = """
                INSERT INTO Inventario
                (id_producto,stock_actual,punto_reorden,numero_lote,fecha_ingreso)
                VALUES(?,?,?,?,CURDATE())
                """;

            PreparedStatement psInventario = con.prepareStatement(sqlInventario);
            psInventario.setInt(1, idProducto);
            psInventario.setInt(2, stock);
            psInventario.setInt(3, stockMinimo);
            psInventario.setString(4, "L-" + producto.getCodigoProducto());
            psInventario.executeUpdate();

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

    // Actualiza producto + proveedor + stock en una sola transaccion
    public boolean actualizarProductoCompleto(Producto producto, int idProveedor, int stock, int stockMinimo) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            String sqlProducto = """
                UPDATE Producto
                SET codigo_producto=?,
                    nombre_producto=?,
                    descripcion_producto=?,
                    precio_producto=?,
                    id_categoria=?,
                    id_catalogo=?
                WHERE id_producto=?
                """;

            PreparedStatement psProducto = con.prepareStatement(sqlProducto);
            psProducto.setString(1, producto.getCodigoProducto());
            psProducto.setString(2, producto.getNombreProducto());
            psProducto.setString(3, producto.getDescripcionProducto());
            psProducto.setDouble(4, producto.getPrecioProducto());
            psProducto.setInt(5, producto.getIdCategoria());
            psProducto.setInt(6, producto.getIdCatalogo());
            psProducto.setInt(7, producto.getIdProducto());
            psProducto.executeUpdate();

            // se reemplaza el proveedor asignado
            String sqlBorrarProveedor = "DELETE FROM Producto_Proveedor WHERE id_producto=?";
            PreparedStatement psBorrar = con.prepareStatement(sqlBorrarProveedor);
            psBorrar.setInt(1, producto.getIdProducto());
            psBorrar.executeUpdate();

            String sqlProveedor = """
                INSERT INTO Producto_Proveedor
                (id_producto,id_proveedor)
                VALUES(?,?)
                """;
            PreparedStatement psProveedor = con.prepareStatement(sqlProveedor);
            psProveedor.setInt(1, producto.getIdProducto());
            psProveedor.setInt(2, idProveedor);
            psProveedor.executeUpdate();

            String sqlStock = """
                UPDATE Inventario
                SET stock_actual=?, punto_reorden=?
                WHERE id_producto=?
                """;
            PreparedStatement psStock = con.prepareStatement(sqlStock);
            psStock.setInt(1, stock);
            psStock.setInt(2, stockMinimo);
            psStock.setInt(3, producto.getIdProducto());

            // si el producto no tenia inventario, se crea
            if (psStock.executeUpdate() == 0) {
                String sqlInventario = """
                    INSERT INTO Inventario
                    (id_producto,stock_actual,punto_reorden,numero_lote,fecha_ingreso)
                    VALUES(?,?,?,?,CURDATE())
                    """;
                PreparedStatement psInventario = con.prepareStatement(sqlInventario);
                psInventario.setInt(1, producto.getIdProducto());
                psInventario.setInt(2, stock);
                psInventario.setInt(3, stockMinimo);
                psInventario.setString(4, "L-" + producto.getCodigoProducto());
                psInventario.executeUpdate();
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

    // Elimina producto junto a su inventario y proveedor asignado
    public boolean eliminarProductoCompleto(int idProducto) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            PreparedStatement psInventario = con.prepareStatement(
                    "DELETE FROM Inventario WHERE id_producto=?");
            psInventario.setInt(1, idProducto);
            psInventario.executeUpdate();

            PreparedStatement psProveedor = con.prepareStatement(
                    "DELETE FROM Producto_Proveedor WHERE id_producto=?");
            psProveedor.setInt(1, idProducto);
            psProveedor.executeUpdate();

            PreparedStatement psProducto = con.prepareStatement(
                    "DELETE FROM Producto WHERE id_producto=?");
            psProducto.setInt(1, idProducto);
            psProducto.executeUpdate();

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
    public ResultSet top10ProductosMasVendidos() {//suma todas las veces que se vendió cada producto.
        try {
            Connection con = Conexion.conectar();

            String sql = """
            SELECT
                p.codigo_producto,
                p.nombre_producto,
                SUM(dv.cantidad_producto) AS cantidad_vendida
            FROM Detalle_Venta dv
            INNER JOIN Producto p
                ON dv.id_producto = p.id_producto
            GROUP BY p.id_producto, p.codigo_producto, p.nombre_producto
            ORDER BY cantidad_vendida DESC
            LIMIT 10
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public ResultSet productosStockBajo() {
        try {
            Connection con = Conexion.conectar();

            String sql = """
            SELECT
                p.codigo_producto,
                p.nombre_producto,
                i.stock_actual,
                ca.stock_minimo
            FROM Inventario i
            INNER JOIN Producto p
                ON i.id_producto = p.id_producto
            INNER JOIN Catalogo_Almacen ca
                ON p.id_catalogo = ca.id_catalogo
            WHERE i.stock_actual < ca.stock_minimo
            ORDER BY i.stock_actual ASC
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public ResultSet obtenerProductosPorCategoria() {
        try {
            Connection con = Conexion.conectar();

            String sql = """
                SELECT
                    c.nombre_categoria,
                    COUNT(*) AS cantidad
                FROM Producto p
                INNER JOIN Categoria c
                    ON p.id_categoria = c.id_categoria
                GROUP BY c.nombre_categoria
                ORDER BY cantidad DESC
                """;

            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    public ResultSet obtenerProductosPorProveedor() {
        try {
            Connection con = Conexion.conectar();

            String sql = """
            SELECT
                pr.nombre_proveedor,
                COUNT(*) AS cantidad
            FROM Producto_Proveedor pp
            INNER JOIN Proveedor pr
                ON pp.id_proveedor = pr.id_proveedor
            GROUP BY pr.nombre_proveedor
            ORDER BY cantidad DESC
        """;

            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
