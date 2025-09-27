package com.example.task_manager;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public Task createTask(@RequestBody TaskDto taskDto) {
        Task task = new Task();
        task.setTitle(taskDto.getTitle());
        task.setDescription(taskDto.getDescription());
        task.setStatus(taskDto.getStatus());
        task.setPriority(taskDto.getPriority());
        task.setDueDate(taskDto.getDueDate());

        // Assign user
        task.setAssignedUser(userRepository.findById(taskDto.getAssignedUserId())
                .orElseThrow(() -> new RuntimeException("User not found")));

        return taskRepository.save(task);
    }

    @GetMapping("/{id}")
    public Optional<Task> getTask(@PathVariable Long id) {
        return taskRepository.findById(id);
    }

    @GetMapping
    public List<Task> getTasks(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size) {
        return taskRepository.findAll().subList(page * size, Math.min((page + 1) * size, (int) taskRepository.count()));
    }

    @GetMapping("/filter")
    public List<Task> filterTasks(@RequestParam(required = false) Integer status,
                                  @RequestParam(required = false) Integer priority,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate) {
        return taskRepository.findByFilters(status, priority, dueDate);
    }

    @GetMapping("/analytics/user-tasks/{userId}")
    public Long countTasksByUser(@PathVariable Long userId) {
        return taskRepository.countTasksByUser().stream()
                .filter(a -> a[0].equals(userId))
                .map(a -> (Long) a[1])
                .findFirst()
                .orElse(0L);
    }

    @GetMapping("/analytics/status-count")
    public List<Object[]> countTasksByStatus() {
        return taskRepository.countTasksByStatus();
    }
}
