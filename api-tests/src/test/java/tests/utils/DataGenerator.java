package tests.utils;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class DataGenerator {
    public static String randomSuffix() {
        return UUID.randomUUID().toString();
    }

    public static BigInteger generateDecimalDigits(int digits) {
        if (digits < 1) {
            throw new IllegalArgumentException("Количество цифр должно быть >= 1");
        }
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(digits);

        // Первая цифра от 1 до 9, чтобы число не начиналось с 0
        sb.append(1 + random.nextInt(9));
        for (int i = 1; i < digits; i++) {
            sb.append(random.nextInt(10));
        }

        return new BigInteger(sb.toString());
    }
}
