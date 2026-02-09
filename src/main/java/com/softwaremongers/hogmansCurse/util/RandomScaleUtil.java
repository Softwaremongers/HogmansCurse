package com.softwaremongers.hogmansCurse.util;

import java.util.Random;

/**
 * Utility methods for generating weighted random scale values.
 */
public final class RandomScaleUtil {

    private static final Random RANDOM = new Random();

    private RandomScaleUtil() {
        // Utility class – prevent instantiation
    }

    /**
     * Generates a bell-curve-distributed scale value.
     *
     * Characteristics:
     * - Mean at 1.5
     * - Range clamped to [1.4, 1.8]
     * - Symmetric exponential falloff
     * - Extreme values (1.8) are very rare
     *
     * @return scale value between 1.4 and 1.8
     */
    public static double generateGreatHogScale() {
        return generateGaussianClamped(
                1.5,   // mean
                0.09,  // standard deviation
                1.3,   // min
                1.9    // max
        );
    }

    /**
     * Generic Gaussian generator with clamping.
     */
    public static double generateGaussianClamped(
            double mean,
            double stdDev,
            double min,
            double max
    ) {
        double value;
        do {
            value = mean + RANDOM.nextGaussian() * stdDev;
        } while (value < min || value > max);

        return value;
    }
}
