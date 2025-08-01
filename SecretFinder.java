import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
// import com.google.gson.*;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;


public class SecretFinder {

    static class Point {
        BigInteger x;
        BigInteger y;

        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    // Lagrange interpolation to find f(0) = c
    public static BigInteger lagrangeInterpolation(List<Point> points) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < points.size(); i++) {
            BigInteger xi = points.get(i).x;
            BigInteger yi = points.get(i).y;

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < points.size(); j++) {
                if (i != j) {
                    BigInteger xj = points.get(j).x;
                    numerator = numerator.multiply(xj.negate()); // -xj
                    denominator = denominator.multiply(xi.subtract(xj));
                }
            }

            BigInteger term = yi.multiply(numerator).divide(denominator);
            result = result.add(term);
        }

        return result;
    }

    public static void main(String[] args) {
        String fileName = "input.json";
        List<Point> points = new ArrayList<>();
        int k = 0;

        try {
            JsonObject root = JsonParser.parseReader(new FileReader(fileName)).getAsJsonObject();
            JsonObject keys = root.getAsJsonObject("keys");

            int n = keys.get("n").getAsInt();
            k = keys.get("k").getAsInt();

            // Extract k data points
            int count = 0;
            for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                if (entry.getKey().equals("keys")) continue;

                JsonObject valueObj = entry.getValue().getAsJsonObject();
                String baseStr = valueObj.get("base").getAsString();
                String valueStr = valueObj.get("value").getAsString();

                int base = Integer.parseInt(baseStr);
                BigInteger y = new BigInteger(valueStr, base);
                BigInteger x = new BigInteger(entry.getKey());

                points.add(new Point(x, y));
                count++;

                if (count == k) break;
            }

            // Find c using Lagrange interpolation
            BigInteger c = lagrangeInterpolation(points);
            System.out.println("The secret (constant term c) is: " + c);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
