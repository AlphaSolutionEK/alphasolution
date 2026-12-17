package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.Status;
import ek.alphasolution.smartprojectplanner.model.Task;
import ek.alphasolution.smartprojectplanner.service.ProjectService;
import ek.alphasolution.smartprojectplanner.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Håndterer, siderne for opgaver og delopgaver.
 */
@Controller
public class TaskController {

    private final TaskService taskService;
    private final ProjectService projectService;

    public TaskController(TaskService taskService, ProjectService projectService) {
        this.taskService = taskService;
        this.projectService = projectService;
    }

    /** US 4: Vis en tom formular til en ny opgave under delprojektet. */
    @GetMapping("/subprojects/{subProjectId}/tasks/new")
    public String showCreateTaskForm(@PathVariable int subProjectId, Model model) {
        Task task = new Task();
        task.setSubProjectId(subProjectId);
        model.addAttribute("task", task);
        model.addAttribute("projectId", findProjectId(subProjectId));
        return "task-form";
    }

    /** US 6: Vis formularen udfyldt med en eksisterende opgave. */
    @GetMapping("/tasks/{taskId}/edit")
    public String showEditTaskForm(@PathVariable int taskId, Model model) {
        Task task = taskService.getTask(taskId);
        model.addAttribute("task", task);
        model.addAttribute("projectId", findProjectId(task.getSubProjectId()));
        return "task-form";
    }

    /** US 4 + US 6: Gem opgaven. Id 0 = ny opgave, ellers opdateres den eksisterende. */
    @PostMapping("/tasks/save")
    public String saveTask(@ModelAttribute Task task, Model model) {
        int projectId = findProjectId(task.getSubProjectId());
        try {
            taskService.saveTask(task);
        } catch (IllegalArgumentException e) {
            model.addAttribute("task", task);
            model.addAttribute("projectId", projectId);
            model.addAttribute("error", e.getMessage());
            return "task-form";
        }
        return "redirect:/projects/" + projectId;
    }

    /** US 7: Slet opgaven. Delopgaverne slettes med (ON DELETE CASCADE). */
    @PostMapping("/tasks/{taskId}/delete")
    public String deleteTask(@PathVariable int taskId) {
        // Vi skal kende projektet, før opgaven slettes, så vi kan gå tilbage til det
        int projectId = findProjectId(taskService.getTask(taskId).getSubProjectId());
        taskService.deleteTask(taskId);
        return "redirect:/projects/" + projectId;
    }

    /** US 15: Skift status på en opgave, fx fra "I gang" til "Færdig". */
    @PostMapping("/tasks/{taskId}/status")
    public String updateTaskStatus(@PathVariable int taskId, @RequestParam Status status,
                                   @RequestParam(required = false) String returnTo) {
        int projectId = findProjectId(taskService.getTask(taskId).getSubProjectId());
        taskService.updateTaskStatus(taskId, status);
        // Kommer man fra "Mine opgaver" (US 18), sendes man tilbage dertil
        if ("my-tasks".equals(returnTo)) {
            return "redirect:/my-tasks";
        }
        return "redirect:/projects/" + projectId;
    }

    /** US 15: Skift status på en delopgave. */
    @PostMapping("/tasks/{taskId}/subtasks/{subTaskId}/status")
    public String updateSubTaskStatus(@PathVariable int taskId, @PathVariable int subTaskId,
                                      @RequestParam Status status) {
        int projectId = findProjectId(taskService.getTask(taskId).getSubProjectId());
        taskService.updateSubTaskStatus(subTaskId, status);
        return "redirect:/projects/" + projectId;
    }

    /** US 5: Vis formularen til en ny delopgave under opgaven. */
    @GetMapping("/tasks/{taskId}/subtasks/new")
    public String showCreateSubTaskForm(@PathVariable int taskId, Model model) {
        Task task = taskService.getTask(taskId);
        model.addAttribute("task", task);
        model.addAttribute("projectId", findProjectId(task.getSubProjectId()));
        return "subtask-form";
    }

    /** US 5: Gem den nye delopgave. */
    @PostMapping("/tasks/{taskId}/subtasks/new")
    public String createSubTask(@PathVariable int taskId, @RequestParam String name,
                                @RequestParam double estimatedHours, Model model) {
        Task task = taskService.getTask(taskId);
        int projectId = findProjectId(task.getSubProjectId());
        try {
            taskService.addSubTask(taskId, name, estimatedHours);
        } catch (IllegalArgumentException e) {
            model.addAttribute("task", task);
            model.addAttribute("projectId", projectId);
            model.addAttribute("error", e.getMessage());
            return "subtask-form";
        }
        return "redirect:/projects/" + projectId;
    }

    /** US 6: Vis formularen udfyldt med en eksisterende delopgave. */
    @GetMapping("/tasks/{taskId}/subtasks/{subTaskId}/edit")
    public String showEditSubTaskForm(@PathVariable int taskId, @PathVariable int subTaskId, Model model) {
        Task task = taskService.getTask(taskId);
        model.addAttribute("task", task);
        model.addAttribute("projectId", findProjectId(task.getSubProjectId()));
        model.addAttribute("subTask", taskService.getSubTask(taskId, subTaskId));
        return "subtask-form";
    }

    /** US 6: Gem de nye værdier for delopgaven. */
    @PostMapping("/tasks/{taskId}/subtasks/{subTaskId}/edit")
    public String editSubTask(@PathVariable int taskId, @PathVariable int subTaskId, @RequestParam String name,
                              @RequestParam double estimatedHours, Model model) {
        Task task = taskService.getTask(taskId);
        int projectId = findProjectId(task.getSubProjectId());
        try {
            taskService.updateSubTask(subTaskId, name, estimatedHours);
        } catch (IllegalArgumentException e) {
            model.addAttribute("task", task);
            model.addAttribute("projectId", projectId);
            model.addAttribute("subTask", taskService.getSubTask(taskId, subTaskId));
            model.addAttribute("error", e.getMessage());
            return "subtask-form";
        }
        return "redirect:/projects/" + projectId;
    }

    /** US 7: Slet en delopgave. */
    @PostMapping("/tasks/{taskId}/subtasks/{subTaskId}/delete")
    public String deleteSubTask(@PathVariable int taskId, @PathVariable int subTaskId) {
        int projectId = findProjectId(taskService.getTask(taskId).getSubProjectId());
        taskService.deleteSubTask(subTaskId);
        return "redirect:/projects/" + projectId;
    }

    // Finder projektet, som delprojektet hører til, så vi kan sende brugeren tilbage til projektsiden.
    private int findProjectId(int subProjectId) {
        return projectService.getSubProject(subProjectId).getProjectId();
    }
}
