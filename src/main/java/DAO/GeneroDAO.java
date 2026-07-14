package DAO;

import conexion.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class GeneroDAO {
    public ResultSet listarGeneros() {
        try {
            Connection con = Conexion.conectar();

            String sql = "SELECT * FROM Genero ORDER BY id_genero";

            PreparedStatement ps = con.prepareStatement(sql);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
