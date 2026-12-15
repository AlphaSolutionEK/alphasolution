package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.model.Task;
import ek.alphasolution.smartprojectplanner.service.TaskService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Håndterer siderne for opgaver og delopgaver.
 */
@Controller
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /** US 4: Vis formularen til at oprette en opgave under delprojektet med det givne id. */
    @GetMapping("/subprojects/{subProjectId}/tasks/new")
    public String showCreateTaskForm(@PathVariable int subProjectId, Model model) {
        SubProject subProject = taskService.getSubProject(subProjectId);
        if (subProject == null) {
            return "redirect:/";
        }
        Task task = new Task();
        task.setSubProjectId(subProjectId);
        model.addAttribute("subProject", subProject);
        model.addAttribute("task", task);
        return "task-form";
    }

    /** US 4: Gem den nye opgave og gå tilbage til projektsiden. */
    @PostMapping("/subprojects/{subProjectId}/tasks/new")
    public String createTask(@PathVariable int subProjectId, @ModelAttribute Task task, Model model) {
        SubProject subProject = taskService.getSubProject(subProjectId);
        if (subProject == null) {
            return "redirect:/";
        }
        task.setSubProjectId(subProjectId);
        try {
            taskService.createTask(task);
        } catch (IllegalArgumentException e) {
            model.addAttribute("subProject", subProject);
            model.addAttribute("task", task);
            model.addAttribute("error", e.getMessage());
            return "task-form";
        }
        return "redirect:/projects/" + subProject.getProjectId();
    }
}
