import jade.core.Agent;
import jade.core.behaviours.TickerBehaviour;

public class TrafficLightAgent extends Agent {
    public double x, y;
    public String direction; // "N", "S", "E", "W"

    // État du feu : 0=VERT, 1=JAUNE, 2=ROUGE
    public int state = 2;

    // Timer interne pour gérer le cycle
    private long cycleTime = 0;
    private long totalCycleDuration;

    @Override
    protected void setup() {
        Object[] args = getArguments();
        if (args != null && args.length == 3) {
            this.direction = (String) args[0];
            this.x = (double) args[1];
            this.y = (double) args[2];

            // Durée totale d'une moitié de cycle (Vert + Jaune)
            long halfCycle = Config.DURATION_GREEN + Config.DURATION_YELLOW;
            this.totalCycleDuration = halfCycle * 2;

            // SYNCHRONISATION
            // N et S commencent au début du cycle (0) -> Vont passer au VERT
            // E et W commencent décalés de halfCycle -> Vont passer au ROUGE
            if (direction.equals("E") || direction.equals("W")) {
                cycleTime = halfCycle;
            } else {
                cycleTime = 0;
            }

            SimulationWorld.getInstance().registerLight(this);

            // Mise à jour rapide (tous les 100ms) pour être précis
            addBehaviour(new TickerBehaviour(this, 100) {
                @Override
                protected void onTick() {
                    updateLightState(100);
                }
            });
        }
    }

    private void updateLightState(long dt) {
        cycleTime = (cycleTime + dt) % totalCycleDuration;

        long phaseGreen = Config.DURATION_GREEN;
        long phaseYellow = Config.DURATION_GREEN + Config.DURATION_YELLOW;

        if (cycleTime < phaseGreen) {
            state = 0; // VERT
        } else if (cycleTime < phaseYellow) {
            state = 1; // JAUNE (Orange)
        } else {
            state = 2; // ROUGE
        }
    }
}