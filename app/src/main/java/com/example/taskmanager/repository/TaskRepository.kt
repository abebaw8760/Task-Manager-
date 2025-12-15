package com.example.taskmanager.repository

import com.example.taskmanager.data.TaskDao
import com.example.taskmanager.data.TaskEntity
import com.example.taskmanager.network.AiMessage
import com.example.taskmanager.network.AiRequest
import com.example.taskmanager.network.AiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class TaskRepository(
    private val dao: TaskDao,
    private val ai: AiService
) {
    
    fun tasksFlow(): Flow<List<TaskEntity>> = dao.getAll()
    
    fun goalsFlow(): Flow<List<String>> = dao.getAllGoals()
    
    fun tasksByGoalFlow(goal: String): Flow<List<TaskEntity>> = dao.getByGoal(goal)
    
    suspend fun getTaskById(taskId: Long): TaskEntity? = withContext(Dispatchers.IO) {
        dao.getTaskById(taskId)
    }
    
    suspend fun generateTasksForGoal(goal: String): List<TaskEntity> = withContext(Dispatchers.IO) {
        val prompt = "Create a numbered list of 8–12 short tasks (one sentence each) to achieve this goal: \"$goal\". Output only numbered lines in the format '1. <task>' through 'N. <task>'. Do not include extra commentary."
        
        val messages = listOf(
            AiMessage(role = "user", content = prompt)
        )
        
        val response = ai.generate(AiRequest(messages = messages, max_tokens = 500))
        val text = response.choices.firstOrNull()?.message?.content ?: ""
        
        val parsedLines = parseNumberedList(text)
        
        // Get the highest position for this goal to continue numbering
        val existingTasks = dao.getAll().first()
        val maxPosition = existingTasks.filter { it.goal == goal }.maxOfOrNull { it.position } ?: -1
        
        val taskEntities = parsedLines.mapIndexed { index, line ->
            TaskEntity(
                goal = goal,
                description = line,
                position = maxPosition + index + 1,
                completed = false
            )
        }
        
        dao.insertAll(taskEntities)
        
        return@withContext taskEntities
    }
    
    suspend fun toggleComplete(task: TaskEntity) = withContext(Dispatchers.IO) {
        val updatedTask = task.copy(completed = !task.completed)
        dao.update(updatedTask)
    }
    
    private fun parseNumberedList(text: String): List<String> {
        return text.lines()
            .filter { it.isNotBlank() }
            .mapNotNull { line ->
                // Match patterns like "1. Task description" or "1) Task description"
                val regex = """^\s*\d+[.)]\s*(.+)$""".toRegex()
                regex.find(line)?.groupValues?.get(1)?.trim()
            }
    }
}

