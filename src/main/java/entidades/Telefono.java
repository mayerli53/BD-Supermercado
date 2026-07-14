package entidades;

public class Telefono {
    private int idTelefono;
    private String area;
    private String numero;
    private String telefonoTipo;

    public Telefono() {
    }

    public int getIdTelefono() {
        return idTelefono;
    }

    public void setIdTelefono(int idTelefono) {
        this.idTelefono = idTelefono;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getTelefonoTipo() {
        return telefonoTipo;
    }

    public void setTelefonoTipo(String telefonoTipo) {
        this.telefonoTipo = telefonoTipo;
    }
}
