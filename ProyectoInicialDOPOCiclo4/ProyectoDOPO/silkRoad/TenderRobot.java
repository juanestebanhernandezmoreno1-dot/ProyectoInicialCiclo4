
/**
 * Write a description of class TenderRobot here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
package silkRoad;
public class TenderRobot extends Robot {
    
    public TenderRobot(int location, int spawn) {
        super(location, spawn);
        this.type = "tender";
        
        // Cambiar color para identificar como tender
        this.visual.changeColor("pink");
    }
    
    @Override
    public int makePurchase(Store store, int requestedAmount) {
        if (!store.canBuyFrom(this)) {
            return 0;
        }
        
        // Tomar solo la mitad de la cantidad solicitada
        int halfAmount = Math.max(1, requestedAmount / 2);
        int purchaseAmount = store.calculatePurchaseAmount(halfAmount, this);
        
        if (purchaseAmount > 0) {
            this.tenges -= purchaseAmount;
            store.reduceStock(purchaseAmount);
            this.totalProfit += purchaseAmount;
            this.profitHistory.add(purchaseAmount);
        }
        
        return purchaseAmount;
    }
}
