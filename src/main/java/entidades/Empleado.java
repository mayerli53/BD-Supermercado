package entidades;

public class Empleado {
    private int idEmpleado;
    private int idPersona;
    private String cargoEmpleado;
    private String turnoEmpleado;

    public Empleado() {
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public int getIdPersona() {
        return idPersona;
    }

    public void setIdPersona(int idPersona) {
        this.idPersona = idPersona;
    }

    public String getCargoEmpleado() {
        return cargoEmpleado;
    }

    public void setCargoEmpleado(String cargoEmpleado) {
        this.cargoEmpleado = cargoEmpleado;
    }

    public String getTurnoEmpleado() {
        return turnoEmpleado;
    }

    public void setTurnoEmpleado(String turnoEmpleado) {
        this.turnoEmpleado = turnoEmpleado;
    }
}
