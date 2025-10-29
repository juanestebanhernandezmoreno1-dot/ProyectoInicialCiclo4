package silkRoad;

import Shapes.Canvas;
import Shapes.Circle;

import java.util.*;

/**
 * SilkRoad - Simulación visual con soporte para tipos de robots y tiendas
 * @version 4.0 
 */
public class SilkRoad {
    private final int length;
    private final Map<Integer, Store> stores;
    private final Map<Integer, Robot> robots;
    private boolean visible = true;
    private boolean finished = false;
    private boolean lastOperationOk = true;
    private int totalProfit = 0;
    private Canvas canvas;
    private ProgressBar profitBar;
    private int[][] spiralCoordinates;
    
    // Para modo maratón
    private boolean marathonMode = false;
    private int[][] marathonDays;
    private int maxRealLocation = 0;
    private Map<Integer, Integer> realToVisualMap;

    /**
     * Constructor para simulación normal
     */
    public SilkRoad(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("La longitud debe ser positiva");
        }
        this.length = length;
        this.stores = new TreeMap<>();
        this.robots = new TreeMap<>();
        this.realToVisualMap = new HashMap<>();
        this.canvas = Canvas.getCanvas();
        this.canvas.setVisible(true);
        this.profitBar = new ProgressBar(0, 1000); 
        
