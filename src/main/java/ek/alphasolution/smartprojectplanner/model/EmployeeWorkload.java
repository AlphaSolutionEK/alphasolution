package ek.alphasolution.smartprojectplanner.model;

/**
 * En medarbejders arbejdsbelastning: resterende tildelte timer og hvor mange timer
 * om dagen det kræver at nå opgavernes slutdatoer, sammenlignet med kapaciteten.
 */
public class EmployeeWorkload {

    private final Employee employee;
    private final double remainingHours;
    private final double dailyHoursNeeded;

    public EmployeeWorkload(Employee employee, double remainingHours, double dailyHoursNeeded) {
        this.employee = employee;
        this.remainingHours = remainingHours;
        this.dailyHoursNeeded = dailyHoursNeeded;
    }

    public Employee getEmployee() { return employee; }
    public double getRemainingHours() { return remainingHours; }
    public double getDailyHoursNeeded() { return dailyHoursNeeded; }

    /** Belastning i procent af medarbejderens daglige kapacitet. */
    public int getLoadPercent() {
        if (employee.getDailyCapacity() <= 0) {
            return 0;
        }
        return (int) Math.round(dailyHoursNeeded / employee.getDailyCapacity() * 100);
    }

    public boolean isOverloaded() {
        return dailyHoursNeeded > employee.getDailyCapacity();
    }
}