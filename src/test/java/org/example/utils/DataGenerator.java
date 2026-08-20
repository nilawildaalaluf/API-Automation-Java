package org.example.utils;

import java.util.UUID;

public class DataGenerator {

    /**
     * Generate random email untuk menghindari duplikasi
     */
    public static String generateEmail() {
        return "test_" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
    }

    /**
     * Generate random name
     */
    public static String generateName() {
        String[] names = {"Budi Santoso", "Siti Rahayu", "Andi Wijaya", "Dewi Kusuma", "Reza Pratama"};
        return names[(int) (Math.random() * names.length)] + "_" + UUID.randomUUID().toString().substring(0, 4);
    }
}

