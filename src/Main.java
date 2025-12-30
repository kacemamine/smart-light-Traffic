import jade.core.Profile;
import jade.core.ProfileImpl;
import jade.core.Runtime;
import jade.wrapper.ContainerController;
import javax.swing.JFrame;
import java.util.Random;

public class Main {

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("SmartTraffic - 2 Intersections");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(Config.SCREEN_WIDTH, Config.SCREEN_HEIGHT);
            frame.setResizable(false);
            frame.add(new CityPanel());
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });

        startJade();
    }

    private static void startJade() {
        Runtime rt = Runtime.instance();
        Profile p = new ProfileImpl();
        p.setParameter(Profile.MAIN_HOST, "localhost");
        p.setParameter(Profile.GUI, "false");

        ContainerController cc = rt.createMainContainer(p);

        try {
            int gridWidth = (Config.GRID_COLS - 1) * Config.BLOCK_SIZE;
            int gridHeight = (Config.GRID_ROWS - 1) * Config.BLOCK_SIZE;

            int startX = (Config.SCREEN_WIDTH - gridWidth) / 2;
            int startY = (Config.SCREEN_HEIGHT - gridHeight) / 2;

            int d = (Config.ROAD_WIDTH / 2) + 15;

            // --- 1. GÉNÉRATION DES 2 INTERSECTIONS ---
            for (int row = 0; row < Config.GRID_ROWS; row++) {
                for (int col = 0; col < Config.GRID_COLS; col++) {
                    int cx = startX + col * Config.BLOCK_SIZE;
                    int cy = startY + row * Config.BLOCK_SIZE;

                    String id = "_" + row + "_" + col;

                    cc.createNewAgent("SignalN" + id, "TrafficLightAgent", new Object[]{"N", (double)cx + d, (double)cy + d}).start();
                    cc.createNewAgent("SignalS" + id, "TrafficLightAgent", new Object[]{"S", (double)cx - d, (double)cy - d}).start();
                    cc.createNewAgent("SignalE" + id, "TrafficLightAgent", new Object[]{"E", (double)cx - d, (double)cy + d}).start();
                    cc.createNewAgent("SignalW" + id, "TrafficLightAgent", new Object[]{"W", (double)cx + d, (double)cy - d}).start();
                }
            }

            // --- 2. MOINS DE VOITURES (20 MAX) ---
            String[] dirs = {"N", "S", "E", "W"};
            Random rand = new Random();

            new Thread(() -> {
                try {
                    // On réduit à 20 voitures car il n'y a que 2 carrefours
                    for (int i = 0; i < 20; i++) {
                        String dir = dirs[i % 4];
                        int lane = rand.nextInt(Config.LANE_COUNT);

                        int streetIndex = 0;
                        if (dir.equals("N") || dir.equals("S"))
                            streetIndex = rand.nextInt(Config.GRID_COLS);
                        else
                            streetIndex = rand.nextInt(Config.GRID_ROWS);

                        Object[] carArgs = {dir, lane, streetIndex};
                        cc.createNewAgent("Car_" + i, "CarAgent", carArgs).start();
                        Thread.sleep(500); // Apparition plus lente
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}