package com.solar;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Built-in test runner for local execution and standalone verification.
 * Runs all unit and integration test suites using JUnit 5 annotations.
 */
public class TestRunner {

    public static void main(String[] args) {
        System.out.println("============================================================================");
        System.out.println("     ESCANOR SOLAR SYSTEM — AUTOMATED TEST SUITE EXECUTION");
        System.out.println("============================================================================");

        List<Class<?>> testClasses = List.of(
                com.solar.util.ValidationUtilTest.class,
                com.solar.service.SustainabilityCalculationTest.class,
                com.solar.service.TariffServiceTest.class,
                com.solar.service.RecommendationEngineTest.class,
                com.solar.service.MaintenanceServiceTest.class,
                com.solar.dao.TariffDaoIntegrationTest.class,
                com.solar.dao.MaintenanceTicketDaoIntegrationTest.class
        );

        int totalTests = 0;
        int passedTests = 0;
        int failedTests = 0;
        List<String> failures = new ArrayList<>();

        for (Class<?> testClass : testClasses) {
            System.out.println("\n[SUITE] " + testClass.getSimpleName());

            // Run @BeforeAll
            for (Method m : testClass.getDeclaredMethods()) {
                if (m.isAnnotationPresent(BeforeAll.class)) {
                    try {
                        m.setAccessible(true);
                        m.invoke(null);
                    } catch (Exception e) {
                        System.err.println("  [ERROR] @BeforeAll failed: " + e.getMessage());
                    }
                }
            }

            // Find all @Test methods
            List<Method> testMethods = new ArrayList<>();
            List<Method> beforeEachMethods = new ArrayList<>();

            for (Method m : testClass.getDeclaredMethods()) {
                if (m.isAnnotationPresent(BeforeEach.class)) {
                    beforeEachMethods.add(m);
                } else if (m.isAnnotationPresent(Test.class)) {
                    testMethods.add(m);
                }
            }

            for (Method testMethod : testMethods) {
                totalTests++;
                String displayName = testMethod.isAnnotationPresent(DisplayName.class)
                        ? testMethod.getAnnotation(DisplayName.class).value()
                        : testMethod.getName();

                try {
                    Object testInstance = testClass.getDeclaredConstructor().newInstance();

                    // Invoke @BeforeEach
                    for (Method bm : beforeEachMethods) {
                        bm.setAccessible(true);
                        bm.invoke(testInstance);
                    }

                    // Invoke @Test
                    testMethod.setAccessible(true);
                    testMethod.invoke(testInstance);

                    passedTests++;
                    System.out.printf("  [PASS] %s%n", displayName);
                } catch (InvocationTargetException ite) {
                    failedTests++;
                    Throwable cause = ite.getCause();
                    String msg = String.format("  [FAIL] %s -> %s: %s", displayName, cause.getClass().getSimpleName(), cause.getMessage());
                    System.err.println(msg);
                    failures.add(testClass.getSimpleName() + "." + testMethod.getName() + " -> " + cause.getMessage());
                } catch (Exception ex) {
                    failedTests++;
                    String msg = String.format("  [ERROR] %s -> %s: %s", displayName, ex.getClass().getSimpleName(), ex.getMessage());
                    System.err.println(msg);
                    failures.add(testClass.getSimpleName() + "." + testMethod.getName() + " -> " + ex.getMessage());
                }
            }
        }

        System.out.println("\n============================================================================");
        System.out.printf(" RESULTS: %d Total | %d Passed | %d Failed%n", totalTests, passedTests, failedTests);
        System.out.println("============================================================================");

        if (failedTests > 0) {
            System.err.println("\nFailure Summary:");
            for (String f : failures) {
                System.err.println(" - " + f);
            }
            System.exit(1);
        } else {
            System.out.println(" ALL TESTS PASSED SUCCESSFULLY! (100% Pass Rate)");
        }
    }
}
