import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SimulationWorld {
    private static SimulationWorld instance;

    public List<CarAgent> cars = new CopyOnWriteArrayList<>();
    public List<TrafficLightAgent> lights = new CopyOnWriteArrayList<>();

    public static synchronized SimulationWorld getInstance() {
        if (instance == null) instance = new SimulationWorld();
        return instance;
    }

    public void registerCar(CarAgent car) { cars.add(car); }
    public void registerLight(TrafficLightAgent light) { lights.add(light); }
}