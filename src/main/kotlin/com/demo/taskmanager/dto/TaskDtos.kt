package com.demo.taskmanager.dto

import com.demo.taskmanager.model.Priority
import com.demo.taskmanager.model.Status
import com.demo.taskmanager.model.Task
import javax.validation.constraints.NotBlank
import javax.validation.constraints.Size
import java.time.LocalDateTime

data class CreateTaskRequest(
    @field:NotBlank(message = "Title is required")
    @field:Size(min = 3, max = 200, message = "Title must be 3-200 characters")
    val title: String,

    @field:Size(max = 2000, message = "Description must be at most 2000 characters")
    val description: String? = null,

    val priority: Priority = Priority.MEDIUM,
    val tags: List<String> = emptyList(),
    val dueDate: LocalDateTime? = null
)

data class UpdateTaskRequest(
    @field:Size(min = 3, max = 200, message = "Title must be 3-200 characters")
    val title: String? = null,

    @field:Size(max = 2000, message = "Description must be at most 2000 characters")
    val description: String? = null,

    val priority: Priority? = null,
    val status: Status? = null,
    val tags: List<String>? = null,
    val dueDate: LocalDateTime? = null
)

data class TaskResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val priority: Priority,
    val status: Status,
    val tags: List<String>,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val dueDate: LocalDateTime?,
    val overdue: Boolean
)

data class TaskSummary(
    val total: Int,
    val byStatus: Map<Status, Int>,
    val byPriority: Map<Priority, Int>,
    val overdueCount: Int
)

// Extension functions for mapping
fun Task.toResponse() = TaskResponse(
    id = id!!,
    title = title,
    description = description,
    priority = priority,
    status = status,
    tags = if (tags.isBlank()) emptyList() else tags.split(",").map { it.trim() },
    createdAt = createdAt,
    updatedAt = updatedAt,
    dueDate = dueDate,
    overdue = dueDate != null && dueDate.isBefore(LocalDateTime.now()) && status != Status.DONE
)

fun CreateTaskRequest.toEntity() = Task(
    title = title,
    description = description,
    priority = priority,
    tags = tags.joinToString(","),
    dueDate = dueDate
)
