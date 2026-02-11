package com.demo.taskmanager.service

import com.demo.taskmanager.dto.*
import com.demo.taskmanager.exception.InvalidTransitionException
import com.demo.taskmanager.exception.TaskNotFoundException
import com.demo.taskmanager.model.Priority
import com.demo.taskmanager.model.Status
import com.demo.taskmanager.model.Task
import com.demo.taskmanager.repository.TaskRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class TaskService(private val repository: TaskRepository) {

    // Valid status transitions
    private val validTransitions = mapOf(
        Status.TODO to setOf(Status.IN_PROGRESS, Status.CANCELLED),
        Status.IN_PROGRESS to setOf(Status.DONE, Status.TODO, Status.CANCELLED),
        Status.DONE to setOf(Status.TODO),           // reopen
        Status.CANCELLED to setOf(Status.TODO)        // reopen
    )

    // comment
    fun create(request: CreateTaskRequest): TaskResponse {
        val task = repository.save(request.toEntity())
        return task.toResponse()
    }

    fun getFibonacci_2(n: Int): Long {
        if (n <= 0) return 0
        if (n == 1) return 1

        var prev = 0L
        var current = 1L

        for (i in 2..n) {
            val next = prev + current
            prev = current
            current = next
        }

        return current
    }

    fun getFibonacci(n: Int): Long {
        if (n <= 0) return 0
        if (n == 1) return 1

        var prev = 0L
        var current = 1L

        for (i in 2..n) {
            val next = prev + current
            prev = current
            current = next
        }

        return current
    }

    fun getById(id: Long): TaskResponse {
        val task = repository.findById(id).orElseThrow { TaskNotFoundException(id) }
        return task.toResponse()
    }

    fun getAll(status: Status?, priority: Priority?, tag: String?, search: String?): List<TaskResponse> {
        val tasks: List<Task> = when {
            search != null   -> repository.search(search)
            status != null   -> repository.findByStatus(status.name)
            priority != null -> repository.findByPriority(priority.name)
            tag != null      -> repository.findByTag(tag)
            else             -> repository.findAll().toList()
        }
        return tasks.map { it.toResponse() }
    }

    fun update(id: Long, request: UpdateTaskRequest): TaskResponse {
        val existing = repository.findById(id).orElseThrow { TaskNotFoundException(id) }

        // Validate status transition if status is changing
        if (request.status != null && request.status != existing.status) {
            val allowed = validTransitions[existing.status] ?: emptySet()
            if (request.status !in allowed) {
                throw InvalidTransitionException(existing.status.name, request.status.name)
            }
        }

        val updated = existing.copy(
            title = request.title ?: existing.title,
            description = request.description ?: existing.description,
            priority = request.priority ?: existing.priority,
            status = request.status ?: existing.status,
            tags = request.tags?.joinToString(",") ?: existing.tags,
            dueDate = request.dueDate ?: existing.dueDate,
            updatedAt = LocalDateTime.now()
        )

        return repository.save(updated).toResponse()
    }

    fun delete(id: Long) {
        if (!repository.existsById(id)) throw TaskNotFoundException(id)
        repository.deleteById(id)
    }

    fun getSummary(): TaskSummary {
        val all = repository.findAll().toList()
        val now = LocalDateTime.now()
        return TaskSummary(
            total = all.size,
            byStatus = all.groupBy { it.status }.mapValues { it.value.size },
            byPriority = all.groupBy { it.priority }.mapValues { it.value.size },
            overdueCount = all.count { it.dueDate != null && it.dueDate.isBefore(now) && it.status != Status.DONE }
        )
    }
}
