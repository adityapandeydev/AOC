import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Day1 {
    private record Frequency(long number, long count) {}

    public static void main(String[] args) {
        Path path = Path.of(args.length > 0 ? args[0] : "2026/input/day1.txt");
        try {
            solve(path);
        } catch (IOException | IllegalArgumentException | ArithmeticException error) {
            System.err.println(error.getMessage());
            System.exit(1);
        }
    }

    private static void solve(Path path) throws IOException {
        Map<Long, Long> frequencies = new HashMap<>();
        try (BufferedReader input = Files.newBufferedReader(path)) {
            String line;
            long lineNumber = 0;
            while ((line = input.readLine()) != null) {
                lineNumber++;
                String text = line.strip();
                if (text.isEmpty()) {
                    continue;
                }
                long number;
                try {
                    number = Long.parseLong(text);
                } catch (NumberFormatException error) {
                    throw new IllegalArgumentException("line " + lineNumber + ": invalid integer", error);
                }
                frequencies.merge(number, 1L, Long::sum);
            }
        }
        if (frequencies.size() < 3) {
            throw new IllegalArgumentException("expected at least three distinct numbers");
        }

        Frequency[] mostCommon = rankThree(frequencies, false);
        printResult(mostCommon);

        Frequency[] leastCommon = rankThree(frequencies, true);
        System.out.println("\nLeast common");
        printResult(leastCommon);
    }

    private static Frequency[] rankThree(Map<Long, Long> frequencies, boolean leastFirst) {
        Frequency[] top = new Frequency[3];
        for (var entry : frequencies.entrySet()) {
            long number = entry.getKey();
            long count = entry.getValue();
            for (int index = 0; index < top.length; index++) {
                Frequency ranked = top[index];
                if (ranked == null || (leastFirst ? count < ranked.count() : count > ranked.count())
                        || (count == ranked.count() && number < ranked.number())) {
                    System.arraycopy(top, index, top, index + 1, top.length - index - 1);
                    top[index] = new Frequency(number, count);
                    break;
                }
            }
        }
        return top;
    }

    private static void printResult(Frequency[] top) {
        BigInteger product = BigInteger.ONE;
        for (Frequency ranked : top) {
            product = product.multiply(BigInteger.valueOf(ranked.number()));
        }
        long result;
        try {
            result = product.longValueExact();
        } catch (ArithmeticException error) {
            throw new ArithmeticException("product is outside the signed 64-bit range");
        }

        for (Frequency ranked : top) {
            System.out.printf("%d (%d occurrences)%n", ranked.number(), ranked.count());
        }
        System.out.println("Product = " + result);
    }
}
