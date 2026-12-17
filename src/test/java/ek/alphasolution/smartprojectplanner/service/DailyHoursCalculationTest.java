package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.ProjectHealth;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests af beregningen af dagligt timebehov (US 10) og projektstatus på dashboardet (US 14).
 * Metoderne i ProjectService er static, så de kan testes uden database og uden Spring.
 *
 * Datoerne i testene: mandag 14/12-2026 til fredag 18/12-2026 er én arbejdsuge.
 */
class DailyHoursCalculationTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 14);
    private static final LocalDate FRIDAY = LocalDate.of(2026, 12, 18);
    private static final LocalDate NEXT_MONDAY = LocalDate.of(2026, 12, 21);

    @Test
    @DisplayName("TC-05: Mandag til fredag er 5 arbejdsdage")
    void mondayToFridayIsFiveWorkdays() {
        assertEquals(5, ProjectService.countWorkdays(MONDAY, FRIDAY));
    }

    @Test
    @DisplayName("TC-06: Weekenden tælles ikke med (mandag til næste mandag er 6 arbejdsdage)")
    void weekendIsNotCounted() {
        assertEquals(6, ProjectService.countWorkdays(MONDAY, NEXT_MONDAY));
    }

    @Test
    @DisplayName("TC-07: 30 timer tilbage og 5 arbejdsdage giver 6 timer pr. dag")
    void dailyHoursNeededIsRemainingDividedByWorkdays() {
        double dailyNeeded = ProjectService.calculateDailyHoursNeeded(30, MONDAY, FRIDAY);

        assertEquals(6.0, dailyNeeded);
    }

    @Test
    @DisplayName("TC-08: Er deadline overskredet, skal alle resterende timer laves nu")
    void deadlinePassedMeansAllHoursAreNeededNow() {
        // I dag er næste mandag, men deadline var fredag
        double dailyNeeded = ProjectService.calculateDailyHoursNeeded(30, NEXT_MONDAY, FRIDAY);

        assertEquals(30, dailyNeeded);
    }

    @Test
    @DisplayName("TC-09: Behov på 6 timer med kapacitet på 14,8 timer er 'På sporet'")
    void lowNeedIsOnTrack() {
        ProjectHealth health = ProjectService.calculateHealth(30, 6, 14.8, MONDAY, FRIDAY);

        assertEquals(ProjectHealth.ON_TRACK, health);
    }

    @Test
    @DisplayName("TC-10: Behov på 6 timer med kapacitet på 7,4 timer (over 80 %) er 'I fare'")
    void needAboveEightyPercentIsAtRisk() {
        ProjectHealth health = ProjectService.calculateHealth(30, 6, 7.4, MONDAY, FRIDAY);

        assertEquals(ProjectHealth.AT_RISK, health);
    }

    @Test
    @DisplayName("TC-11: Behov på 6 timer med kapacitet på 5 timer er 'Forsinket'")
    void needAboveCapacityIsLate() {
        ProjectHealth health = ProjectService.calculateHealth(30, 6, 5, MONDAY, FRIDAY);

        assertEquals(ProjectHealth.LATE, health);
    }

    @Test
    @DisplayName("TC-12: Projekt uden timer tilbage er 'Færdig'")
    void noRemainingHoursIsCompleted() {
        ProjectHealth health = ProjectService.calculateHealth(0, 0, 7.4, MONDAY, FRIDAY);

        assertEquals(ProjectHealth.COMPLETED, health);
    }
}
