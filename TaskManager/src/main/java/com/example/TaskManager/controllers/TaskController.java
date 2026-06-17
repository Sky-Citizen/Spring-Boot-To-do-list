package com.example.TaskManager.controllers;

import com.example.TaskManager.models.AppUser;
import com.example.TaskManager.models.Task;
import com.example.TaskManager.services.AppUserService;
import com.example.TaskManager.services.TaskService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/tasks")
public class TaskController {


    @Autowired
    private TaskService taskService;

    @Autowired
    private AppUserService appUserService;


    private AppUser getCurrentUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return appUserService.getUserByEmail(email);

    }


    @GetMapping
    public String getUserTasks(Model model){
        AppUser currentUser = getCurrentUser();
        List<Task> tasks =  taskService.getTasksByUser(currentUser);


        model.addAttribute("user", currentUser);
        model.addAttribute("tasks", tasks);
        model.addAttribute("task", new Task());
        return "tasks";
    }

    @PostMapping("/add")
    public String addTask(@ModelAttribute @Valid Task task,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirectAttributes){
        if(result.hasErrors()){
            AppUser currentUser = getCurrentUser();
            model.addAttribute("user", currentUser);
            model.addAttribute("tasks", taskService.getTasksByUser(currentUser));
            return "tasks";
        }
        try {
            AppUser currentUser = getCurrentUser();
            task.setAppUser(currentUser);
            taskService.saveTask(task);
            redirectAttributes.addFlashAttribute("successMessage", "Task added successfully!");
        } catch (Exception e){
            redirectAttributes.addFlashAttribute("errorMessage", "Error adding task: " + e.getMessage());
        }
        return "redirect:/tasks";
    }

    @PostMapping("/{taskId}/toggle")
    public String toggleTask(@PathVariable Long taskId,
                             RedirectAttributes redirectAttributes){
        try{
            AppUser currentUser = getCurrentUser();
            Optional<Task> taskOptional = taskService.getTasksById(taskId);

            if (taskOptional.isPresent() && taskOptional.get().getAppUser().getId().equals(currentUser.getId())){
                taskService.toggleTask(taskId);
                redirectAttributes.addFlashAttribute("successMessage", "Task updated successfully!");

            }else {
                redirectAttributes.addFlashAttribute("errorMessage", "Task is not found or access denied!");
            }

        }
        catch (Exception e){
            redirectAttributes.addFlashAttribute("error message", "Error updating task: " + e.getMessage());
        }
        return "redirect:/tasks";
    }


    @PostMapping("/{taskId}/delete")
    public String deleteTask(@PathVariable Long taskId,
                             RedirectAttributes redirectAttributes){
        try {
            AppUser currentUser = getCurrentUser();
            Optional<Task> taskOptional = taskService.getTasksById(taskId);


            if (taskOptional.isPresent() && taskOptional.get().getAppUser().getId().equals(currentUser.getId())){
                taskService.deleteTask(taskId);
                redirectAttributes.addFlashAttribute("successMessage", "Task deleted successfully!");

            }else {
                redirectAttributes.addFlashAttribute("errorMessage", "Task is not found or access denied!");
            }

        }
        catch (Exception e){
            redirectAttributes.addFlashAttribute("error message", "Error updating task: " + e.getMessage());

        }
        return "redirect:/tasks";
    }
}
