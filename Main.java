import com.google.gson.*;
import java.io.FileReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

public class Main {

    public static void main(String[] args) throws Exception {
        Gson gson = new Gson();
        JsonElement element = JsonParser.parseReader(new FileReader("input.json"));

        if (element.isJsonArray()) {
            // Multiple test cases
            JsonArray testCases = element.getAsJsonArray();
            int caseNum = 1;
            for (JsonElement testCase : testCases) {
                processTestCase(testCase.getAsJsonObject(), caseNum++);
            }
        } else if (element.isJsonObject()) {
            // Single test case
            processTestCase(element.getAsJsonObject(), 1);
        } else {
            throw new IllegalArgumentException("Invalid JSON format in input.json");
        }
    }

    private static void processTestCase(JsonObject jsonObject, int caseNumber) {
        int n = jsonObject.getAsJsonObject("keys").get("n").getAsInt();
        int k = jsonObject.getAsJsonObject("keys").get("k").getAsInt();

        List<BigDecimal> xValues = new ArrayList<>();
        List<BigDecimal> yValues = new ArrayList<>();

        // Iterate over all keys except "keys"
        for (String key : jsonObject.keySet()) {
            if (key.equals("keys")) continue;

            JsonObject root = jsonObject.getAsJsonObject(key);
            int base = Integer.parseInt(root.get("base").getAsString());
            String valueStr = root.get("value").getAsString();

            BigInteger decoded = new BigInteger(valueStr, base);

            xValues.add(new BigDecimal(key)); // x is the key
            yValues.add(new BigDecimal(decoded));
        }

        // Take only first n roots
        xValues = xValues.subList(0, n);
        yValues = yValues.subList(0, n);

        BigDecimal c = lagrangeInterpolation(xValues, yValues, BigDecimal.ZERO, k);

        // Output without scientific notation
        System.out.println("Test case " + caseNumber + " ? c = " + c.stripTrailingZeros().toPlainString());
    }

    private static BigDecimal lagrangeInterpolation(List<BigDecimal> x, List<BigDecimal> y, BigDecimal target, int k) {
        BigDecimal result = BigDecimal.ZERO;
        int m = k;

        for (int i = 0; i < m; i++) {
            BigDecimal term = y.get(i);
            for (int j = 0; j < m; j++) {
                if (j != i) {
                    term = term.multiply(target.subtract(x.get(j)))
                               .divide(x.get(i).subtract(x.get(j)), 30, BigDecimal.ROUND_HALF_UP);
                }
            }
            result = result.add(term);
        }
        return result;
    }
}
