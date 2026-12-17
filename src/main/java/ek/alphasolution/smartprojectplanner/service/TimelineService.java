package ek.alphasolution.smartprojectplanner.service;

import ek.alphasolution.smartprojectplanner.model.Project;
import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.model.Task;
import ek.alphasolution.smartprojectplanner.model.TimelineBar;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * US 16: Beregner tidslinjen (et simpelt Gantt-diagram) for et projekt.
 * Hver bjælke placeres i procent af projektets periode fra startdato til slutdato..
 */
@Service
public class TimelineService {

    /** Én bjælke for hvert delprojekt, efterfulgt af en bjælke for hver af dets opgaver. */
    public List<TimelineBar> buildTimeline(Project project, LocalDate today) {
        List<TimelineBar> bars = new ArrayList<>();
        for (SubProject subProject : project.getSubProjects()) {
            bars.add(createBar(project, subProject.getName(), true,
                    subProject.getStartDate(), subProject.getEndDate(), "#555555"));

            for (Task task : subProject.getTasks()) {
                bars.add(createBar(project, task.getName(), false,
                        task.getStartDate(), task.getEndDate(), taskColor(task, today)));
            }
        }
        return bars;
    }

    /** Hvor på tidslinjen "i dag" ligger, i procent. -1 hvis i dag ligger uden for projektets periode. */
    public double todayPercent(Project project, LocalDate today) {
        if (today.isBefore(project.getStartDate()) || today.isAfter(project.getEndDate())) {
            return -1;
        }
        return percentOfProject(project, project.getStartDate(), today);
    }

    /**
     * Hvor langt inde i projektet datoen ligger, i procent.
     * Eksempel: projekt på 10 dage, dato på dag 3 (2 dage efter start) giver 2 / 10 * 100 = 20 %.
     */
    public static double percentOfProject(Project project, LocalDate from, LocalDate date) {
        long projectDays = ChronoUnit.DAYS.between(project.getStartDate(), project.getEndDate()) + 1;
        long days = ChronoUnit.DAYS.between(from, date);
        return days * 100.0 / projectDays;
    }

    private TimelineBar createBar(Project project, String name, boolean isSubProject,
                                  LocalDate start, LocalDate end, String color) {
        double left = percentOfProject(project, project.getStartDate(), start);
        // +1 dag, fordi både start- og slutdagen tæller med (1/12 til 1/12 er én dag)
        double width = percentOfProject(project, start, end.plusDays(1));

        // Sikkerhed: bjælken må ikke gå uden for tidslinjen
        if (left < 0) {
            width = width + left;
            left = 0;
        }
        if (left + width > 100) {
            width = 100 - left;
        }
        return new TimelineBar(name, isSubProject, left, width, color);
    }

    // Grøn = færdig, rød = forsinket (US 17), blå = i gang eller ikke startet.
    private String taskColor(Task task, LocalDate today) {
        if (task.getStatus() == Status.DONE || task.getRemainingHours() == 0) {
            return "green";
        }
        if (task.isOverdue(today)) {
            return "red";
        }
        return "steelblue";
    }
}
