import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;
import java.awt.Color;

public class CarAgent extends Agent {
    public double x, y, speed, maxSpeed;
    public double angle;
    public String direction;
    public int lane;
    public int streetIndex;
    public Color color;

    // Physique IDM
    private final double A_MAX = 0.5;
    private final double B_COMFORT = 2.5;
    private final double MIN_GAP = 25.0;
    private final double TIME_HEADWAY = 1.5;

    @Override
    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length > 0) {
            this.direction = (String) args[0];
            this.lane = (int) args[1];
            if (args.length > 2) this.streetIndex = (int) args[2];
            else this.streetIndex = 0;

            this.maxSpeed = 3.0 + Math.random();
            this.color = (lane == 0) ? Config.NEON_CYAN : Config.NEON_MAGENTA;
            if (Math.random() > 0.85) this.color = Config.NEON_ORANGE;

            initPosition();
            SimulationWorld.getInstance().registerCar(this);

            addBehaviour(new TickerBehaviour(this, 16) {
                @Override
                protected void onTick() {
                    move();
                    checkReset();
                }
            });
        }
    }

    private void initPosition() {
        // Logique de positionnement (inchangée, dépend de Config)
        int gridWidth = (Config.GRID_COLS - 1) * Config.BLOCK_SIZE;
        int gridHeight = (Config.GRID_ROWS - 1) * Config.BLOCK_SIZE;
        int startX = (Config.SCREEN_WIDTH - gridWidth) / 2;
        int startY = (Config.SCREEN_HEIGHT - gridHeight) / 2;

        int laneOffset = (Config.LANE_WIDTH / 2) + (lane * Config.LANE_WIDTH);

        switch (direction) {
            case "S":
                x = startX + (streetIndex * Config.BLOCK_SIZE) - laneOffset;
                y = -100; angle = 180; break;
            case "N":
                x = startX + (streetIndex * Config.BLOCK_SIZE) + laneOffset;
                y = Config.SCREEN_HEIGHT + 100; angle = 0; break;
            case "E":
                x = -100;
                y = startY + (streetIndex * Config.BLOCK_SIZE) + laneOffset; angle = 90; break;
            case "W":
                x = Config.SCREEN_WIDTH + 100;
                y = startY + (streetIndex * Config.BLOCK_SIZE) - laneOffset; angle = 270; break;
        }
        speed = maxSpeed;
    }

    private void move() {
        double distToObstacle = 1000;
        double obstacleSpeed = 0;

        // 1. DÉTECTION DU FEU (CORRIGÉE)
        TrafficLightAgent nextLight = getNextTrafficLight();

        if (nextLight != null) {
            // CORRECTION IMPORTANTE :
            // On calcule la distance AXIALE (le long de la route) et non directe.
            // Cela corrige le problème des voies du milieu.
            double distToLine = getDistanceAlongAxis(nextLight);

            // On s'arrête 40px avant la position du feu (ligne d'arrêt)
            double stopDist = distToLine - 40;

            // Si Rouge (2) ou Orange (1)
            if (nextLight.state != 0) {
                if (stopDist > 0 && stopDist < 250) {
                    if (stopDist < distToObstacle) {
                        distToObstacle = stopDist;
                        obstacleSpeed = 0;
                    }
                }
            }
        }

        // 2. LEADER (Même voie)
        CarAgent leader = getLeader();
        if (leader != null) {
            double d = getDistanceTo(leader.x, leader.y);
            double gap = d - 45;
            if (gap < distToObstacle) {
                distToObstacle = gap;
                obstacleSpeed = leader.speed;
            }
        }

        // 3. IDM Physics
        double safeDist = Math.max(distToObstacle, 0.1);
        double deltaV = speed - obstacleSpeed;
        double sStar = MIN_GAP + speed * TIME_HEADWAY + (speed * deltaV) / (2 * Math.sqrt(A_MAX * B_COMFORT));
        double acc = A_MAX * (1 - Math.pow(speed / maxSpeed, 4) - Math.pow(sStar / safeDist, 2));

        speed += acc;
        if (distToObstacle > 80 && speed < 0.1) speed = 0.5; // Kickstart
        if (speed < 0) speed = 0;

        double rad = Math.toRadians(angle);
        x += Math.sin(rad) * speed;
        y -= Math.cos(rad) * speed;
    }

    // --- NOUVELLES MÉTHODES DE CALCUL ---

    // Calcule la distance uniquement sur l'axe de déplacement
    // Ignore le décalage latéral (voie de gauche/droite)
    private double getDistanceAlongAxis(TrafficLightAgent light) {
        if (direction.equals("N") || direction.equals("S")) {
            // Pour Nord/Sud, seule la distance en Y compte
            return Math.abs(light.y - this.y);
        } else {
            // Pour Est/Ouest, seule la distance en X compte
            return Math.abs(light.x - this.x);
        }
    }

    private TrafficLightAgent getNextTrafficLight() {
        SimulationWorld w = SimulationWorld.getInstance();
        TrafficLightAgent nearest = null;
        double minD = 9999;

        // On définit une tolérance large pour voir les feux même depuis la voie du milieu
        // La route fait LANE_COUNT * LANE_WIDTH * 2 de large.
        double detectionWidth = Config.ROAD_WIDTH + 50;

        for (TrafficLightAgent l : w.lights) {
            if (!l.direction.equals(this.direction)) continue;

            // Est-ce devant moi ?
            boolean isAhead = false;
            switch(direction) {
                case "N": isAhead = l.y < y; break;
                case "S": isAhead = l.y > y; break;
                case "E": isAhead = l.x > x; break;
                case "W": isAhead = l.x < x; break;
            }
            if (!isAhead) continue;

            // Est-ce aligné avec ma route ? (Tolérance augmentée)
            boolean isAligned = false;
            if (direction.equals("N") || direction.equals("S")) {
                // On vérifie l'écart en X
                isAligned = Math.abs(l.x - x) < detectionWidth;
            } else {
                // On vérifie l'écart en Y
                isAligned = Math.abs(l.y - y) < detectionWidth;
            }
            if (!isAligned) continue;

            // On prend le plus proche (distance axiale pour la précision)
            double d = getDistanceAlongAxis(l);
            if (d < minD) {
                minD = d;
                nearest = l;
            }
        }
        return nearest;
    }

    // Calcul de distance Euclidienne standard (pour les voitures entre elles)
    private double getDistanceTo(double tx, double ty) {
        return Math.sqrt(Math.pow(x - tx, 2) + Math.pow(y - ty, 2));
    }

    private CarAgent getLeader() {
        SimulationWorld w = SimulationWorld.getInstance();
        CarAgent best = null;
        double minDist = 1000;
        for (CarAgent other : w.cars) {
            if (other == this || other.lane != this.lane || !other.direction.equals(this.direction)) continue;
            boolean isAhead = false;
            switch(direction) {
                case "N": isAhead = other.y < y; break;
                case "S": isAhead = other.y > y; break;
                case "E": isAhead = other.x > x; break;
                case "W": isAhead = other.x < x; break;
            }
            if (isAhead) {
                double d = getDistanceTo(other.x, other.y);
                if (d < minDist) { minDist = d; best = other; }
            }
        }
        return best;
    }

    private void checkReset() {
        if (x < -200 || x > Config.SCREEN_WIDTH + 200 || y < -200 || y > Config.SCREEN_HEIGHT + 200) {
            initPosition();
        }
    }
}