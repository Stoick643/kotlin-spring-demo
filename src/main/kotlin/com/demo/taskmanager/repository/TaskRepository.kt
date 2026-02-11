package com.demo.taskmanager.repository

import com.demo.taskmanager.model.Task
import org.springframework.data.jdbc.repository.query.Query
import org.springframework.data.repository.CrudRepository
import org.springframework.stereotype.Repository

@Repository
interface TaskRepository : CrudRepository<Task, Long> {

    @Query("SELECT * FROM task WHERE status = :status")
    fun findByStatus(status: String): List<Task>

    @Query("SELECT * FROM task WHERE priority = :priority")
    fun findByPriority(priority: String): List<Task>

    @Query("SELECT * FROM task WHERE LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    fun search(keyword: String): List<Task>

    @Query("SELECT * FROM task WHERE tags LIKE CONCAT('%', :tag, '%')")
    fun findByTag(tag: String): List<Task>
}
