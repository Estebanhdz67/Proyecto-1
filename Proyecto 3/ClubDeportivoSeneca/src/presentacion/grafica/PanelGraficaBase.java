package presentacion.grafica;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class PanelGraficaBase extends JPanel {
    private String titulo;
    private String tipo;
    private String[] nombres;
    private double[] valores;
    private Color[] colores;

    public PanelGraficaBase(String titulo, String tipo) {
        this.titulo = titulo;
        this.tipo = tipo;
        this.nombres = new String[0];
        this.valores = new double[0];
        this.colores = new Color[]{new Color(32, 85, 142), new Color(39, 156, 136),
                new Color(237, 174, 77), new Color(220, 99, 99), new Color(104, 121, 194), new Color(149, 114, 184)};
        this.setBackground(Color.WHITE);
    }
    public void actualizar(String[] nombres, double[] valores) {
        this.nombres = nombres;
        this.valores = valores;
        this.repaint();
    }
    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int ancho = this.getWidth();
        int alto = this.getHeight();
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.setColor(new Color(26, 50, 82));
        g2d.drawString(this.titulo, 24, 34);
        if (this.nombres.length == 0 || this.valores.length == 0) {
            g2d.setFont(new Font("Arial", Font.PLAIN, 14));
            g2d.drawString("No hay registros suficientes para esta gráfica.", 30, 100);
            return;
        }
        double maximo = 0;
        double total = 0;
        for (double n : this.valores) {
            if (n > maximo) maximo = n;
            if (n > 0) total += n;
        }
        if (this.tipo.equals("pastel")) {
            if (total <= 0) {
                g2d.drawString("No hay resultados registrados.", 30, 100);
                return;
            }
            int tam = Math.min(Math.min(ancho / 2, alto - 110), 290);
            int x = 35;
            int y = 64;
            int anguloInicial = 0;
            for (int i = 0; i < this.valores.length; i++) {
                int angulo = (int)Math.round(360 * this.valores[i] / total);
                if (i == this.valores.length - 1) angulo = 360 - anguloInicial;
                g2d.setColor(this.colores[i % this.colores.length]);
                g2d.fillArc(x, y, tam, tam, anguloInicial, angulo);
                anguloInicial += angulo;
                int lx = tam + 65;
                int ly = 92 + i * 32;
                g2d.fillRect(lx, ly - 12, 13, 13);
                g2d.setColor(new Color(35, 45, 56));
                g2d.setFont(new Font("Arial", Font.PLAIN, 13));
                g2d.drawString(this.nombres[i] + "  " + (int)this.valores[i], lx + 20, ly);
            }
        } else if (this.tipo.equals("barras") || this.tipo.equals("complementaria")) {
            int izquierda = 72;
            int derecha = ancho - 35;
            int arriba = 75;
            int abajo = alto - 85;
            if (abajo <= arriba || derecha <= izquierda) return;
            g2d.setColor(new Color(185, 194, 207));
            g2d.drawLine(izquierda, arriba, izquierda, abajo);
            g2d.drawLine(izquierda, abajo, derecha, abajo);
            int espacio = (derecha - izquierda) / this.valores.length;
            for (int i = 0; i < this.valores.length; i++) {
                int bw = Math.max(5, Math.min(75, espacio - 15));
                int bx = izquierda + i * espacio + (espacio - bw) / 2;
                int bh = maximo > 0 ? (int)((abajo - arriba - 35) * this.valores[i] / maximo) : 0;
                g2d.setColor(this.colores[i % this.colores.length]);
                g2d.fillRoundRect(bx, abajo - bh, bw, bh, 6, 6);
                g2d.setColor(new Color(36, 52, 65));
                g2d.setFont(new Font("Arial", Font.PLAIN, 11));
                g2d.drawString(String.format("%.0f", this.valores[i]), bx, abajo - bh - 8);
                String label = this.nombres[i];
                if (label.length() > 13) label = label.substring(0, 12) + "…";
                g2d.drawString(label, bx, abajo + 20);
            }
        } else if (this.tipo.equals("lineas")) {
            int izquierda = 65;
            int derecha = ancho - 45;
            int arriba = 80;
            int abajo = alto - 85;
            if (abajo <= arriba || derecha <= izquierda) return;
            g2d.setColor(new Color(185, 194, 207));
            g2d.drawLine(izquierda, arriba, izquierda, abajo);
            g2d.drawLine(izquierda, abajo, derecha, abajo);
            int xAnt = -1, yAnt = -1;
            for (int i = 0; i < this.valores.length; i++) {
                int x = izquierda + (this.valores.length == 1 ? (derecha - izquierda)/2 : i * (derecha - izquierda)/(this.valores.length-1));
                int y = maximo > 0 ? abajo - (int)((abajo - arriba - 25)*this.valores[i]/maximo) : abajo;
                g2d.setColor(new Color(37, 105, 174));
                if (xAnt >= 0) g2d.drawLine(xAnt, yAnt, x, y);
                g2d.fillOval(x-5, y-5, 10, 10);
                g2d.setColor(new Color(35, 45, 56));
                g2d.setFont(new Font("Arial", Font.PLAIN, 11));
                g2d.drawString(String.format("%.0f", this.valores[i]), x-10, y-13);
                String label = this.nombres[i];
                if (label.length() > 10) label = label.substring(0, 9) + "…";
                g2d.drawString(label, x-16, abajo+22);
                xAnt = x; yAnt = y;
            }
        }
    }
}
