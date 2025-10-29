package silkRoad;

import Shapes.Rectangle;
/**
 * Write a description of class ProgressBar here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
public class ProgressBar {
    private Rectangle bar;
    private Rectangle background;
    private int maxValue;
    private int currentValue;
    
    public ProgressBar(int initialValue, int maxValue) {
        this.maxValue = maxValue;
        this.currentValue = initialValue;
        
        this.background = new Rectangle();
        this.background.changeSize(20, 200);
        this.background.changeColor("gray");
        this.background.moveTo(400, 20);
        
        this.bar = new Rectangle();
        updateBarWidth();
        this.bar.changeColor("green");
        this.bar.moveTo(400, 20);
    }
    
    public void setValue(int value) {
        this.currentValue = value;
        updateBarWidth();
    }
    
    public void setMaxValue(int maxValue) {
        this.maxValue = maxValue;
        updateBarWidth();
    }
    
    private void updateBarWidth() {
        int width = (int)(200 * ((double)currentValue / Math.max(1, maxValue)));
        width = Math.max(0, Math.min(width, 200)); // Limitar al máximo
        
        this.bar.changeSize(20, width);
        
        // Forzar actualización visual
        if (this.bar != null) {
            this.bar.makeInvisible();
            this.bar.makeVisible();
        }
    }
    
    public void makeVisible() {
        background.makeVisible();
        bar.makeVisible();
    }
    
    public void makeInvisible() {
        background.makeInvisible();
        bar.makeInvisible();
    }
}
