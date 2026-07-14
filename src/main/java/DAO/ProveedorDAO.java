package DAO;

import entidades.Correo;
import entidades.Direccion;
import entidades.Persona;
import entidades.Proveedor;
import entidades.Telefono;
import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class ProveedorDAO {
    public boolean registrarProveedor(
            Direccion direccion,
            Telefono telefono,
            Correo correo,
            Persona persona,
            Proveedor proveedor) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            // INSERT DIRECCION
            String sqlDireccion = """
                INSERT INTO Direccion
                (zona,barrio,av_calle,numero_casa)
                VALUES(?,?,?,?)
                """;

            PreparedStatement psDireccion = con.prepareStatement(sqlDireccion, Statement.RETURN_GENERATED_KEYS);
            psDireccion.setString(1, direccion.getZona());
            psDireccion.setString(2, direccion.getBarrio());
            psDireccion.setString(3, direccion.getAvCalle());
            psDireccion.setString(4, direccion.getNumeroCasa());

            psDireccion.executeUpdate();
            ResultSet rsDireccion = psDireccion.getGeneratedKeys();
            rsDireccion.next();
            int idDireccion = rsDireccion.getInt(1);

            // INSERT TELEFONO
            String sqlTelefono = """
                INSERT INTO Telefono
                (area,numero,telefono_tipo)
                VALUES(?,?,?)
                """;

            PreparedStatement psTelefono = con.prepareStatement(sqlTelefono, Statement.RETURN_GENERATED_KEYS);
            psTelefono.setString(1, telefono.getArea());
            psTelefono.setString(2, telefono.getNumero());
            psTelefono.setString(3, telefono.getTelefonoTipo());

            psTelefono.executeUpdate();
            ResultSet rsTelefono = psTelefono.getGeneratedKeys();
            rsTelefono.next();
            int idTelefono = rsTelefono.getInt(1);

            // INSERT CORREO
            String sqlCorreo = """
                INSERT INTO Correo
                (email,email_tipo)
                VALUES(?,?)
                """;

            PreparedStatement psCorreo = con.prepareStatement(sqlCorreo, Statement.RETURN_GENERATED_KEYS);
            psCorreo.setString(1, correo.getEmail());
            psCorreo.setString(2, correo.getEmailTipo());

            psCorreo.executeUpdate();
            ResultSet rsCorreo = psCorreo.getGeneratedKeys();
            rsCorreo.next();
            int idCorreo = rsCorreo.getInt(1);

            // INSERT PERSONA
            String sqlPersona = """
                INSERT INTO Persona
                (
                nombre,
                apellido_paterno,
                apellido_materno,
                documento_identidad,
                id_genero,
                id_telefono,
                id_direccion,
                id_correo
                )
                VALUES(?,?,?,?,?,?,?,?)
                """;

            PreparedStatement psPersona = con.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS);
            psPersona.setString(1, persona.getNombre());
            psPersona.setString(2, persona.getApellidoPaterno());
            psPersona.setString(3, persona.getApellidoMaterno());
            psPersona.setString(4, persona.getDocumentoIdentidad());
            psPersona.setInt(5, persona.getIdGenero());
            psPersona.setInt(6, idTelefono);
            psPersona.setInt(7, idDireccion);
            psPersona.setInt(8, idCorreo);

            psPersona.executeUpdate();
            ResultSet rsPersona = psPersona.getGeneratedKeys();
            rsPersona.next();
            int idPersona = rsPersona.getInt(1);

            // INSERT PROVEEDOR
            String sqlProveedor = """
                INSERT INTO Proveedor
                (nombre_proveedor,id_persona)
                VALUES(?,?)
                """;

            PreparedStatement psProveedor = con.prepareStatement(sqlProveedor);
            psProveedor.setString(1, proveedor.getNombreProveedor());
            psProveedor.setInt(2, idPersona);
            psProveedor.executeUpdate();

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

    public boolean modificarProveedor(
            int idProveedor,
            int idPersona,
            int idDireccion,
            int idTelefono,
            int idCorreo,
            Direccion direccion,
            Telefono telefono,
            Correo correo,
            Persona persona,
            Proveedor proveedor) {

        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            // ACTUALIZAR DIRECCION
            String sqlDireccion = """
            UPDATE Direccion
            SET zona=?,
                barrio=?,
                av_calle=?,
                numero_casa=?
            WHERE id_direccion=?
            """;
            PreparedStatement psDireccion = con.prepareStatement(sqlDireccion);

            psDireccion.setString(1, direccion.getZona());
            psDireccion.setString(2, direccion.getBarrio());
            psDireccion.setString(3, direccion.getAvCalle());
            psDireccion.setString(4, direccion.getNumeroCasa());
            psDireccion.setInt(5, idDireccion);

            psDireccion.executeUpdate();

            // ACTUALIZAR TELEFONO
            String sqlTelefono = """
            UPDATE Telefono
            SET area=?,
                numero=?,
                telefono_tipo=?
            WHERE id_telefono=?
            """;

            PreparedStatement psTelefono = con.prepareStatement(sqlTelefono);

            psTelefono.setString(1, telefono.getArea());
            psTelefono.setString(2, telefono.getNumero());
            psTelefono.setString(3, telefono.getTelefonoTipo());
            psTelefono.setInt(4, idTelefono);

            psTelefono.executeUpdate();

            // ACTUALIZAR CORREO
            String sqlCorreo = """
            UPDATE Correo
            SET email=?,
                email_tipo=?
            WHERE id_correo=?
            """;

            PreparedStatement psCorreo = con.prepareStatement(sqlCorreo);

            psCorreo.setString(1, correo.getEmail());
            psCorreo.setString(2, correo.getEmailTipo());
            psCorreo.setInt(3, idCorreo);

            psCorreo.executeUpdate();

            // ACTUALIZAR PERSONA
            String sqlPersona = """
            UPDATE Persona
            SET nombre=?,
                apellido_paterno=?,
                apellido_materno=?,
                documento_identidad=?,
                id_genero=?
            WHERE id_persona=?
            """;

            PreparedStatement psPersona = con.prepareStatement(sqlPersona);

            psPersona.setString(1, persona.getNombre());
            psPersona.setString(2, persona.getApellidoPaterno());
            psPersona.setString(3, persona.getApellidoMaterno());
            psPersona.setString(4, persona.getDocumentoIdentidad());
            psPersona.setInt(5, persona.getIdGenero());
            psPersona.setInt(6, idPersona);

            psPersona.executeUpdate();

            // ACTUALIZAR PROVEEDOR
            String sqlProveedor = """
            UPDATE Proveedor
            SET nombre_proveedor=?
            WHERE id_proveedor=?
            """;

            PreparedStatement psProveedor = con.prepareStatement(sqlProveedor);

            psProveedor.setString(1, proveedor.getNombreProveedor());
            psProveedor.setInt(2, idProveedor);

            psProveedor.executeUpdate();

            con.commit();
            return true;
        } catch (Exception e) {
            try {
                if (con != null)
                    con.rollback();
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

    public ResultSet listarProveedores() {
        try {
            Connection con = Conexion.conectar();
            String sql = """
            SELECT
                pr.id_proveedor,
                pr.nombre_proveedor,
                p.nombre,
                p.apellido_paterno,
                p.apellido_materno,
                co.email,
                t.numero
            FROM Proveedor pr
            INNER JOIN Persona p
                ON pr.id_persona = p.id_persona
            INNER JOIN Correo co
                ON p.id_correo = co.id_correo
            INNER JOIN Telefono t
                ON p.id_telefono = t.id_telefono
            ORDER BY pr.id_proveedor
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResultSet obtenerProveedor(int idProveedor) {
        try {
            Connection con = Conexion.conectar();
            String sql = """
                    SELECT
                    pr.id_proveedor,
                    pr.nombre_proveedor,

                    p.id_persona,
                    p.nombre,
                    p.apellido_paterno,
                    p.apellido_materno,
                    p.documento_identidad,
                    p.id_genero,

                    d.id_direccion,
                    d.zona,
                    d.barrio,
                    d.av_calle,
                    d.numero_casa,

                    t.id_telefono,
                    t.area,
                    t.numero,

                    co.id_correo,
                    co.email

                    FROM Proveedor pr

                    INNER JOIN Persona p
                    ON pr.id_persona = p.id_persona

                    INNER JOIN Direccion d
                    ON p.id_direccion = d.id_direccion

                    INNER JOIN Telefono t
                    ON p.id_telefono = t.id_telefono

                    INNER JOIN Correo co
                    ON pr.id_correo = co.id_correo

                    WHERE pr.id_proveedor = ?
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idProveedor);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean eliminarProveedor(int idProveedor, int idPersona, int idDireccion, int idTelefono, int idCorreo) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            // PROVEEDOR
            String sqlProveedor = """
                DELETE FROM Proveedor
                WHERE id_proveedor=?
                """;

            PreparedStatement psProveedor = con.prepareStatement(sqlProveedor);
            psProveedor.setInt(1, idProveedor);
            psProveedor.executeUpdate();

            // PERSONA
            String sqlPersona = """
                DELETE FROM Persona
                WHERE id_persona=?
                """;

            PreparedStatement psPersona = con.prepareStatement(sqlPersona);
            psPersona.setInt(1, idPersona);
            psPersona.executeUpdate();

            // CORREO
            String sqlCorreo = """
                DELETE FROM Correo
                WHERE id_correo=?
                """;
            PreparedStatement psCorreo = con.prepareStatement(sqlCorreo);
            psCorreo.setInt(1, idCorreo);
            psCorreo.executeUpdate();

            // TELÉFONO
            String sqlTelefono = """
                DELETE FROM Telefono
                WHERE id_telefono=?
                """;
            PreparedStatement psTelefono = con.prepareStatement(sqlTelefono);
            psTelefono.setInt(1, idTelefono);
            psTelefono.executeUpdate();

            // DIRECCION
            String sqlDireccion = """
                DELETE FROM Direccion
                WHERE id_direccion=?
                """;
            PreparedStatement psDireccion = con.prepareStatement(sqlDireccion);
            psDireccion.setInt(1, idDireccion);
            psDireccion.executeUpdate();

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
