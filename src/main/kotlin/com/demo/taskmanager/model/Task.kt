package com.demo.taskmanager.model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime

enum class Priority { LOW, MEDIUM, HIGH, CRITICAL }
enum class Status { TODO, IN_PROGRESS, DONE, CANCELLED }

@Table("task")
data class Task(
    @Id
    val id: Long? = null,
    val title: String,
    val description: String? = null,
    val priority: Priority = Priority.MEDIUM,
    val status: Status = Status.TODO,
    val tags: String = "",
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now(),
    val dueDate: LocalDateTime? = null
)
