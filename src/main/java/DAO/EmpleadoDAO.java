package DAO;

import entidades.Direccion;
import entidades.Empleado;
import entidades.Persona;
import entidades.Telefono;
import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class EmpleadoDAO {



    public boolean registrarEmpleado(
            Direccion direccion,
            Telefono telefono,
            Persona persona,
            Empleado empleado) {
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
                id_direccion
                )
                VALUES(?,?,?,?,?,?,?)
                """;

            PreparedStatement psPersona = con.prepareStatement(sqlPersona, Statement.RETURN_GENERATED_KEYS);
            psPersona.setString(1, persona.getNombre());
            psPersona.setString(2, persona.getApellidoPaterno());
            psPersona.setString(3, persona.getApellidoMaterno());
            psPersona.setString(4, persona.getDocumentoIdentidad());
            psPersona.setInt(5, persona.getIdGenero());
            psPersona.setInt(6, idTelefono);
            psPersona.setInt(7, idDireccion);

            psPersona.executeUpdate();
            ResultSet rsPersona = psPersona.getGeneratedKeys();
            rsPersona.next();
            int idPersona = rsPersona.getInt(1);

            // INSERT EMPLEADO
            String sqlEmpleado = """
                INSERT INTO Empleado
                (id_persona,cargo_empleado,turno_empleado)
                VALUES(?,?,?)
                """;

            PreparedStatement psEmpleado = con.prepareStatement(sqlEmpleado);
            psEmpleado.setInt(1, idPersona);
            psEmpleado.setString(2, empleado.getCargoEmpleado());
            psEmpleado.setString(3, empleado.getTurnoEmpleado());
            psEmpleado.executeUpdate();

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

    public boolean modificarEmpleado(
            int idEmpleado,
            int idPersona,
            int idDireccion,
            int idTelefono,
            Direccion direccion,
            Telefono telefono,
            Persona persona,
            Empleado empleado) {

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

            // ACTUALIZAR EMPLEADO
            String sqlEmpleado = """
            UPDATE Empleado
            SET cargo_empleado=?,
                turno_empleado=?
            WHERE id_empleado=?
            """;

            PreparedStatement psEmpleado = con.prepareStatement(sqlEmpleado);

            psEmpleado.setString(1, empleado.getCargoEmpleado());
            psEmpleado.setString(2, empleado.getTurnoEmpleado());
            psEmpleado.setInt(3, idEmpleado);

            psEmpleado.executeUpdate();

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

    public ResultSet listarEmpleados() {
        try {
            Connection con = Conexion.conectar();
            String sql = """
            SELECT
                e.id_empleado,
                p.nombre,
                p.apellido_paterno,
                p.apellido_materno,
                p.documento_identidad,
                e.cargo_empleado,
                e.turno_empleado,
                t.numero
            FROM Empleado e
            INNER JOIN Persona p
                ON e.id_persona = p.id_persona
            INNER JOIN Telefono t
                ON p.id_telefono = t.id_telefono
            ORDER BY e.id_empleado
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public ResultSet obtenerEmpleado(int idEmpleado) {
        try {
            Connection con = Conexion.conectar();
            String sql = """
                    SELECT
                    e.id_empleado,
                    e.cargo_empleado,
                    e.turno_empleado,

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
                    t.numero

                    FROM Empleado e

                    INNER JOIN Persona p
                    ON e.id_persona = p.id_persona

                    INNER JOIN Direccion d
                    ON p.id_direccion = d.id_direccion

                    INNER JOIN Telefono t
                    ON p.id_telefono = t.id_telefono

                    WHERE e.id_empleado = ?
            """;

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idEmpleado);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean eliminarEmpleado(int idEmpleado, int idPersona, int idDireccion, int idTelefono) {
        Connection con = null;
        try {
            con = Conexion.conectar();
            con.setAutoCommit(false);

            // EMPLEADO
            String sqlEmpleado = """
                DELETE FROM Empleado
                WHERE id_empleado=?
                """;

            PreparedStatement psEmpleado = con.prepareStatement(sqlEmpleado);
            psEmpleado.setInt(1, idEmpleado);
            psEmpleado.executeUpdate();

            // PERSONA
            String sqlPersona = """
                DELETE FROM Persona
                WHERE id_persona=?
                """;

            PreparedStatement psPersona = con.prepareStatement(sqlPersona);
            psPersona.setInt(1, idPersona);
            psPersona.executeUpdate();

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
