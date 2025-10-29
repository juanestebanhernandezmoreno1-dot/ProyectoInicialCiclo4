package silkRoad;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Tests para SilkRoadContest
 */
public class SilkRoadContestTest {
    
    /**
     * TEST CORREGIDO 2: testSolveSampleInput1
     * Verificar con el algoritmo correcto
     */
    @Test
    public void testSolveSampleInput1() {
        int[][] days = {
            {1, 20},      // Día 1: Robot en 20
            {2, 15, 15},  // Día 2: Tienda en 15 con 15 tenges
            {2, 40, 50},  // Día 3: Tienda en 40 con 50 tenges
            {1, 50},      // Día 4: Robot en 50
            {2, 80, 20},  // Día 5: Tienda en 80 con 20 tenges
            {2, 70, 30}   // Día 6: Tienda en 70 con 30 tenges
        };
        
        int[] result = SilkRoadContest.solve(days);
        int[] expected = {0, 10, 35, 50, 50, 60};
        
        // Verificar cada día individualmente para mejor debugging
        assertEquals(6, result.length, "Debe tener 6 días");
        assertEquals(expected[0], result[0], "Día 1");
        assertEquals(expected[1], result[1], "Día 2");
        assertEquals(expected[2], result[2], "Día 3");
        assertEquals(expected[3], result[3], "Día 4");
        assertEquals(expected[4], result[4], "Día 5");
        assertEquals(expected[5], result[5], "Día 6");
    }
    
    @Test
    public void testSolveEmptyCase() {
        int[][] days = {
            {1, 10},
            {1, 20}
        };
        
        int[] expected = {0, 0};
        int[] result = SilkRoadContest.solve(days);
        
        assertArrayEquals(expected, result);
    }
    
    @Test
    public void testSolveSingleStore() {
        int[][] days = {
            {1, 5},
            {2, 10, 20}
        };
        
        int[] expected = {0, 15};
        int[] result = SilkRoadContest.solve(days);
        
        assertArrayEquals(expected, result);
    }
    
