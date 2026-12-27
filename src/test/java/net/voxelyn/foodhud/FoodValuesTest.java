package net.voxelyn.foodhud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The health estimate runs on the render thread with numbers the server sent, so it has to end for any of them. */
class FoodValuesTest {
    @ParameterizedTest
    @CsvSource({
            "20, 5, 1.0e30", "20, 5, -1.0e30", "18, 0, 3.4028235e38", "20, 5, 1.0e9", // exhaustion no server should send
            "20, 1.0e-20, 0", "20, 1.0e-20, 3", "20, 1.2e-38, 0", "20, -1.0e30, 0", "20, 3.4e38, 0", // the same for saturation
            "20, NaN, 0", "20, 5, NaN", "20, 5, Infinity"})
    void endsForAnyNumbers(int food, float saturation, float exhaustion) {
        float health = assertTimeoutPreemptively(Duration.ofSeconds(2),
                () -> FoodValues.estimatedHealthIncrement(food, saturation, exhaustion));
        assertTrue(health >= 0 && health < 100, "health " + health);
    }

    @Test
    void ordinaryEstimatesAreUnchanged() {
        assertEquals(0, FoodValues.estimatedHealthIncrement(17, 5, 0));
        assertEquals(1, FoodValues.estimatedHealthIncrement(18, 0, 0), 1.0e-4F);
        assertEquals(5, FoodValues.estimatedHealthIncrement(20, 5, 3), 1.0e-4F);
        assertEquals(15.5F, FoodValues.estimatedHealthIncrement(20, 20, 0), 1.0e-4F);
        // Vanilla lets exhaustion reach 40 before the next food tick takes it off.
        assertEquals(8.833334F, FoodValues.estimatedHealthIncrement(20, 20, 40), 1.0e-4F);
    }
}
