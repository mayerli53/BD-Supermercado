package ventanas;

import javax.swing.*;
import java.awt.*;

public class TarjetaRedondeada extends JPanel {

    private Color colorFondo;
    private Color colorBorde;

    public TarjetaRedondeada(Color colorFondo, Color colorBorde) {
        this.colorFondo = colorFondo;
        this.colorBorde = colorBorde;
        setOpaque(false); // necesario para que se vea el redondeado, no un cuadrado detrás
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(colorFondo);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

        g2.setColor(colorBorde);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);

        g2.dispose();
    }
}