import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.RoundRectangle2D;

public class CityPanel extends JPanel {

    public CityPanel() {
        setBackground(Config.DARK_BG);
        setDoubleBuffered(true);
        new Timer(1000 / Config.FPS, e -> repaint()).start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawCityGrid(g2d); // Nouvelle méthode

        SimulationWorld world = SimulationWorld.getInstance();
        for (TrafficLightAgent light : world.lights) drawLight(g2d, light);
        for (CarAgent car : world.cars) drawCar(g2d, car);
        drawDashboard(g2d, world.cars.size());
    }

    private void drawCityGrid(Graphics2D g2) {
        int gridWidth = (Config.GRID_COLS - 1) * Config.BLOCK_SIZE;
        int gridHeight = (Config.GRID_ROWS - 1) * Config.BLOCK_SIZE;
        int startX = (Config.SCREEN_WIDTH - gridWidth) / 2;
        int startY = (Config.SCREEN_HEIGHT - gridHeight) / 2;
        int w = Config.ROAD_WIDTH;

        // 1. Dessiner l'Asphalte
        g2.setColor(Config.ROAD_COLOR);

        // Rues Verticales
        for (int col = 0; col < Config.GRID_COLS; col++) {
            int x = startX + col * Config.BLOCK_SIZE;
            g2.fillRect(x - w/2, 0, w, Config.SCREEN_HEIGHT);
        }
        // Rues Horizontales
        for (int row = 0; row < Config.GRID_ROWS; row++) {
            int y = startY + row * Config.BLOCK_SIZE;
            g2.fillRect(0, y - w/2, Config.SCREEN_WIDTH, w);
        }

        // 2. Lignes
        g2.setColor(new Color(200, 180, 50)); // Jaune
        g2.setStroke(new BasicStroke(2));

        // Lignes Verticales
        for (int col = 0; col < Config.GRID_COLS; col++) {
            int x = startX + col * Config.BLOCK_SIZE;
            // Double ligne jaune
            g2.drawLine(x - 2, 0, x - 2, Config.SCREEN_HEIGHT);
            g2.drawLine(x + 2, 0, x + 2, Config.SCREEN_HEIGHT);

            // Pointillés des voies
            drawDashedLanes(g2, x, 0, x, Config.SCREEN_HEIGHT, true);
        }

        // Lignes Horizontales
        for (int row = 0; row < Config.GRID_ROWS; row++) {
            int y = startY + row * Config.BLOCK_SIZE;
            g2.drawLine(0, y - 2, Config.SCREEN_WIDTH, y - 2);
            g2.drawLine(0, y + 2, Config.SCREEN_WIDTH, y + 2);

            drawDashedLanes(g2, 0, y, Config.SCREEN_WIDTH, y, false);
        }
        g2.setStroke(new BasicStroke());
    }

    private void drawDashedLanes(Graphics2D g2, int x1, int y1, int x2, int y2, boolean isVertical) {
        Stroke saved = g2.getStroke();
        g2.setColor(Config.LINE_COLOR);
        g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{15, 15}, 0));

        for (int i = 1; i < Config.LANE_COUNT; i++) {
            int offset = i * Config.LANE_WIDTH;
            if (isVertical) {
                g2.drawLine(x1 + offset, y1, x2 + offset, y2);
                g2.drawLine(x1 - offset, y1, x2 - offset, y2);
            } else {
                g2.drawLine(x1, y1 + offset, x2, y2 + offset);
                g2.drawLine(x1, y1 - offset, x2, y2 - offset);
            }
        }
        g2.setStroke(saved);
    }

    // [Garder drawCar, drawLight, drawDashboard inchangés]
    // ...
    private void drawCar(Graphics2D g2, CarAgent car) {
        AffineTransform old = g2.getTransform();
        g2.translate(car.x, car.y);
        g2.rotate(Math.toRadians(car.angle));
        g2.setColor(new Color(car.color.getRed(), car.color.getGreen(), car.color.getBlue(), 60));
        g2.fill(new RoundRectangle2D.Double(-14, -24, 28, 48, 12, 12));
        g2.setColor(car.color);
        g2.fill(new RoundRectangle2D.Double(-10, -20, 20, 40, 8, 8));
        g2.setColor(new Color(255, 255, 255, 100));
        g2.fill(new RoundRectangle2D.Double(-8, -10, 16, 20, 5, 5));
        g2.setColor(Color.WHITE);
        g2.fillRect(-8, -20, 4, 3);
        g2.fillRect(4, -20, 4, 3);
        g2.setColor(new Color(255, 50, 50));
        g2.fillRect(-8, 18, 4, 2);
        g2.fillRect(4, 18, 4, 2);
        g2.setTransform(old);
    }

    private void drawLight(Graphics2D g2, TrafficLightAgent light) {
        Color c;
        if (light.state == 0) c = Config.NEON_GREEN;
        else if (light.state == 1) c = Config.NEON_YELLOW;
        else c = Config.NEON_RED;

        g2.setColor(new Color(20, 20, 25));
        g2.fillOval((int)light.x - 12, (int)light.y - 12, 24, 24); // Un peu plus petit pour la grille

        g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 100));
        g2.fillOval((int)light.x - 18, (int)light.y - 18, 36, 36);

        g2.setColor(c);
        g2.fillOval((int)light.x - 6, (int)light.y - 6, 12, 12);
    }

    private void drawDashboard(Graphics2D g2, int count) {
        int w = 220;
        int x = Config.SCREEN_WIDTH - w - 20;
        g2.setColor(new Color(0, 0, 0, 180));
        g2.fillRoundRect(x, 20, w, 80, 15, 15);
        g2.setColor(Config.NEON_ORANGE);
        g2.setFont(new Font("Consolas", Font.BOLD, 14));
        g2.drawString("SMART CITY GRID", x + 20, 45);
        g2.setColor(Color.WHITE);
        g2.drawString("Agents : " + count, x + 20, 70);
    }
}