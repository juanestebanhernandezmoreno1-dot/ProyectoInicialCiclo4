
/**
 * Write a description of class Robot here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
package silkRoad;

import Shapes.Circle;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;

public class Robot {
    protected final int spawn;
    protected int location;
    protected int tenges;
    protected Circle visual;
    protected static Map<Integer, Color> colorMap = new HashMap<>();
    protected static int colorIndex = 1;
    protected Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW, 
                             Color.MAGENTA, Color.CYAN, Color.ORANGE, Color.PINK};
    protected List<Integer> profitsPerMove;
    protected List<Integer> profitHistory;
    protected int totalProfit;
    protected boolean isRobotVisible = false;
    protected String type;

    public Robot(int location, int spawn) {
        this.location = location;
        this.spawn = spawn;
        this.tenges = 100;
        this.visual = new Circle();
        this.profitsPerMove = new ArrayList<>();
        this.profitHistory = new ArrayList<>();
        this.totalProfit = 0;
        this.type = "normal";
        
        if (!colorMap.containsKey(location)) {
            colorMap.put(location, colors[colorIndex % colors.length]);
            colorIndex++;
        }
        
        this.visual.changeColor(colorToString(colorMap.get(location)));
    }
    
    /**
     * Método para realizar una compra - puede ser sobrescrito por subclases
     */
    public int makePurchase(Store store, int requestedAmount) {
        if (!store.canBuyFrom(this)) {
            return 0;
        }
        
        int purchaseAmount = store.calculatePurchaseAmount(requestedAmount, this);
        
        if (purchaseAmount > 0) {
            this.tenges -= purchaseAmount;
            store.reduceStock(purchaseAmount);
            this.totalProfit += purchaseAmount;
            this.profitHistory.add(purchaseAmount);
        }
        
        return purchaseAmount;
    }
    
    /**
     * Método para determinar si puede moverse a una ubicación
     */
    public boolean canMoveTo(int newLocation) {
        return true; // Por defecto, puede moverse a cualquier lugar
    }
    
    public void blink() {
        if (!isRobotVisible) return;
        
        new Thread(() -> {
            try {
                for (int i = 0; i < 3; i++) {
                    makeInvisible();
                    Thread.sleep(200);
                    makeVisible();
                    Thread.sleep(200);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
    
    public void addProfit(int profit) {
        this.totalProfit += profit;
        this.profitHistory.add(profit);
    }
    
    public List<Integer> getProfitsPerMove() {
        return new ArrayList<>(profitsPerMove);
    }
    
    public int getTotalProfit() {
        return totalProfit;
    }
    
    public List<Integer> getProfitHistory() {
        return new ArrayList<>(profitHistory);
    }
    
    public void goSpawn() {
        this.location = this.spawn;
    }

    public int getSpawn() {
        return spawn;
    }

    public int getLocation() {
        return location;
    }

    public void setLocation(int location) {
        this.location = location;
    }

    public int getTenges() {
        return tenges;
    }

    public void addTenges(int amount) {
        this.tenges += amount;
    }
    
    public String getType() {
        return type;
    }

    public void makeVisible() {
        visual.makeVisible();
        isRobotVisible = true;
    }

    public void makeInvisible() {
        visual.makeInvisible();
        isRobotVisible = false;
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