
/**
 * Robot que nunca retrocede - solo se mueve hacia adelante desde su spawn
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
package silkRoad;
public class NeverBackRobot extends Robot {
    private int farthestLocation;
    
    public NeverBackRobot(int location, int spawn) {
        super(location, spawn);
        this.type = "neverback";
        this.farthestLocation = Math.max(location, spawn);
        
        // Cambiar color para identificar como neverback
        this.visual.changeColor("purple");
    }
    
    @Override
    public boolean canMoveTo(int newLocation) {
        // Solo puede moverse a ubicaciones que no sean menores que su ubicación más lejana
        if (spawn <= newLocation) {
            // Si el spawn está a la izquierda, solo puede moverse a la derecha
            return newLocation >= farthestLocation;
        } else {
            // Si el spawn está a la derecha, solo puede moverse a la izquierda  
            return newLocation <= farthestLocation;
        }
    }
    
    @Override
    public void setLocation(int location) {
        super.setLocation(location);
        // Actualizar la ubicación más lejana alcanzada
        if (spawn <= location) {
            farthestLocation = Math.max(farthestLocation, location);
        } else {
            farthestLocation = Math.min(farthestLocation, location);
        }
    }
}
