package ventanas;

import javax.swing.*;
import java.awt.*;

public class AvatarCircular extends JPanel {

    private Color colorFondo;
    private Image imagen;

    public AvatarCircular(Color colorFondo, String rutaImagen) {
        this.colorFondo = colorFondo;
        setOpaque(false);
        setPreferredSize(new Dimension(90, 90));

        try {
            ImageIcon icono = new ImageIcon(getClass().getResource(rutaImagen));
            imagen = icono.getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH);
        } catch (Exception e) {
            imagen = null;
        }
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(colorFondo);
        g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);

        if (imagen != null) {
            int x = (getWidth() - 135) / 2;
            int y = (getHeight() - 130) / 2;
            g2.drawImage(imagen, x, y, this);
        }

        g2.dispose();
    }
}