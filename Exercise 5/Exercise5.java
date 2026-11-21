import javax.swing.*;
import java.awt.*;

public class Exercise5 extends JPanel {

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // 1. Sky Background
        g2d.setColor(new Color(135, 206, 235)); // Sky Blue
        g2d.fillRect(0, 0, width, height);

        // 2. Grass Ground (starts 80% of the way down)
        int grassY = (int) (height * 0.8);
        g2d.setColor(new Color(76, 175, 80)); // Green
        g2d.fillRect(0, grassY, width, height - grassY);

        // 3. Cloud (Left)
        g2d.setColor(Color.WHITE);
        g2d.fillOval(60, 55, 70, 55);
        g2d.fillOval(100, 40, 85, 65);
        g2d.fillOval(150, 55, 70, 55);

        // 4. Sun (Right)
        int sunCenterX = 420;
        int sunCenterY = 75;
        int sunRadius = 40;
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(sunCenterX - sunRadius, sunCenterY - sunRadius, sunRadius * 2, sunRadius * 2);

        // Sun Rays
        int innerRayRadius = 48;
        int outerRayRadius = 70;
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);
            int x1 = sunCenterX + (int) (innerRayRadius * Math.cos(angle));
            int y1 = sunCenterY + (int) (innerRayRadius * Math.sin(angle));
            int x2 = sunCenterX + (int) (outerRayRadius * Math.cos(angle));
            int y2 = sunCenterY + (int) (outerRayRadius * Math.sin(angle));
            g2d.drawLine(x1, y1, x2, y2);
        }

        // 5. House Base (Walls)
        int houseX = 150;
        int houseY = 190;
        int houseW = 200;
        int houseH = 160;
        g2d.setColor(new Color(245, 222, 179)); // Wheat / Beige
        g2d.fillRect(houseX, houseY, houseW, houseH);
        g2d.setColor(Color.BLACK);
        g2d.drawRect(houseX, houseY, houseW, houseH);

        // 6. Roof (Triangle)
        int[] roofX = {130, 250, 370};
        int[] roofY = {190, 95, 190};
        g2d.setColor(new Color(135, 206, 235)); // Matches sky fill
        g2d.fillPolygon(roofX, roofY, 3);
        g2d.setColor(Color.RED); // Red outline
        g2d.drawPolygon(roofX, roofY, 3);

        // 7. Windows (Left and Right)
        drawWindow(g2d, 170, 225, 50, 50);
        drawWindow(g2d, 280, 225, 50, 50);

        // 8. Door (Rounded Rectangle)
        int doorX = 225;
        int doorY = 255;
        int doorW = 50;
        int doorH = 95;
        g2d.setColor(new Color(139, 69, 19)); // Saddle Brown
        g2d.fillRoundRect(doorX, doorY, doorW, doorH, 20, 20);

        // Doorknob
        g2d.setColor(Color.YELLOW);
        g2d.fillOval(doorX + 37, doorY + 45, 8, 8);
    }

    private void drawWindow(Graphics2D g2d, int x, int y, int w, int h) {
        g2d.setColor(Color.WHITE);
        g2d.fillRect(x, y, w, h);
        g2d.setColor(Color.BLACK);
        g2d.drawRect(x, y, w, h);
        // Window panes
        g2d.drawLine(x + w / 2, y, x + w / 2, y + h);
        g2d.drawLine(x, y + h / 2, x + w, y + h / 2);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("House Scene");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            Exercise5 panel = new Exercise5();
            panel.setPreferredSize(new Dimension(500, 400)); // exact drawing area
            frame.add(panel);

            frame.pack(); // sizes the window around the panel
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
