package silkRoad;

import java.util.Map;

/**
 * Tienda Autónoma - escoge su propia ubicación óptima
 */
public class AutonomousStore extends Store {
    private boolean hasChosenLocation = false;
    
    public AutonomousStore(int suggestedLocation, int capacity, int stock) {
        super(suggestedLocation, capacity, stock);
        this.type = "autonomous";
        // Color distintivo para tiendas autónomas
        this.originalColor = "cyan";
        this.visual.changeColor("cyan");
    }
    
    /**
     * La tienda autónoma puede elegir reubicarse estratégicamente
     * @param robots Mapa de robots disponibles
     * @param roadLength Longitud de la carretera
     */
    public void chooseOptimalLocation(Map<Integer, Robot> robots, int roadLength) {
        if (hasChosenLocation || robots.isEmpty()) {
            return;
        }
        
        // Estrategia: ubicarse cerca del robot con más dinero
        Robot richestRobot = null;
        int maxTenges = -1;
        
        for (Robot robot : robots.values()) {
            if (robot.getTenges() > maxTenges) {
                maxTenges = robot.getTenges();
                richestRobot = robot;
            }
        }
        
        if (richestRobot != null) {
            // Ubicarse a una distancia óptima (no demasiado cerca)
            int optimalDistance = Math.min(10, this.capacity / 10);
            int newLocation = richestRobot.getLocation() + optimalDistance;
            
            // Asegurar que esté dentro de límites
            if (newLocation >= 0 && newLocation < roadLength) {
                this.location = newLocation;
            }
        }
        
        hasChosenLocation = true;
    }
    
    public void resetLocationChoice() {
        hasChosenLocation = false;
    }
    
    @Override
    protected void updateAppearance() {
        if (this.stock == 0) {
            this.visual.changeColor("gray");
        } else {
            this.visual.changeColor("cyan");
        }
    }
}