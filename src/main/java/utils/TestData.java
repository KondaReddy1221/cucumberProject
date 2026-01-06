package utils;

import java.security.SecureRandom;

public class TestData {

    private static String lastEmail;
    private static String lastPassword;

    private static final SecureRandom random = new SecureRandom();
    private static final String ALPHANUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    private TestData() { }

    public static String generateEmail() {
        StringBuilder sb = new StringBuilder(6);
        for (int i = 0; i < 6; i++) {
            sb.append((char) ('a' + random.nextInt(26)));
        }
        long t = System.currentTimeMillis() % 100000;
        lastEmail = sb.toString() + t + "@example.com";
        return lastEmail;
    }

    public static String generatePassword() {
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 8; i++) {
            sb.append(ALPHANUM.charAt(random.nextInt(ALPHANUM.length())));
        }
        sb.append(10 + random.nextInt(90));
        sb.append('!');
        lastPassword = sb.toString();
        return lastPassword;
    }

    private static boolean isValidEmail(String email) {
        if (email == null) return false;
        int at = email.indexOf('@');
        if (at <= 0) return false;
        int dot = email.indexOf('.', at);
        return dot > at + 1 && dot < email.length() - 1;
    }

    public static String getOrGenerateEmail() {
        if (!isValidEmail(lastEmail)) return generateEmail();
        return lastEmail;
    }

    public static String getOrGeneratePassword() {
        if (lastPassword == null) return generatePassword();
        return lastPassword;
    }

    public static void setLastEmail(String email) {
        lastEmail = email;
    }

    public static void setLastPassword(String pwd) {
        lastPassword = pwd;
    }

    public static String getLastEmail() { return lastEmail; }
    public static String getLastPassword() { return lastPassword; }
}
