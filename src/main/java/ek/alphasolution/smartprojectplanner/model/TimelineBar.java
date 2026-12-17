package ek.alphasolution.smartprojectplanner.model;

/**
 * US 16: Én bjælke i projektets tidslinje (et delprojekt eller en opgave).
 * left og width er i procent af hele projektets periode, så HTML'en kan tegne bjælken
 * med style="left: X%; width: Y%"-.
 */
public class TimelineBar {

    private final String name;
    private final boolean subProject; // true = delprojekt (vises med fed), false = opgave
    private final double leftPercent;
    private final double widthPercent;
    private final String color;

    public TimelineBar(String name, boolean subProject, double leftPercent, double widthPercent, String color) {
        this.name = name;
        this.subProject = subProject;
        this.leftPercent = leftPercent;
        this.widthPercent = widthPercent;
        this.color = color;
    }

    public String getName() { return name; }
    public boolean isSubProject() { return subProject; }
    public double getLeftPercent() { return leftPercent; }
    public double getWidthPercent() { return widthPercent; }
    public String getColor() { return color; }
}