        calculateSpiralCoordinates();
        drawRoad();
    }
    
    /**
     * Constructor para el problema de la maratón
     */
    public SilkRoad(int[][] days, boolean visualize) {
        if (days == null || days.length == 0) {
            throw new IllegalArgumentException("Los días no pueden estar vacíos");
        }
        
        this.marathonMode = true;
        this.marathonDays = days;
        this.visible = visualize;
        this.stores = new TreeMap<>();
        this.robots = new TreeMap<>();
        this.realToVisualMap = new HashMap<>();
        
        for (int[] day : days) {
            if (day.length >= 2 && day[1] > maxRealLocation) {
                maxRealLocation = day[1];
            }
        }
        
        this.length = Math.min(80, Math.max(20, days.length * 2));
        
        if (visualize) {
            this.canvas = Canvas.getCanvas();
            this.canvas.setVisible(true);
            
            int maxProfit = estimateMaxProfit(days);
            this.profitBar = new ProgressBar(0, maxProfit);
            
            calculateSpiralCoordinates();
            drawRoad();
        }
    }
    
    /**
     * Coloca una tienda con tipo específico
     */
    public void placeStore(int location, int tenges, String storeType) {
        try {
            checkLocation(location);
            if (tenges < 0) {
                throw new IllegalArgumentException("Los tenges no pueden ser negativos");
            }
            if (stores.containsKey(location)) {
                throw new IllegalStateException("Ya existe una tienda en la ubicación " + location);
            }
            
            Store store;
            switch (storeType.toLowerCase()) {
                case "autonomous":
                    store = new AutonomousStore(location, tenges, tenges);
                    ((AutonomousStore) store).chooseOptimalLocation(robots, length);
                    // Actualizar ubicación si cambió
                    location = store.getLocation();
                    break;
                case "fighter":
                    store = new FighterStore(location, tenges, tenges);
                    break;
                case "normal":
                default:
                    store = new Store(location, tenges, tenges);
                    break;
            }
            
            stores.put(location, store);
            
            if (visible) {
                int[] coords = getSpiralPosition(location);
                store.moveTo(coords[0] - 10, coords[1] - 5);
                store.makeVisible();
            }
            lastOperationOk = true;
        } catch (Exception e) {
            lastOperationOk = false;
            if (visible) showError(e.getMessage());
            throw e;
        }
    }
    
    /**
     * Coloca tienda normal (retrocompatibilidad)
     */
    public void placeStore(int location, int tenges) {
        placeStore(location, tenges, "normal");
    }
    
    /**
     * Coloca un robot con tipo específico
     */
    public void placeRobot(int location, String robotType) {
        try {
            checkLocation(location);
            if (robots.containsKey(location)) {
                throw new IllegalStateException("Ya existe un robot en la ubicación " + location);
            }
            
            Robot robot;
            switch (robotType.toLowerCase()) {
                case "neverback":
                    robot = new NeverBackRobot(location, location);
                    break;
                case "tender":
                    robot = new TenderRobot(location, location);
                    break;
                case "normal":
                default:
                    robot = new Robot(location, location);
                    break;
            }
            
            robots.put(location, robot);
            
            if (visible) {
                int[] coords = getSpiralPosition(location);
                robot.moveTo(coords[0] - 5, coords[1] - 5);
                robot.makeVisible();
            }
            
            lastOperationOk = true;
        } catch (Exception e) {
            lastOperationOk = false;
            if (visible) showError(e.getMessage());
            throw e;
        }
    }
    
    /**
     * Coloca robot normal (retrocompatibilidad)
     */
    public void placeRobot(int location) {
        placeRobot(location, "normal");
    }
    
    /**
     * Mueve un robot específico
     */
    public void moveRobot(int location, int meters) {
        try {
            if (!robots.containsKey(location)) {
                throw new IllegalStateException("No existe un robot en la ubicación inicial " + location);
            }

            Robot robot = robots.get(location);
            int currentLocation = robot.getLocation();
            int newLoc = currentLocation + meters;
            
            // Verificar si el robot puede moverse
            if (!robot.canMoveTo(newLoc)) {
                throw new IllegalArgumentException("Robot tipo " + robot.getType() + 
                    " no puede moverse a la ubicación " + newLoc);
            }
            
            if (newLoc < 0 || (!marathonMode && newLoc >= length)) {
                throw new IllegalArgumentException("Movimiento fuera de los límites");
            }
            
            robot.setLocation(newLoc);
            
            if (visible) {
                int[] coords = getSpiralPosition(newLoc);
                robot.moveTo(coords[0] - 5, coords[1] - 5);
            }
            
            // Realizar transacción si hay tienda
            if (stores.containsKey(newLoc)) {
                Store store = stores.get(newLoc);
                int transactionAmount = Math.min(robot.getTenges(), store.getStock());
                
                // Usar el sistema de tipos
                int actualAmount = robot.makePurchase(store, transactionAmount);
                
                if (actualAmount > 0) {
                    totalProfit += actualAmount;
                    
                    if (profitBar != null) {
                        profitBar.setValue(totalProfit);
                    }
                }
            }
            
            lastOperationOk = true;
        } catch (Exception e) {
            lastOperationOk = false;
            if (visible) showError(e.getMessage());
            throw e;
        }
    }
    
    /**
     * Mueve robots de manera óptima considerando tipos
     */
    public void moveRobotsOptimal() {
        List<Robot> availableRobots = new ArrayList<>(robots.values());
        List<Store> availableStores = new ArrayList<>(stores.values());
        
        availableStores.sort((a, b) -> Integer.compare(b.getStock(), a.getStock()));
        
        for (Robot robot : availableRobots) {
            Store bestStore = null;
            double bestScore = -1;
            int currentLocation = robot.getLocation();
            
            for (Store store : availableStores) {
                if (store.getStock() <= 0) continue;
                
                int storeLocation = store.getLocation();
                if (storeLocation == currentLocation) continue;
                
                // Verificar si el robot puede moverse allí
                if (!robot.canMoveTo(storeLocation)) {
                    continue;
                }
                
                // Verificar si la tienda acepta al robot
                if (!store.canBuyFrom(robot)) {
                    continue;
                }
                
                int distance = Math.abs(storeLocation - currentLocation);
                
                // Calcular ganancia potencial según tipo de robot
                int potentialAmount = Math.min(robot.getTenges(), store.getStock());
                int potentialProfit = (robot instanceof TenderRobot) ? 
                    potentialAmount / 2 : potentialAmount;
                
                double score = (double) potentialProfit / (distance + 1);
                
                if (score > bestScore) {
                    bestScore = score;
                    bestStore = store;
                }
            }
            
            if (bestStore != null && bestScore > 0) {
                int storeLocation = bestStore.getLocation();
                
                robot.setLocation(storeLocation);
                
                if (visible) {
                    int[] coords = getSpiralPosition(storeLocation);
                    robot.moveTo(coords[0] - 5, coords[1] - 5);
                }
                
                // Usar sistema de tipos para la transacción
                int transactionAmount = Math.min(robot.getTenges(), bestStore.getStock());
                int actualAmount = robot.makePurchase(bestStore, transactionAmount);
                
                if (actualAmount > 0) {
                    totalProfit += actualAmount;
                    
                    if (profitBar != null) {
                        profitBar.setValue(totalProfit);
                    }
                }
            }
        }
        
        highlightTopRobot();
    }
    
    // ============ MÉTODOS DE INFORMACIÓN ============
    
    /**
     * Obtiene información de tipos de tiendas
     */
    public String[][] storeTypes() {
        String[][] result = new String[stores.size()][3];
        int i = 0;
        for (Map.Entry<Integer, Store> entry : stores.entrySet()) {
            Store store = entry.getValue();
            result[i][0] = String.valueOf(entry.getKey());
            result[i][1] = String.valueOf(store.getStock());
            result[i][2] = store.getType();
            i++;
        }
        return result;
    }
    
    /**
     * Obtiene información de tipos de robots
     */
    public String[][] robotTypes() {
        String[][] result = new String[robots.size()][3];
        int i = 0;
        for (Map.Entry<Integer, Robot> entry : robots.entrySet()) {
            Robot robot = entry.getValue();
            result[i][0] = String.valueOf(entry.getKey());
            result[i][1] = String.valueOf(robot.getTenges());
            result[i][2] = robot.getType();
            i++;
        }
        return result;
    }
    
    // ============ MÉTODOS ORIGINALES ============
    
    public void removeStore(int location) {
        try {
            checkLocation(location);
            if (!stores.containsKey(location)) {
                throw new IllegalStateException("No existe una tienda en esta ubicación");
            }
            
            Store store = stores.remove(location);
            if (visible) store.makeInvisible();
            lastOperationOk = true;
        } catch (Exception e) {
            lastOperationOk = false;
            if (visible) showError(e.getMessage());
            throw e;
        }
    }
    
    public void removeRobot(int location) {
        try {
            checkLocation(location);
            if (!robots.containsKey(location)) {
                throw new IllegalStateException("No existe un robot en la ubicación " + location);
            }
            
            Robot robot = robots.remove(location);
            if (visible) robot.makeInvisible();
            lastOperationOk = true;
        } catch (Exception e) {
            lastOperationOk = false;
            if (visible) showError(e.getMessage());
            throw e;
        }
    }
    
    public void moveRobots() {
        moveRobotsOptimal();
    }
    
    public void resupplyStores() {
        try {
            for (Store store : stores.values()) {
                store.resupply();
                if (store instanceof AutonomousStore) {
                    ((AutonomousStore) store).resetLocationChoice();
                }
            }
            lastOperationOk = true;
        } catch (Exception e) {
            lastOperationOk = false;
            if (visible) showError(e.getMessage());
            throw e;
        }
    }

    public void returnRobots() {
        try {
            for (Robot robot : robots.values()) {
                robot.goSpawn();
                if (visible) {
                    int[] coords = getSpiralPosition(robot.getLocation());
                    robot.moveTo(coords[0] - 5, coords[1] - 5);
                }
            }
            lastOperationOk = true;
        } catch (Exception e) {
            lastOperationOk = false;
            if (visible) showError(e.getMessage());
            throw e;
        }
    }
    
    public void reboot() {
        try {
            returnRobots();
            resupplyStores();
            totalProfit = 0;
            if (profitBar != null) {
                profitBar.setValue(0);
            }
            lastOperationOk = true;
        } catch (Exception e) {
            lastOperationOk = false;
            if (visible) showError(e.getMessage());
            throw e;
        }
    }
    
    public int profit() {
        return totalProfit;
    }
    
    public int[][] stores() {
        int[][] result = new int[stores.size()][2];
        int i = 0;
        for (Map.Entry<Integer, Store> entry : stores.entrySet()) {
            result[i][0] = entry.getKey();
            result[i][1] = entry.getValue().getStock();
            i++;
        }
        return result;
    }
    
    public int[][] emptiedStores() {
        Map<Integer, Integer> emptyCounts = new TreeMap<>();
        for (Store store : stores.values()) {
            emptyCounts.put(store.getLocation(), store.getEmptyCount());
        }
        
        int[][] result = new int[emptyCounts.size()][2];
        int i = 0;
        for (Map.Entry<Integer, Integer> entry : emptyCounts.entrySet()) {
            result[i][0] = entry.getKey();
            result[i][1] = entry.getValue();
            i++;
        }
        return result;
    }
    
    public int[][] robots() {
        int[][] result = new int[robots.size()][2];
        int i = 0;
        for (Map.Entry<Integer, Robot> entry : robots.entrySet()) {
            result[i][0] = entry.getKey();
            result[i][1] = entry.getValue().getTenges();
            i++;
        }
        return result;
    }
    
    public int[][] profitPerMove() {
        int[][] result = new int[robots.size()][];
        int i = 0;
        for (Map.Entry<Integer, Robot> entry : robots.entrySet()) {
            List<Integer> profits = entry.getValue().getProfitHistory();
            result[i] = new int[1 + profits.size()];
            result[i][0] = entry.getKey();
            for (int j = 0; j < profits.size(); j++) {
                result[i][j + 1] = profits.get(j);
            }
            i++;
        }
        return result;
    }
    
    public void makeVisible() {
        this.visible = true;
        
        if (!marathonMode) {
            drawRoad();
        }
        
        for (Store store : stores.values()) {
            int loc = marathonMode ? getVisualLocation(store.getLocation()) : store.getLocation();
            int[] coords = getSpiralPosition(loc);
            store.moveTo(coords[0] - 10, coords[1] - 5);
            store.makeVisible();
        }
        
        for (Robot robot : robots.values()) {
            int loc = robot.getLocation();
            int[] coords = getSpiralPosition(loc);
            robot.moveTo(coords[0] - 5, coords[1] - 5);
            robot.makeVisible();
        }
        
        if (profitBar != null) {
            profitBar.makeVisible();
        }
    }

    public void makeInvisible() {
        this.visible = false;
        for (Store store : stores.values()) {
            store.makeInvisible();
        }
        for (Robot robot : robots.values()) {
            robot.makeInvisible();
        }
        if (profitBar != null) {
            profitBar.makeInvisible();
        }
    }
    
    public void finish() {
        this.finished = true;
        if (canvas != null) {
            canvas.setVisible(false);
        }
    }

    public boolean ok() {
        return lastOperationOk;
    }
    
    // ============ MÉTODOS MARATÓN ============
    
    public int[] runMarathonSimulation(boolean slowMode) {
        if (!marathonMode) {
            throw new IllegalStateException("Este método solo está disponible en modo maratón");
        }
        
        int n = marathonDays.length;
        int[] dailyProfits = new int[n];
        
        TreeSet<Integer> realRobots = new TreeSet<>();
        List<int[]> realStores = new ArrayList<>();
        
        System.out.println("=== SIMULACIÓN DE LA RUTA DE LA SEDA ===");
        System.out.println("Días totales: " + n);
        System.out.println();
        
        for (int i = 0; i < n; i++) {
            System.out.println("=== DÍA " + (i + 1) + " ===");
            
            int[] day = marathonDays[i];
            
            if (day[0] == 1) {
                int realLoc = day[1];
                realRobots.add(realLoc);
                
                System.out.println("Robot en ubicación: " + realLoc);
                
                if (visible) {
                    int visualLoc = getVisualLocation(realLoc);
                    try {
                        placeRobotInternal(visualLoc, realLoc);
                    } catch (Exception e) {
                        System.err.println("Error: " + e.getMessage());
                    }
                }
                
            } else if (day[0] == 2) {
                int realLoc = day[1];
                int value = day[2];
                realStores.add(new int[]{realLoc, value});
                
                System.out.println("Tienda en ubicación: " + realLoc + " con " + value + " tenges");
                
                if (visible) {
                    int visualLoc = getVisualLocation(realLoc);
                    try {
                        placeStoreInternal(visualLoc, realLoc, value);
                    } catch (Exception e) {
                        System.err.println("Error: " + e.getMessage());
                    }
                }
            }
            
            dailyProfits[i] = calculateMaxProfitMarathon(
                new TreeSet<>(realRobots), 
                new ArrayList<>(realStores)
            );
            
            totalProfit = dailyProfits[i];
            
            System.out.println("Ganancia máxima: " + dailyProfits[i]);
            System.out.println();
            
            if (visible) {
                visualizeOptimalMoves(realRobots, realStores);
                
                if (profitBar != null) {
                    profitBar.setValue(dailyProfits[i]);
                }
                
                if (slowMode) {
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                
                rebootMarathon();
            }
        }
        
        System.out.println("=== SIMULACIÓN COMPLETADA ===");
        return dailyProfits;
    }
    
    private int getVisualLocation(int realLocation) {
        if (!realToVisualMap.containsKey(realLocation)) {
            int visualLoc;
            if (maxRealLocation == 0) {
                visualLoc = 0;
            } else {
                visualLoc = (int)((double)realLocation / maxRealLocation * (length - 1));
            }
            visualLoc = Math.max(0, Math.min(length - 1, visualLoc));
            realToVisualMap.put(realLocation, visualLoc);
        }
        return realToVisualMap.get(realLocation);
    }
    
    private void placeStoreInternal(int visualLoc, int realLoc, int tenges) {
        Store store = new Store(visualLoc, tenges, tenges);
        stores.put(realLoc, store);
        
        if (visible) {
            int[] coords = getSpiralPosition(visualLoc);
            store.moveTo(coords[0] - 10, coords[1] - 5);
            store.makeVisible();
        }
    }
    
    private void placeRobotInternal(int visualLoc, int realLoc) {
        Robot robot = new Robot(visualLoc, visualLoc);
        robots.put(realLoc, robot);
        
        if (visible) {
            int[] coords = getSpiralPosition(visualLoc);
            robot.moveTo(coords[0] - 5, coords[1] - 5);
            robot.makeVisible();
        }
    }
    
    private int calculateMaxProfitMarathon(TreeSet<Integer> robotLocs, List<int[]> storeLocs) {
        if (robotLocs.isEmpty() || storeLocs.isEmpty()) {
            return 0;
        }

        int maxProfit = 0;
        TreeSet<Integer> availableRobots = new TreeSet<>(robotLocs);
        
        storeLocs.sort((a, b) -> Integer.compare(b[1], a[1]));
        
        for (int[] store : storeLocs) {
            int storeLoc = store[0];
            int storeValue = store[1];
            
            Integer leftRobot = availableRobots.floor(storeLoc);
            Integer rightRobot = availableRobots.ceiling(storeLoc);
            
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
            
            if (chosenRobot != null && storeValue - minDist > 0) {
                maxProfit += storeValue - minDist;
                availableRobots.remove(chosenRobot);
                
                if (availableRobots.isEmpty()) {
                    break;
                }
            }
        }
        
        return maxProfit;
    }
    
    private void visualizeOptimalMoves(TreeSet<Integer> robotLocs, List<int[]> storeLocs) {
        if (!visible || robotLocs.isEmpty() || storeLocs.isEmpty()) return;
        
        TreeSet<Integer> availableRobots = new TreeSet<>(robotLocs);
        storeLocs.sort((a, b) -> Integer.compare(b[1], a[1]));
        
        for (int[] store : storeLocs) {
            int realStoreLoc = store[0];
            int storeValue = store[1];
            
            Integer leftRobot = availableRobots.floor(realStoreLoc);
            Integer rightRobot = availableRobots.ceiling(realStoreLoc);
            
            int leftDist = (leftRobot != null) ? realStoreLoc - leftRobot : Integer.MAX_VALUE;
            int rightDist = (rightRobot != null) ? rightRobot - realStoreLoc : Integer.MAX_VALUE;
            
            Integer chosenRobot = null;
            int minDist = Integer.MAX_VALUE;
            
            if (leftDist <= rightDist && leftRobot != null) {
                chosenRobot = leftRobot;
                minDist = leftDist;
            } else if (rightRobot != null) {
                chosenRobot = rightRobot;
                minDist = rightDist;
            }
            
            if (chosenRobot != null && storeValue - minDist > 0) {
                Robot robot = robots.get(chosenRobot);
                if (robot != null) {
                    int visualStoreLoc = getVisualLocation(realStoreLoc);
                    int[] coords = getSpiralPosition(visualStoreLoc);
                    robot.moveTo(coords[0] - 5, coords[1] - 5);
                }
                
                availableRobots.remove(chosenRobot);
                
                if (availableRobots.isEmpty()) break;
            }
        }
    }
    
    private void rebootMarathon() {
        for (Store store : stores.values()) {
            store.resupply();
        }
        
        for (Map.Entry<Integer, Robot> entry : robots.entrySet()) {
            Robot robot = entry.getValue();
            robot.goSpawn();
            if (visible) {
                int visualLoc = robot.getSpawn();
                int[] coords = getSpiralPosition(visualLoc);
                robot.moveTo(coords[0] - 5, coords[1] - 5);
            }
        }
    }
    
    private int estimateMaxProfit(int[][] days) {
        int estimate = 0;
        for (int[] day : days) {
            if (day[0] == 2) {
                estimate += day[2];
            }
        }
        return Math.max(1000, estimate);
    }
    
    // ============ MÉTODOS DE VISUALIZACIÓN ============
    
    private void calculateSpiralCoordinates() {
        spiralCoordinates = new int[length][2];
        
        int centerX = 300;
        int centerY = 300;
        int stepSize = 30;
        
        int x = 0, y = 0;
        int direction = 0;
        int stepsInSegment = 1;
        int stepsTaken = 0;
        int segmentsCompleted = 0;
    
        for (int i = 0; i < length; i++) {
            spiralCoordinates[i][0] = centerX + x;
            spiralCoordinates[i][1] = centerY + y;
    
            switch (direction) {
                case 0: x += stepSize; break;
                case 1: y += stepSize; break;
                case 2: x -= stepSize; break;
                case 3: y -= stepSize; break;
            }
    
            stepsTaken++;
    
            if (stepsTaken >= stepsInSegment) {
                stepsTaken = 0;
                direction = (direction + 1) % 4;
                segmentsCompleted++;
                
                if (segmentsCompleted % 2 == 0) {
                    stepsInSegment++;
                }
            }
        }
    }
    
    public int[] getSpiralPosition(int position) {
        if (position < 0 || position >= length) {
            return calculateDynamicPosition(position);
        }
        return spiralCoordinates[position];
    }
    
    private int[] calculateDynamicPosition(int position) {
        if (position < 0) {
            return new int[]{300, 300};
        }
        
        int centerX = 300;
        int centerY = 300;
        int stepSize = 25;
        
        int x = 0, y = 0;
        int direction = 0;
        int stepsInSegment = 1;
        int stepsTaken = 0;
        int segmentsCompleted = 0;

        for (int i = 0; i <= position; i++) {
            if (i == position) {
                return new int[]{centerX + x, centerY + y};
            }

            switch (direction) {
                case 0: x += stepSize; break;
                case 1: y += stepSize; break;
                case 2: x -= stepSize; break;
                case 3: y -= stepSize; break;
            }

            stepsTaken++;

            if (stepsTaken >= stepsInSegment) {
                stepsTaken = 0;
                direction = (direction + 1) % 4;
                segmentsCompleted++;
                if (segmentsCompleted % 2 == 0) {
                    stepsInSegment++;
                }
            }
        }
        return new int[]{centerX, centerY};
    }

    private void drawRoad() {
        if (!visible || length < 2) return;
        
        int maxSegments = Math.min(length - 1, 80);
        for (int i = 0; i < maxSegments; i++) {
            int[] start = getSpiralPosition(i);
            int[] end = getSpiralPosition(i + 1);
            
            try {
                RoadSegment segment = new RoadSegment(start[0], start[1], end[0], end[1]);
                segment.makeVisible();
            } catch (Exception e) {
                System.err.println("Error dibujando segmento: " + e.getMessage());
            }
        }
        
        for (int i = 0; i < Math.min(length, 80); i += 5) {
            int[] pos = getSpiralPosition(i);
            
            try {
                Circle roadMarker = new Circle();
                roadMarker.changeColor("yellow");
                roadMarker.changeSize(6);
                roadMarker.moveTo(pos[0] - 3, pos[1] - 3);
                roadMarker.makeVisible();
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }
    }
    
    private void checkLocation(int location) {
        if (marathonMode) {
            if (location < 0) {
                throw new IllegalArgumentException("Ubicación no válida: " + location);
            }
        } else {
            if (location < 0 || location >= length) {
                throw new IllegalArgumentException("Ubicación fuera de límites: " + location);
            }
        }
    }

    private void showError(String message) {
        System.err.println("Error: " + message);
    }
    
    private void highlightTopRobot() {
        Robot topRobot = null;
        int maxProfit = -1;
        
        for (Robot robot : robots.values()) {
            if (robot.getTotalProfit() > maxProfit) {
                maxProfit = robot.getTotalProfit();
                topRobot = robot;
            }
        }
        
        if (topRobot != null && maxProfit > 0) {
            topRobot.blink();
        }
    }
}