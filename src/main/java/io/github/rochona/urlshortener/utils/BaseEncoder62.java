package io.github.rochona.urlshortener.utils;

import java.math.BigInteger;

public class BaseEncoder62 {
    private static final String base62 = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    public static String encode(byte[] bytes){
        StringBuilder result = new StringBuilder();

        // Converting to unsigned positive integers
        BigInteger num = new BigInteger(1, bytes);

        BigInteger base = BigInteger.valueOf(62);

        while(num.compareTo(BigInteger.ZERO) > 0){
            // dividing by 62 and getting the quotient and remainder
            BigInteger[] division = num.divideAndRemainder(base);

            num = division[0]; // Quotient
            int remainder = division[1].intValue(); // Remainder

            // converting remainder to alphanumeric using String lookup (base)
            result.append(base62.charAt(remainder));

        }
        return result.reverse().toString();
    }
}
