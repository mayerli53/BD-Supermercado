package ventanas;

import DAO.UsuarioDAO;
import conexion.Conexion;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class LoginFrame extends JFrame {
    private CampoTextoRedondeado userField;
    private CampoPasswordRedondeado passwordField;

    private final Color colorPanelDerecho = new Color(240, 196, 90);
    private final Color colorAvatar = new Color(224, 168, 55);
    private final Color colorBordeCampo = new Color(240, 220, 163);
    private final Color colorBoton = new Color(201, 138, 34);
    private final Color colorTextoOscuro = new Color(107, 79, 15);

    public LoginFrame() {
        setTitle("Login - Sistema de Supermercado");
        setSize(780, 480);        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        add(crearPanelIzquierdo(), BorderLayout.WEST);
        add(crearPanelDerecho(), BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel crearPanelIzquierdo() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(260, 460));
        panel.setBackground(Color.WHITE); // ANTES: colorPanelIzquierdo (amarillo)
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 20, 30, 20));

        JLabel lblLogo = new JLabel();
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        try {
            ImageIcon icono = new ImageIcon(getClass().getResource("/logos/logo.png"));
            Image imagenEscalada = icono.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(imagenEscalada));
        } catch (Exception e) {

        }

        JLabel lblTitulo = new JLabel("Sistema de");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTitulo.setForeground(colorTextoOscuro); // ANTES: Color.WHITE
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo2 = new JLabel("Supermercado");
        lblTitulo2.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTitulo2.setForeground(colorTextoOscuro); // ANTES: Color.WHITE
        lblTitulo2.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblPie = new JLabel("© Universidad NUR");
        lblPie.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPie.setForeground(new Color(150, 130, 90));
        lblPie.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(lblLogo);
        panel.add(Box.createVerticalStrut(20));
        panel.add(lblTitulo);
        panel.add(lblTitulo2);
        panel.add(Box.createVerticalGlue());
        panel.add(lblPie);

        return panel;
    }

    private JPanel crearPanelDerecho() {
        JPanel panel = new JPanel();
        panel.setBackground(colorPanelDerecho);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 60, 50, 60));

        AvatarCircular avatar = new AvatarCircular(Color.WHITE, "/logos/login.png");
        avatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel filaUsuario = crearFilaCampo("/logos/usuario.png");
        userField = new CampoTextoRedondeado(colorBordeCampo);
        userField.setPreferredSize(new Dimension(260, 40));
        userField.setMaximumSize(new Dimension(260, 40));
        filaUsuario.add(userField);

        JPanel filaPassword = crearFilaCampo("/logos/candado.png");
        passwordField = new CampoPasswordRedondeado(colorBordeCampo);
        passwordField.setPreferredSize(new Dimension(260, 40));
        passwordField.setMaximumSize(new Dimension(260, 40));
        filaPassword.add(passwordField);

        BotonRedondeado btnIngresar = new BotonRedondeado("Ingresar", colorBoton);
        btnIngresar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnIngresar.setMaximumSize(new Dimension(310, 42));
        btnIngresar.setPreferredSize(new Dimension(310, 42));
        btnIngresar.addActionListener(e -> login());

        panel.add(Box.createVerticalGlue());
        panel.add(avatar);
        panel.add(Box.createVerticalStrut(30));
        panel.add(filaUsuario);
        panel.add(Box.createVerticalStrut(15));
        panel.add(filaPassword);
        panel.add(Box.createVerticalStrut(25));
        panel.add(btnIngresar);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel crearFilaCampo(String rutaIcono) {
        JPanel fila = new JPanel();
        fila.setOpaque(false);
        fila.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 0));
        fila.setAlignmentX(Component.CENTER_ALIGNMENT);
        fila.setMaximumSize(new Dimension(320, 50));

        JLabel lblIcono = new JLabel();
        lblIcono.setOpaque(true);
        lblIcono.setBackground(Color.WHITE);
        lblIcono.setPreferredSize(new Dimension(40, 40));
        lblIcono.setHorizontalAlignment(SwingConstants.CENTER);

        try {
            ImageIcon icono = new ImageIcon(getClass().getResource(rutaIcono));
            Image imagenEscalada = icono.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            lblIcono.setIcon(new ImageIcon(imagenEscalada));
        } catch (Exception e) {

        }

        fila.add(lblIcono);
        return fila;
    }

    private void login() {
        String usuario = userField.getText();
        String password = String.valueOf(passwordField.getPassword());

        UsuarioDAO dao = new UsuarioDAO();

        if (dao.login(usuario, password)) {
            JOptionPane.showMessageDialog(this, "Bienvenido");
            dispose();
            new FrmMenuPrincipal(usuario);
        } else {
            JOptionPane.showMessageDialog(this, "Usuario incorrecto");
        }
    }

    public static void main(String[] args) {
        new LoginFrame();
    }
}
    
