package com.wildlife.common.util;

public class StationCodeGenerator {
    private static final String SEPARATOR = "-";

    private StationCodeGenerator() {
    }

    public static String generate(String projectCode, String regionCode, int stationNumber) {
        return String.join(SEPARATOR,
                projectCode.toUpperCase(),
                regionCode.toUpperCase(),
                String.format("%03d", stationNumber));
    }

    public static String generate(String projectCode, String regionCode, String stationNumber) {
        return String.join(SEPARATOR,
                projectCode.toUpperCase(),
                regionCode.toUpperCase(),
                stationNumber);
    }

    public static String[] parse(String stationCode) {
        if (stationCode == null || stationCode.isEmpty()) {
            return new String[]{};
        }
        return stationCode.split(SEPARATOR);
    }

    public static boolean isValid(String stationCode) {
        if (stationCode == null) {
            return false;
        }
        String[] parts = parse(stationCode);
        return parts.length == 3;
    }
}
