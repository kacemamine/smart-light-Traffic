import java.awt.Color;

public class Config {
    public static final int SCREEN_WIDTH = 1000;
    public static final int SCREEN_HEIGHT = 600; // Fenêtre moins haute car 1 seule ligne

    // --- CONFIGURATION SIMPLIFIÉE (2 INTERSECTIONS) ---
    public static final int GRID_ROWS = 1;  // 1 Rue Horizontale
    public static final int GRID_COLS = 2;  // 2 Rues Verticales
    // Résultat = 2 Carrefours côte à côte

    public static final int BLOCK_SIZE = 400; // Grande distance entre les 2 feux

    // --- ROUTE ---
    public static final int LANE_WIDTH = 40;
    public static final int LANE_COUNT = 2;
    public static final int ROAD_WIDTH = LANE_WIDTH * LANE_COUNT * 2;

    // --- TEMPS ---
    public static final int DURATION_GREEN = 5000;
    public static final int DURATION_YELLOW = 2000;
    public static final int FPS = 60;

    // --- COULEURS ---
    public static final Color NEON_CYAN = new Color(0, 255, 255);
    public static final Color NEON_MAGENTA = new Color(255, 0, 255);
    public static final Color NEON_ORANGE = new Color(255, 165, 0);
    public static final Color NEON_YELLOW = new Color(255, 220, 0);
    public static final Color NEON_GREEN = new Color(0, 255, 0);
    public static final Color NEON_RED = new Color(255, 0, 0);

    public static final Color DARK_BG = new Color(20, 20, 25);
    public static final Color ROAD_COLOR = new Color(40, 40, 50);
    public static final Color LINE_COLOR = new Color(70, 70, 80);
}