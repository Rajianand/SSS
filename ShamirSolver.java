import java.math.BigInteger;
import java.util.*;

public class ShamirSolver {
    
    
    static class Point {
        BigInteger x, y;
        String originalBase, originalValue;
        
        Point(BigInteger x, BigInteger y, String originalBase, String originalValue) {
            this.x = x;
            this.y = y;
            this.originalBase = originalBase;
            this.originalValue = originalValue;
        }
        
        @Override
        public String toString() {
            return "(" + x + ", " + y + ")";
        }
    }
    
    
    static class Result {
        BigInteger secret;
        List<Integer> wrongPoints;
        int correctCombinations;
        int totalCombinations;
        
        Result(BigInteger secret, List<Integer> wrongPoints, int correctCombinations, int totalCombinations) {
            this.secret = secret;
            this.wrongPoints = wrongPoints;
            this.correctCombinations = correctCombinations;
            this.totalCombinations = totalCombinations;
        }
    }
    
    
    public static BigInteger convertToDecimal(String value, int base) {
        BigInteger result = BigInteger.ZERO;
        BigInteger power = BigInteger.ONE;
        BigInteger baseBI = BigInteger.valueOf(base);
        
        
        for (int i = value.length() - 1; i >= 0; i--) {
            char c = value.charAt(i);
            int digit;
            
            if (c >= '0' && c <= '9') {
                digit = c - '0';
            } else if (c >= 'a' && c <= 'f') {
                digit = c - 'a' + 10;
            } else if (c >= 'A' && c <= 'F') {
                digit = c - 'A' + 10;
            } else {
                throw new IllegalArgumentException("Invalid character '" + c + "' for base " + base);
            }
            
            if (digit >= base) {
                throw new IllegalArgumentException("Digit " + digit + " is invalid for base " + base);
            }
            
            result = result.add(BigInteger.valueOf(digit).multiply(power));
            power = power.multiply(baseBI);
        }
        
        return result;
    }
    

    public static BigInteger lagrangeInterpolation(List<Point> points) {
        BigInteger secret = BigInteger.ZERO;
        
        for (int i = 0; i < points.size(); i++) {
            BigInteger term = points.get(i).y;
            
        
            for (int j = 0; j < points.size(); j++) {
                if (i != j) {
                
                    BigInteger numerator = points.get(j).x.negate();
                    BigInteger denominator = points.get(i).x.subtract(points.get(j).x);
                    
                    term = term.multiply(numerator).divide(denominator);
                }
            }
            
            secret = secret.add(term);
        }
        
        return secret;
    }
    
    
    public static <T> List<List<T>> getCombinations(List<T> list, int k) {
        List<List<T>> combinations = new ArrayList<>();
        generateCombinations(list, k, 0, new ArrayList<>(), combinations);
        return combinations;
    }
    
    private static <T> void generateCombinations(List<T> list, int k, int start, 
                                               List<T> current, List<List<T>> combinations) {
        if (current.size() == k) {
            combinations.add(new ArrayList<>(current));
            return;
        }
        
        for (int i = start; i <= list.size() - (k - current.size()); i++) {
            current.add(list.get(i));
            generateCombinations(list, k, i + 1, current, combinations);
            current.remove(current.size() - 1);
        }
    }
    
    
    public static Result findWrongShares(List<Point> coordinates, int k) {
        List<List<Point>> combinations = getCombinations(coordinates, k);
        Map<BigInteger, List<List<Point>>> secretGroups = new HashMap<>();
        
        
        for (List<Point> combo : combinations) {
            try {
                BigInteger secret = lagrangeInterpolation(combo);
                secretGroups.computeIfAbsent(secret, s -> new ArrayList<>()).add(combo);
            } catch (Exception e) {
                
                continue;
            }
        }
        
        
        BigInteger correctSecret = null;
        List<List<Point>> correctCombinations = null;
        int maxCount = 0;
        
        for (Map.Entry<BigInteger, List<List<Point>>> entry : secretGroups.entrySet()) {
            if (entry.getValue().size() > maxCount) {
                maxCount = entry.getValue().size();
                correctSecret = entry.getKey();
                correctCombinations = entry.getValue();
            }
        }
        
    
        Set<Integer> allPoints = new HashSet<>();
        Set<Integer> correctPoints = new HashSet<>();
        
        for (Point p : coordinates) {
            allPoints.add(p.x.intValue());
        }
        
        for (List<Point> combo : correctCombinations) {
            for (Point p : combo) {
                correctPoints.add(p.x.intValue());
            }
        }
        
        List<Integer> wrongPoints = new ArrayList<>();
        for (Integer point : allPoints) {
            if (!correctPoints.contains(point)) {
                wrongPoints.add(point);
            }
        }
        
        return new Result(correctSecret, wrongPoints, maxCount, combinations.size());
    }
    
    
    public static Result solve(Map<String, Object> testData) {
        @SuppressWarnings("unchecked")
        Map<String, Integer> keys = (Map<String, Integer>) testData.get("keys");
        int n = keys.get("n");
        int k = keys.get("k");
        
        List<Point> coordinates = new ArrayList<>();
        
        
        for (String key : testData.keySet()) {
            if (!key.equals("keys")) {
                @SuppressWarnings("unchecked")
                Map<String, String> point = (Map<String, String>) testData.get(key);
                
                BigInteger x = new BigInteger(key);
                int base = Integer.parseInt(point.get("base"));
                String value = point.get("value");
                BigInteger y = convertToDecimal(value, base);
                
                coordinates.add(new Point(x, y, point.get("base"), value));
            }
        }
        
        System.out.println("Parsed " + coordinates.size() + " coordinates:");
        for (Point p : coordinates) {
            System.out.println("Point " + p.x + ": Base " + p.originalBase + 
                             " value \"" + p.originalValue + "\" → Decimal " + p.y);
        }
        
        return findWrongShares(coordinates, k);
    }
    