    @Test
    public void testSolveMultipleStores() {
        int[][] days = {
            {1, 0},
            {2, 5, 10},
            {2, 10, 20},
            {2, 15, 30}
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        assertEquals(4, result.length);
        assertTrue(result[3] > 0);
        assertTrue(result[3] <= 60);
    }
    
    @Test
    public void testSolveNoProfitableStores() {
        int[][] days = {
            {1, 0},
            {2, 1000, 10}
        };
        
        int[] expected = {0, 0};
        int[] result = SilkRoadContest.solve(days);
        
        assertArrayEquals(expected, result);
    }
    
    @Test
    public void testSolveExactBreakEven() {
        int[][] days = {
            {1, 0},
            {2, 10, 10}
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        assertEquals(0, result[1]);
    }
    
    @Test
    public void testSolveMultipleRobotsOptimalAssignment() {
        int[][] days = {
            {1, 10},
            {1, 50},
            {2, 15, 30},
            {2, 45, 30}
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        assertTrue(result[3] >= 50);
    }
    
    @Test
    public void testSolveStoreValuePriority() {
        int[][] days = {
            {1, 50},
            {2, 40, 100},
            {2, 60, 20}
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        assertEquals(0, result[0]);
        assertEquals(90, result[1]);
        assertTrue(result[2] <= 90);
    }
    
    @Test
    public void testSolveResupplyBetweenDays() {
        int[][] days = {
            {1, 10},
            {2, 10, 50},
            {1, 20}
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        assertEquals(50, result[1]);
        assertEquals(50, result[2]);
    }
    
    @Test
    public void testMarathonConstructor() {
        int[][] days = {
            {1, 20},
            {2, 15, 15}
        };
        
        assertDoesNotThrow(() -> {
            SilkRoad road = new SilkRoad(days, false);
        });
    }
    
    @Test
    public void testMarathonSimulation() {
        int[][] days = {
            {1, 20},
            {2, 15, 15},
            {2, 40, 50}
        };
        
        SilkRoad road = new SilkRoad(days, false);
        int[] result = road.runMarathonSimulation(false);
        
        assertNotNull(result);
        assertEquals(3, result.length);
        assertEquals(0, result[0]);
        assertTrue(result[1] > 0);
        assertTrue(result[2] >= result[1]);
    }
    
    /**
     * TEST CORREGIDO 1: testMarathonWithLargeLocations
     * Con el algoritmo corregido que permite múltiples visitas
     */
    @Test
    public void testMarathonWithLargeLocations() {
        int[][] days = {
            {1, 100000},
            {2, 50000, 60000},
            {2, 150000, 60000}
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        assertNotNull(result, "El resultado no debe ser null");
        assertEquals(3, result.length, "Debe haber 3 resultados");
        
        // Día 1: Solo robot, sin tiendas → 0
        assertEquals(0, result[0], "Día 1 sin tiendas debe ser 0");
        
        // Día 2: Robot en 100000, tienda en 50000 con 60000 tenges
        // Ganancia = 60000 - 50000 = 10000
        assertEquals(10000, result[1], "Día 2: 60000 - 50000 = 10000");
        
        // Día 3: Robot en 100000, tiendas en 50000 y 150000 (ambas con 60000)
        // El robot puede visitar AMBAS tiendas:
        // Tienda 1 (50000): ganancia = 60000 - 50000 = 10000
        // Tienda 2 (150000): ganancia = 60000 - 50000 = 10000
        // Total = 20000
        assertEquals(20000, result[2], "Día 3: robot visita ambas tiendas = 20000");
    }
    
    @Test
    public void testSimulateQuiet() {
        int[][] days = {
            {1, 10},
            {2, 5, 20}
        };
        
        int[] result = SilkRoadContest.simulateQuiet(days);
        
        assertNotNull(result);
        assertEquals(2, result.length);
        assertEquals(0, result[0]);
        assertEquals(15, result[1]);
    }
    
    @Test
    public void testMarathonModeFlag() {
        int[][] days = {{1, 10}};
        
        SilkRoad road = new SilkRoad(days, false);
        
        assertDoesNotThrow(() -> {
            road.runMarathonSimulation(false);
        });
    }
    
    @Test
    public void testNormalModeDoesNotHaveMarathonMethod() {
        SilkRoad road = new SilkRoad(50);
        
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            road.runMarathonSimulation(false);
        });
        
        assertTrue(exception.getMessage().contains("modo maratón"));
    }
    
    @Test
    public void testSingleDay() {
        int[][] days = {{1, 10}};
        
        int[] result = SilkRoadContest.solve(days);
        
        assertEquals(1, result.length);
        assertEquals(0, result[0]);
    }
    
    @Test
    public void testManyRobotsOneStore() {
        int[][] days = {
            {1, 10},
            {1, 20},
            {1, 30},
            {2, 15, 100}
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        assertEquals(95, result[3]);
    }
    
    @Test
    public void testRobotsAtSameLocation() {
        int[][] days = {
            {1, 10},
            {2, 20, 50}
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        assertEquals(40, result[1]);
    }
    
    @Test
    public void testZeroValueStore() {
        int[][] days = {
            {1, 10},
            {2, 10, 0}
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        assertEquals(0, result[1]);
    }
    
    /**
     * TEST CORREGIDO 2: testStoreAtRobotLocation
     * Cuando el robot y la tienda están en la misma ubicación,
     * la distancia es 0, por lo que ganancia = valor - 0 = valor
     */
    @Test
    public void testStoreAtRobotLocation() {
        int[][] days = {
            {1, 10},
            {2, 10, 50}  // Tienda en misma ubicación que robot
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        // Día 1: Solo robot, sin tiendas
        assertEquals(0, result[0], "Día 1 debe ser 0");
        
        // Día 2: Distancia = 0, ganancia = 50 - 0 = 50
        assertEquals(50, result[1], "Distancia 0 da ganancia = valor completo");
    }
    
    @Test
    public void testCompleteScenario() {
        int[][] days = {
            {1, 0},
            {2, 10, 30},
            {1, 100},
            {2, 90, 25},
            {2, 50, 100}
        };
        
        int[] result = SilkRoadContest.solve(days);
        
        assertEquals(5, result.length);
        assertEquals(0, result[0]);
        assertEquals(20, result[1]);
        assertTrue(result[2] >= 20);
        assertTrue(result[3] >= result[2]);
        assertTrue(result[4] >= result[3]);
    }
    
    @Test
    public void testConsistencyBetweenMethods() {
        int[][] days = {
            {1, 20},
            {2, 15, 15},
            {2, 40, 50}
        };
        
        int[] result1 = SilkRoadContest.solve(days);
        int[] result2 = SilkRoadContest.simulateQuiet(days);
        
        assertArrayEquals(result1, result2);
    }
}
