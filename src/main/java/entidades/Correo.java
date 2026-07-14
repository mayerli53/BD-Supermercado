package entidades;

public class Correo {
    private int idCorreo;
    private String email;
    private String emailTipo;

    public Correo() {
    }

    public int getIdCorreo() {
        return idCorreo;
    }

    public void setIdCorreo(int idCorreo) {
        this.idCorreo = idCorreo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmailTipo() {
        return emailTipo;
    }

    public void setEmailTipo(String emailTipo) {
        this.emailTipo = emailTipo;
    }
}
