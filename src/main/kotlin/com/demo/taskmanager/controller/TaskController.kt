package com.demo.taskmanager.controller

import com.demo.taskmanager.dto.CreateTaskRequest
import com.demo.taskmanager.dto.TaskResponse
import com.demo.taskmanager.dto.TaskSummary
import com.demo.taskmanager.dto.UpdateTaskRequest
import com.demo.taskmanager.model.Priority
import com.demo.taskmanager.model.Status
import com.demo.taskmanager.service.TaskService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import javax.validation.Valid

@RestController
@RequestMapping("/api/tasks")
class TaskController(private val service: TaskService) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateTaskRequest): TaskResponse =
        service.create(request)

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): TaskResponse =
        service.getById(id)

    @GetMapping
    fun getAll(
        @RequestParam(required = false) status: Status?,
        @RequestParam(required = false) priority: Priority?,
        @RequestParam(required = false) tag: String?,
        @RequestParam(required = false) search: String?
    ): List<TaskResponse> =
        service.getAll(status, priority, tag, search)

    @PatchMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: UpdateTaskRequest): TaskResponse =
        service.update(id, request)

    // comment
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) =
        service.delete(id)

    @GetMapping("/summary")
    fun getSummary(): TaskSummary =
        service.getSummary()
}
