package silkRoad;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.Before;
import static org.junit.Assert.*;

/**
 * The test class SilkRoadTest.
 *
 * @author  (your name)
 * @version (a version number or a date)
 */
public class SilkRoadTest
{
    private SilkRoad road;
    
    @Before
    public void setUp() {
        road = new SilkRoad(100); // Carretera con longitud 100
        road.makeInvisible(); // Aseguramos modo invisible para pruebas
    }
    
    // Pruebas para placeStore()
    @Test
    public void testPlaceStoreValid() {
        road.placeStore(10, 50);
        assertTrue("Operación debería ser exitosa", road.ok());
        int[][] stores = road.stores();
        assertEquals("Debería haber una tienda", 1, stores.length);
        assertEquals("Ubicación correcta", 10, stores[0][0]);
        assertEquals("Capacidad correcta", 50, stores[0][1]);
    }
    
    @Test
    public void testPlaceStoreInvalidLocationNegative() {
        road.placeStore(-1, 50);
        assertFalse("Operación debería fallar con ubicación negativa", road.ok());
    }
    
    @Test
    public void testPlaceStoreInvalidLocationBeyondLength() {
        road.placeStore(100, 50); // Más allá de la longitud (0-99)
        assertFalse("Operación debería fallar con ubicación fuera de rango", road.ok());
    }
    
    @Test
    public void testPlaceStoreNegativeCapacity() {
        road.placeStore(10, -5);
        assertFalse("Operación debería fallar con capacidad negativa", road.ok());
    }
    
    @Test
    public void testPlaceStoreDuplicateLocation() {
        road.placeStore(10, 50);
        assertTrue("Primera tienda debería colocarse", road.ok());
        road.placeStore(10, 30);
        assertFalse("No debería permitir tienda duplicada", road.ok());
    }
    
    // Pruebas para removeStore()
    @Test
    public void testRemoveStoreValid() {
        road.placeStore(10, 50);
        road.removeStore(10);
        assertTrue("Eliminación debería ser exitosa", road.ok());
        assertEquals("No debería haber tiendas", 0, road.stores().length);
    }
    
    @Test
    public void testRemoveStoreNonExistent() {
        road.removeStore(10);
        assertFalse("No debería eliminar tienda inexistente", road.ok());
    }
    
    // Pruebas para placeRobot()
    @Test
    public void testPlaceRobotValid() {
        road.placeRobot(5);
        assertTrue("Operación debería ser exitosa", road.ok());
        int[][] robots = road.robots();
        assertEquals("Debería haber un robot", 1, robots.length);
        assertEquals("Ubicación correcta", 5, robots[0][0]);
        assertEquals("Tenges iniciales correctos", 100, robots[0][1]);
    }
    
    @Test
    public void testPlaceRobotInvalidLocation() {
        road.placeRobot(100); // Más allá de la longitud
        assertFalse("Operación debería fallar con ubicación inválida", road.ok());
    }
    
    @Test
    public void testPlaceRobotDuplicateLocation() {
        road.placeRobot(10);
        assertTrue("Primer robot debería colocarse", road.ok());
        road.placeRobot(10);
        assertFalse("No debería permitir robot duplicado", road.ok());
    }
    
    // Pruebas para removeRobot()
    @Test
    public void testRemoveRobotValid() {
        road.placeRobot(10);
        road.removeRobot(10);
        assertTrue("Eliminación debería ser exitosa", road.ok());
        assertEquals("No debería haber robots", 0, road.robots().length);
    }
    
    @Test
    public void testRemoveRobotNonExistent() {
        road.removeRobot(10);
        assertFalse("No debería eliminar robot inexistente", road.ok());
    }
    
    // Pruebas para moveRobot()
    @Test
    public void testMoveRobotValid() {
        road.placeRobot(10);
        road.moveRobot(10, 5); // Mover 5 metros
        assertTrue("Movimiento debería ser exitoso", road.ok());
        int[][] robots = road.robots();
        assertEquals("Nueva ubicación correcta", 15, robots[0][0]);
    }
    
    @Test
    public void testMoveRobotToStoreAndBuy() {
        road.placeStore(15, 50);
        road.placeRobot(10);
        road.moveRobot(10, 5); // Mover a la tienda en 15
        assertTrue("Movimiento debería ser exitoso", road.ok());
        
        int[][] robots = road.robots();
        int[][] stores = road.stores();
        
        assertEquals("Robot debería tener menos tenges", 50, robots[0][1]);
        assertEquals("Tienda debería tener menos stock", 0, stores[0][1]);
        assertEquals("Ganancia total correcta", 50, road.profit());
    }
    
    @Test
    public void testMoveRobotBeyondBounds() {
        road.placeRobot(95);
        road.moveRobot(95, 10); // Intentar mover más allá del límite
        assertFalse("No debería moverse fuera de límites", road.ok());
    }
    
    @Test
    public void testMoveNonExistentRobot() {
        road.moveRobot(10, 5);
        assertFalse("No debería mover robot inexistente", road.ok());
    }
    
    // Pruebas para resupplyStores()
    @Test
    public void testResupplyStores() {
        road.placeStore(10, 50);
        road.placeRobot(10);
        road.moveRobot(10, 0); // Comprar de la tienda
        road.resupplyStores();
        
        int[][] stores = road.stores();
        assertEquals("Tienda debería reabastecerse", 50, stores[0][1]);
        assertTrue("Reabastecimiento debería ser exitoso", road.ok());
    }
    
