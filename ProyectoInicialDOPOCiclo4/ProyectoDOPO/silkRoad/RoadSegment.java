package silkRoad;

import Shapes.Rectangle;

/**
 * RoadSegment - Representa un segmento de carretera entre dos puntos
 * 
 * @author (your name) 
 * @version 2.0 (corregida)
 */
public class RoadSegment {
    private Rectangle visual;
    
    /**
     * Constructor que crea un segmento de carretera entre dos puntos
     * @param x1 Coordenada X del primer punto
     * @param y1 Coordenada Y del primer punto
     * @param x2 Coordenada X del segundo punto
     * @param y2 Coordenada Y del segundo punto
     */
    public RoadSegment(int x1, int y1, int x2, int y2) {
        this.visual = new Rectangle();
        this.visual.changeColor("brown");
        
        int dx = x2 - x1;
        int dy = y2 - y1;
        
        if (Math.abs(dx) < 2 && Math.abs(dy) < 2) {
            // Punto único, no dibujar
            this.visual.changeSize(1, 1);
            this.visual.moveTo(x1, y1);
        } else if (x1 == x2) {
            // Segmento vertical
            int height = Math.abs(dy);
            int minY = Math.min(y1, y2);
            this.visual.changeSize(height, 3);
            this.visual.moveTo(x1 - 1, minY);
        } else if (y1 == y2) {
            // Segmento horizontal
            int width = Math.abs(dx);
            int minX = Math.min(x1, x2);
            this.visual.changeSize(3, width);
            this.visual.moveTo(minX, y1 - 1);
        } else {
            // Segmento diagonal
            if (Math.abs(dx) > Math.abs(dy)) {
                // Más horizontal
                int width = Math.abs(dx);
                int minX = Math.min(x1, x2);
                int midY = (y1 + y2) / 2;
                this.visual.changeSize(3, width);
                this.visual.moveTo(minX, midY - 1);
            } else {
                // Más vertical
                int height = Math.abs(dy);
                int minY = Math.min(y1, y2);
                int midX = (x1 + x2) / 2;
                this.visual.changeSize(height, 3);
                this.visual.moveTo(midX - 1, minY);
            }
        }
    }
    
    /**
     * Hace visible el segmento de carretera
     */
    public void makeVisible() {
        visual.makeVisible();
    }
    
    /**
     * Hace invisible el segmento de carretera
     */
    public void makeInvisible() {
        visual.makeInvisible();
    }
}