    public static void main(String[] args) {
        
        Map<String, Object> testCase1 = new HashMap<>();
        Map<String, Integer> keys1 = new HashMap<>();
        keys1.put("n", 4);
        keys1.put("k", 3);
        testCase1.put("keys", keys1);
        
        Map<String, String> point1 = new HashMap<>();
        point1.put("base", "10");
        point1.put("value", "4");
        testCase1.put("1", point1);
        
        Map<String, String> point2 = new HashMap<>();
        point2.put("base", "2");
        point2.put("value", "111");
        testCase1.put("2", point2);
        
        Map<String, String> point3 = new HashMap<>();
        point3.put("base", "10");
        point3.put("value", "12");
        testCase1.put("3", point3);
        
        Map<String, String> point6 = new HashMap<>();
        point6.put("base", "4");
        point6.put("value", "213");
        testCase1.put("6", point6);
        
    
        Map<String, Object> testCase2 = new HashMap<>();
        Map<String, Integer> keys2 = new HashMap<>();
        keys2.put("n", 10);
        keys2.put("k", 7);
        testCase2.put("keys", keys2);
        
        String[][] testCase2Data = {
            {"1", "6", "13444211440455345511"},
            {"2", "15", "aed7015a346d635"},
            {"3", "15", "6aeeb69631c227c"},
            {"4", "16", "e1b5e05623d881f"},
            {"5", "8", "316034514573652620673"},
            {"6", "3", "2122212201122002221120200210011020220200"},
            {"7", "3", "20120221122211000100210021102001201112121"},
            {"8", "6", "20220554335330240002224253"},
            {"9", "12", "45153788322a1255483"},
            {"10", "7", "1101613130313526312514143"}
        };
        
        for (String[] data : testCase2Data) {
            Map<String, String> point = new HashMap<>();
            point.put("base", data[1]);
            point.put("value", data[2]);
            testCase2.put(data[0], point);
        }
        
        
        System.out.println("=== TEST CASE 1 RESULTS ===");
        Result result1 = solve(testCase1);
        System.out.println("Secret: " + result1.secret);
        System.out.println("Wrong Points: " + result1.wrongPoints);
        System.out.println("Correct combinations: " + result1.correctCombinations + 
                         "/" + result1.totalCombinations);
        
        System.out.println("\n=== TEST CASE 2 RESULTS ===");
        Result result2 = solve(testCase2);
        System.out.println("Secret: " + result2.secret);
        System.out.println("Wrong Points: " + result2.wrongPoints);
        System.out.println("Correct combinations: " + result2.correctCombinations + 
                         "/" + result2.totalCombinations);
        
        // Summary for submission
        System.out.println("\n=== SUBMISSION ANSWERS ===");
        System.out.println("Output for TestCase - 1: " + result1.secret);
        System.out.println("Output for TestCase - 2: " + result2.secret);
        System.out.println("Wrong Data Set Points for Test Case-1: " + 
                         (result1.wrongPoints.isEmpty() ? "None" : result1.wrongPoints.toString()));
        System.out.println("Wrong Data Set Points for Test Case-2: " + 
                         (result2.wrongPoints.isEmpty() ? "None" : result2.wrongPoints.toString()));
    }
}