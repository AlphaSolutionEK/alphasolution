package ek.alphasolution.smartprojectplanner.controller;

import ek.alphasolution.smartprojectplanner.model.SubProject;
import ek.alphasolution.smartprojectplanner.model.SubTask;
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

    /** US 5: Vis formularen til at oprette en delopgave under opgaven med det givne id. */
    @GetMapping("/tasks/{taskId}/subtasks/new")
    public String showCreateSubTaskForm(@PathVariable int taskId, Model model) {
        Task task = taskService.getTask(taskId);
        if (task == null) {
            return "redirect:/";
        }
        SubTask subTask = new SubTask();
        subTask.setTaskId(taskId);
        model.addAttribute("task", task);
        model.addAttribute("projectId", taskService.getProjectIdForTask(task));
        model.addAttribute("subTask", subTask);
        return "subtask-form";
    }

    /** US 5: Gem den nye delopgave og gå tilbage til projektsiden. */
    @PostMapping("/tasks/{taskId}/subtasks/new")
    public String createSubTask(@PathVariable int taskId, @ModelAttribute SubTask subTask, Model model) {
        Task task = taskService.getTask(taskId);
        if (task == null) {
            return "redirect:/";
        }
        int projectId = taskService.getProjectIdForTask(task);
        subTask.setTaskId(taskId);
        try {
            taskService.createSubTask(subTask);
        } catch (IllegalArgumentException e) {
            model.addAttribute("task", task);
            model.addAttribute("projectId", projectId);
            model.addAttribute("subTask", subTask);
            model.addAttribute("error", e.getMessage());
            return "subtask-form";
        }
        return "redirect:/projects/" + projectId;
    }
}
