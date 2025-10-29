package silkRoad;
/**
 * SilkRoadContest - Resuelve el problema de la maratón ICPC
 * 
 * Problema: Maximizar ganancias diarias moviendo robots a tiendas
 * Ganancia = valor_tienda - distancia_recorrida
 * 
 * @author (your name) 
 * @version 3.0 - Simplificado para usar el nuevo constructor de SilkRoad
 */
import java.util.*;

public class SilkRoadContest {
    
    /**
     * Resuelve el problema calculando la máxima ganancia diaria
     */
    public static int[] solve(int[][] days) {
        int n = days.length;
        int[] dailyProfits = new int[n];
        
        TreeSet<Integer> robots = new TreeSet<>();
        List<int[]> stores = new ArrayList<>();
        
        for (int i = 0; i < n; i++) {
            int[] day = days[i];
            
            if (day[0] == 1) {
                robots.add(day[1]);
            } else if (day[0] == 2) {
                stores.add(new int[]{day[1], day[2]});
            }
            
            dailyProfits[i] = calculateMaxProfit(new TreeSet<>(robots), new ArrayList<>(stores));
        }
        
        return dailyProfits;
    }
    
    /**
     * Calcula la máxima ganancia permitiendo que robots visiten múltiples tiendas
     * 
     * ALGORITMO CORREGIDO:
     * 1. Ordenar tiendas por valor descendente
     * 2. Para cada tienda, asignar al robot más cercano que AÚN ESTÉ DISPONIBLE
     * 3. Un robot puede ir a múltiples tiendas (no se marca como "usado")
     */
    private static int calculateMaxProfit(TreeSet<Integer> robots, List<int[]> stores) {
        if (robots.isEmpty() || stores.isEmpty()) {
            return 0;
        }

        int totalProfit = 0;
        
        // Ordenar tiendas por valor descendente
        stores.sort((a, b) -> Integer.compare(b[1], a[1]));
        
        // Para cada tienda, encontrar el robot más cercano
        // IMPORTANTE: No eliminamos robots, pueden visitar múltiples tiendas
        for (int[] store : stores) {
            int storeLoc = store[0];
            int storeValue = store[1];
            
            // Buscar el robot más cercano (sin eliminar de la lista)
            Integer leftRobot = robots.floor(storeLoc);
            Integer rightRobot = robots.ceiling(storeLoc);
            
            int leftDist = (leftRobot != null) ? storeLoc - leftRobot : Integer.MAX_VALUE;
            int rightDist = (rightRobot != null) ? rightRobot - storeLoc : Integer.MAX_VALUE;
            
            Integer chosenRobot = null;
            int minDist = Integer.MAX_VALUE;
            
            if (leftDist <= rightDist && leftRobot != null) {
                chosenRobot = leftRobot;
                minDist = leftDist;
            } else if (rightRobot != null) {
                chosenRobot = rightRobot;
                minDist = rightDist;
            }
            
            // Si hay ganancia positiva, asignar
            if (chosenRobot != null && storeValue - minDist > 0) {
                totalProfit += storeValue - minDist;
                // NO eliminamos el robot - puede ir a más tiendas
            }
        }
        
        return totalProfit;
    }
    
    /**
     * Simula la solución visualmente
     */
    public static int[] simulate(int[][] days, boolean slow) {
        SilkRoad road = new SilkRoad(days, true);
        int[] results = road.runMarathonSimulation(slow);
        return results;
    }
    
    public static int[] simulate(int[][] days) {
        return simulate(days, false);
    }
    
    public static int[] simulateQuiet(int[][] days) {
        SilkRoad road = new SilkRoad(days, false);
        return road.runMarathonSimulation(false);
    }
    
    /**
     * Método auxiliar para imprimir el estado actual
     */
    private static void printState(TreeSet<Integer> robots, List<int[]> stores) {
        System.out.println("  Robots: " + robots);
        System.out.print("  Tiendas: [");
        for (int i = 0; i < stores.size(); i++) {
            System.out.print("(" + stores.get(i)[0] + "," + stores.get(i)[1] + ")");
            if (i < stores.size() - 1) System.out.print(", ");
        }
        System.out.println("]");
    }
    
    /**
     * Ejemplo de uso
     */
    public static void main(String[] args) {
        int[][] sampleInput = {
            {1, 20},
            {2, 15, 15},
            {2, 40, 50},
            {1, 50},
            {2, 80, 20},
            {2, 70, 30}
        };
        
        System.out.println("=== RESOLVIENDO PROBLEMA DE LA MARATÓN ===");
        System.out.println();
        
        int[] result = solve(sampleInput);
        
        System.out.println("Resultados esperados: [0, 10, 35, 50, 50, 60]");
        System.out.print("Resultados obtenidos:  [");
        for (int i = 0; i < result.length; i++) {
            System.out.print(result[i]);
            if (i < result.length - 1) System.out.print(", ");
        }
        System.out.println("]");
        System.out.println();
        
        int[] expected = {0, 10, 35, 50, 50, 60};
        boolean correct = Arrays.equals(result, expected);
        System.out.println("¿Resultado correcto? " + (correct ? "✓ SÍ" : "✗ NO"));
        
        if (!correct) {
            System.out.println("\nAnálisis de diferencias:");
            for (int i = 0; i < expected.length; i++) {
                if (result[i] != expected[i]) {
                    System.out.println("Día " + (i+1) + ": esperado " + expected[i] + 
                                     ", obtenido " + result[i]);
                }
            }
        }
    }
}