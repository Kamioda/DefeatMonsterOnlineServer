package com.kamioda.defeatmonster.logic;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/**
 * 13桁ユーザー固有IDの生成：
 * D(1) + A(2) + B(5) + S(5)
 * - D: 法人番号方式のチェックディジット
 * - A: 先頭文字からの2桁（0-9:00..09, A-Z:20..45, a-z:60..85）
 * - B: ハッシュDEC → 4桁分割 → 総和 → 末尾5桁（不足はゼロ埋め）
 * - S: A+B（7桁）ごとの一連番号。0スタートで衝突ごとに+1
 */
@Component
public final class UserIdGenerator {

    private static final Pattern USER_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9][a-zA-Z0-9_]{4,19}$");

    private final SerialProvider serialProvider;
    private final CheckDigitCalculator checkDigitCalculator;

    public UserIdGenerator(SerialProvider serialProvider, CheckDigitCalculator checkDigitCalculator) {
        this.serialProvider = serialProvider;
        this.checkDigitCalculator = checkDigitCalculator;
    }

    /**
     * 13桁IDを生成する。
     * 
     * @param rawUserId ユーザーID（^[a-zA-Z0-9][a-zA-Z0-9_]{4,19}$）
     * @return 13桁の数字文字列（D+A(2)+B(5)+S(5)）
     */
    public String generate(String rawUserId) {
        if (rawUserId == null || !USER_ID_PATTERN.matcher(rawUserId).matches()) {
            throw new IllegalArgumentException("Invalid userId format");
        }

        // ケースは保持（Aの判定に必要）。NFCのみ適用。
        String userId = Normalizer.normalize(rawUserId, Normalizer.Form.NFC);

        String a = mapFirstCharToA(userId.charAt(0)); // 2桁
        String b = deriveB5Digits(userId); // 5桁
        String ab = a + b; // 7桁キー

        int serial = serialProvider.nextSerialFor(ab); // 0スタート
        if (serial < 0 || serial > 99_999) {
            throw new IllegalStateException("Serial out of range for AB=" + ab + ": " + serial);
        }
        String s = String.format("%05d", serial);

        String tail12 = a + b + s; // D以外の12桁
        char d = checkDigitCalculator.computeCheckDigit(tail12);

        return d + tail12; // 13桁
    }

    /**
     * A（2桁）へのマッピング。
     * - '0'..'9' → 00..09
     * - 'A'..'Z' → 20..45
     * - 'a'..'z' → 60..85
     */
    private static String mapFirstCharToA(char c) {
        if (c >= '0' && c <= '9') {
            return String.format("%02d", c - '0'); // 00..09
        }
        if (c >= 'A' && c <= 'Z') {
            int v = 20 + (c - 'A'); // 20..45
            return String.format("%02d", v);
        }
        if (c >= 'a' && c <= 'z') {
            int v = 60 + (c - 'a'); // 60..85
            return String.format("%02d", v);
        }
        throw new IllegalArgumentException("Invalid first char for A: " + c);
    }

    /**
     * B（5桁）：
     * SHA-256 → DEC文字列 → 4桁ずつに分割して総和 → その総和の末尾5桁（不足はゼロ埋め）
     */
    private static String deriveB5Digits(String userId) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(userId.getBytes(StandardCharsets.UTF_8));
            String dec = new BigInteger(1, digest).toString(10);

            long sum = 0;
            for (int i = 0; i < dec.length(); i += 4) {
                int end = Math.min(i + 4, dec.length());
                String block = dec.substring(i, end);
                sum += Integer.parseInt(block);
            }
            String s = Long.toString(sum);
            if (s.length() >= 5) {
                return s.substring(s.length() - 5);
            } else {
                return String.format("%05d", sum);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to derive B", e);
        }
    }

    /* ===== インターフェース群 ===== */

    public interface SerialProvider {
        /**
         * AB(7桁)ごとの一連番号の次値を返す。
         * 仕様：0スタート。同じABが再出現するたびに +1。
         */
        int nextSerialFor(String abKey);
    }

    public interface CheckDigitCalculator {
        /**
         * 12桁（A+B+S）を受け取り、法人番号方式のチェックディジット1桁を返す。
         */
        char computeCheckDigit(String twelveDigits);
    }

    /* ===== 実装例 ===== */

    /** インメモリ簡易版（実運用ではDBやRedisに置き換え） */
    public static final class InMemorySerialProvider implements SerialProvider {
        private final Map<String, Integer> next = new HashMap<>();

        @Override
        public synchronized int nextSerialFor(String abKey) {
            int n = next.getOrDefault(abKey, 0);
            next.put(abKey, n + 1);
            return n;
        }
    }

    /**
     * 法人番号方式のチェックディジット算出（Kotlin版をJavaへ移植）
     *
     * fun calcCheckDigit(registryNumber: String): Int {
     * val sum = registryNumber.mapIndexed { index, c ->
     * c.digitToInt() * ((index + 1) % 2 + 1)
     * }.sum()
     * return (9 - (sum % 9))
     * }
     */
    public static final class HoujinCheckDigitCalculator implements CheckDigitCalculator {
        @Override
        public char computeCheckDigit(String twelveDigits) {
            int sum = 0;
            for (int i = 0; i < twelveDigits.length(); i++) {
                int digit = Character.digit(twelveDigits.charAt(i), 10);
                if (digit < 0) {
                    throw new IllegalArgumentException("Non-digit found: " + twelveDigits);
                }
                int weight = ((i + 1) % 2) + 1; // 奇偶で2,1交互
                sum += digit * weight;
            }
            int check = 9 - (sum % 9);
            return Character.forDigit(check, 10);
        }
    }

    /* ===== 動作例 ===== */
    public static void main(String[] args) {
        SerialProvider serial = new InMemorySerialProvider();
        CheckDigitCalculator check = new HoujinCheckDigitCalculator();
        UserIdGenerator gen = new UserIdGenerator(serial, check);

        System.out.println(gen.generate("Alice_123"));
        System.out.println(gen.generate("ZebraX"));
        System.out.println(gen.generate("miyuki_8"));

        // 同じABの場合はSが +1
        System.out.println(gen.generate("Alice_123"));
    }
}
