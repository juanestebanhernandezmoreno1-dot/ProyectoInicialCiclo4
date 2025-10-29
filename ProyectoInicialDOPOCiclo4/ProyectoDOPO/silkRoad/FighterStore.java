
/**
 * Write a description of class FighterStore here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
package silkRoad;
public class FighterStore extends Store {
    
    public FighterStore(int location, int capacity, int stock) {
        super(location, capacity, stock);
        this.type = "fighter";
        
        // Cambiar color para identificar como tienda fighter
        this.visual.changeColor("orange");
        this.originalColor = "orange";
    }
    
    @Override
    public boolean canBuyFrom(Robot robot) {
        // Solo permite comprar si el robot tiene más dinero que el stock actual
        return robot.getTenges() > this.stock;
    }
    
    @Override
    public int calculatePurchaseAmount(int requestedAmount, Robot robot) {
        if (!canBuyFrom(robot)) {
            return 0; // No puede comprar
        }
        return Math.min(Math.min(robot.getTenges(), this.stock), requestedAmount);
    }
}
