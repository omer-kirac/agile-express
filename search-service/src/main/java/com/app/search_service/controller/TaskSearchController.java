package com.app.search_service.controller;

import com.app.search_service.document.TaskDocument;
import com.app.search_service.service.ProjectSearchService;
import com.app.search_service.service.TaskSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class TaskSearchController {

    private final TaskSearchService taskSearchService;
    private final ProjectSearchService projectSearchService;

    @GetMapping
    public String index() {
        return "index";
    }

    @GetMapping("/by-task")
    @ResponseBody
    public List<TaskDocument> searchTasks(@RequestParam String query) {
        return taskSearchService.searchTasks(query);
    }

    @GetMapping("/by-project")
    @ResponseBody
    public List<TaskDocument> searchTasksByProject(@RequestParam String projectName) {
        return projectSearchService.searchTasksByProjectName(projectName);
    }
} 