    // Pruebas para returnRobots()
    @Test
    public void testReturnRobots() {
        road.placeRobot(10);
        road.moveRobot(10, 5); // Mover a 15
        road.returnRobots();
        
        int[][] robots = road.robots();
        assertEquals("Robot debería volver a spawn", 10, robots[0][0]);
        assertTrue("Retorno debería ser exitoso", road.ok());
    }
    
    // Pruebas para reboot()
    @Test
    public void testReboot() {
        road.placeStore(10, 50);
        road.placeRobot(10);
        road.moveRobot(10, 0); // Comprar de la tienda
        
        int profitBefore = road.profit();
        road.reboot();
        int profitAfter = road.profit();
        
        assertTrue("Reboot debería ser exitoso", road.ok());
        assertEquals("Ganancia debería resetearse", 0, profitAfter);
        assertTrue("Ganancia después debería ser menor", profitAfter < profitBefore);
    }
    
    // Pruebas para profit()
    @Test
    public void testProfit() {
        assertEquals("Ganancia inicial debería ser 0", 0, road.profit());
        
        road.placeStore(10, 50);
        road.placeRobot(10);
        road.moveRobot(10, 0); // Comprar de la tienda
        
        assertEquals("Ganancia después de compra debería ser 50", 50, road.profit());
    }
    
    // Pruebas para stores()
    @Test
    public void testStoresEmpty() {
        int[][] stores = road.stores();
        assertEquals("No debería haber tiendas inicialmente", 0, stores.length);
    }
    
    @Test
    public void testStoresWithData() {
        road.placeStore(10, 50);
        road.placeStore(20, 30);
        
        int[][] stores = road.stores();
        assertEquals("Debería haber 2 tiendas", 2, stores.length);
    }
    
    // Pruebas para emptiedStores()
    @Test
    public void testEmptiedStores() {
        road.placeStore(10, 50);
        road.placeRobot(10);
        road.moveRobot(10, 0); // Vaciar la tienda
        
        int[][] emptied = road.emptiedStores();
        assertEquals("Debería haber 1 tienda vaciada", 1, emptied.length);
        assertEquals("Tienda vaciada en ubicación 10", 10, emptied[0][0]);
        assertEquals("Debería haberse vaciado 1 vez", 1, emptied[0][1]);
    }
    
    // Pruebas para robots()
    @Test
    public void testRobotsEmpty() {
        int[][] robots = road.robots();
        assertEquals("No debería haber robots inicialmente", 0, robots.length);
    }
    
    @Test
    public void testRobotsWithData() {
        road.placeRobot(10);
        road.placeRobot(20);
        
        int[][] robots = road.robots();
        assertEquals("Debería haber 2 robots", 2, robots.length);
    }
    
    // Pruebas para profitPerMove()
    @Test
    public void testProfitPerMove() {
        road.placeStore(15, 50);
        road.placeRobot(10);
        road.moveRobot(10, 5); // Comprar en la tienda
        
        int[][] profitData = road.profitPerMove();
        assertEquals("Debería haber datos de 1 robot", 1, profitData.length);
        assertEquals("Robot en ubicación 10", 10, profitData[0][0]);
        assertEquals("Ganancia de 50 en el movimiento", 50, profitData[0][1]);
    }
    
    // Pruebas para makeVisible() y makeInvisible()
    @Test
    public void testVisibilityToggle() {
        road.placeStore(10, 50);
        road.placeRobot(10);
        
        // Estas operaciones deberían completarse sin errores
        road.makeVisible();
        road.makeInvisible();
        
        assertTrue("Cambio de visibilidad debería ser exitoso", road.ok());
    }
    
    // Pruebas para finish()
    @Test
    public void testFinish() {
        road.finish();
        // No hay un estado específico para verificar, pero debería ejecutarse sin errores
        assertTrue("Finish debería completarse", true);
    }
    
    // Pruebas para ok()
    @Test
    public void testOkAfterSuccessfulOperation() {
        road.placeStore(10, 50);
        assertTrue("ok() debería ser true después de operación exitosa", road.ok());
    }
    
    @Test
    public void testOkAfterFailedOperation() {
        road.placeStore(-1, 50); // Operación inválida
        assertFalse("ok() debería ser false después de operación fallida", road.ok());
    }
    
    // Pruebas de integración más complejas
    @Test
    public void testMultipleRobotsMultipleStores() {
        // Configurar múltiples tiendas
        road.placeStore(10, 50);
        road.placeStore(20, 30);
        road.placeStore(30, 40);
        
        // Configurar múltiples robots
        road.placeRobot(5);
        road.placeRobot(15);
        road.placeRobot(25);
        
        // Mover robots
        road.moveRobot(5, 5);  // Robot 1 a tienda 10
        road.moveRobot(15, 5); // Robot 2 a tienda 20
        road.moveRobot(25, 5); // Robot 3 a tienda 30
        
        // Verificar estado final
        assertEquals("Ganancia total correcta", 120, road.profit());
        
        int[][] stores = road.stores();
        for (int[] store : stores) {
            assertEquals("Todas las tiendas deberían estar vacías", 0, store[1]);
        }
        
        int[][] robots = road.robots();
        int totalTenges = 0;
        for (int[] robot : robots) {
            totalTenges += robot[1];
        }
        assertEquals("Suma de tenges de robots correcta", 180, totalTenges); // 300 iniciales - 120 de compras
    }
}
