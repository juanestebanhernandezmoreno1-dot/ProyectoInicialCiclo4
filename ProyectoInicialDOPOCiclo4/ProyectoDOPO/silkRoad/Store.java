/**
 * Clase base para todas las tiendas
 */
package silkRoad;

import Shapes.Rectangle;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

public class Store {
    protected int location;
    protected final int capacity;
    protected int stock;
    protected Rectangle visual;
    protected static Map<Integer, Color> colorMap = new HashMap<>();
    protected static int colorIndex = 0;
    protected Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, 
                             Color.MAGENTA, Color.CYAN, Color.ORANGE, Color.PINK};
    protected int emptyCount;
    protected String originalColor;
    protected String type;

    public Store(int location, int capacity, int stock) {
        this.location = location;
        this.capacity = capacity;
        this.stock = stock;
        this.visual = new Rectangle();
        this.emptyCount = 0;
        this.type = "normal";
        
        if (!colorMap.containsKey(location)) {
            colorMap.put(location, colors[colorIndex % colors.length]);
            colorIndex++;
        }
        this.originalColor = colorToString(colorMap.get(location));
        this.visual.changeColor(originalColor);
    }
    
    /**
     * Método para reducir stock
     */
    public void reduceStock(int amount) {
        int previousStock = this.stock;
        this.stock -= amount;
        
        if (this.stock == 0 && previousStock > 0) {
            emptyCount++;
            updateAppearance();
        }
    }
    
    /**
     * Método para verificar si un robot puede comprar en esta tienda
     */
    public boolean canBuyFrom(Robot robot) {
        return true; // Por defecto, todos pueden comprar
    }
    
    /**
     * Método para calcular la cantidad que se puede comprar
     */
    public int calculatePurchaseAmount(int requestedAmount, Robot robot) {
        return Math.min(Math.min(robot.getTenges(), this.stock), requestedAmount);
    }
    
    public int getEmptyCount() {
        return emptyCount;
    }
    
    public void resupply() {
        this.stock = this.capacity;
        updateAppearance();
    }
    
    protected void updateAppearance() {
        if (this.stock == 0) {
            this.visual.changeColor("gray");
        } else {
            this.visual.changeColor(originalColor);
        }
    }

    public int getLocation() {
        return location;
    }
    
    public void setLocation(int location) {
        this.location = location;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getStock() {
        return stock;
    }
    
    public String getType() {
        return type;
    }

    public void makeVisible() {
        visual.makeVisible();
    }

    public void makeInvisible() {
        visual.makeInvisible();
    }

    public void moveTo(int x, int y) {
        visual.moveTo(x, y);
    }

    protected String colorToString(Color color) {
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.YELLOW)) return "yellow";
        if (color.equals(Color.MAGENTA)) return "magenta";
        if (color.equals(Color.CYAN)) return "cyan";
        if (color.equals(Color.ORANGE)) return "orange";
        if (color.equals(Color.PINK)) return "pink";
        return "black";
    }
}