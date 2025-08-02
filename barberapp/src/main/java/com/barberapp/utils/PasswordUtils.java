package com.barberapp.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class PasswordUtils {

    /**
     * Encripta una contraseña usando SHA-256
     * @param password La contraseña en texto plano
     * @return La contraseña encriptada en formato hexadecimal
     */
    public static String encriptarPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());

            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al encriptar la contraseña", e);
        }
    }

    /**
     * Verifica si una contraseña coincide con su hash
     * @param password La contraseña en texto plano
     * @param hashedPassword La contraseña encriptada
     * @return true si coinciden, false en caso contrario
     */
    public static boolean verificarPassword(String password, String hashedPassword) {
        String passwordHash = encriptarPassword(password);
        return passwordHash.equals(hashedPassword);
    }

    /**
     * Genera una contraseña temporal aleatoria
     * @param length La longitud de la contraseña
     * @return Una contraseña temporal
     */
    public static String generarPasswordTemporal(int length) {
        String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder();

        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * caracteres.length());
            password.append(caracteres.charAt(index));
        }

        return password.toString();
    }

    /**
     * Valida la fortaleza de una contraseña
     * @param password La contraseña a validar
     * @return true si es válida, false en caso contrario
     */
    public static boolean validarFortalezaPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }

        boolean tieneNumero = password.matches(".*\\d.*");
        boolean tieneLetra = password.matches(".*[a-zA-Z].*");

        return tieneNumero && tieneLetra;
    }
}