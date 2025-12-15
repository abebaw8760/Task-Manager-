package com.example.taskmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskmanager.data.TaskEntity
import com.example.taskmanager.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repo: TaskRepository
) : ViewModel() {
    
    val tasks: StateFlow<List<TaskEntity>> = repo.tasksFlow()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    
    val goals: StateFlow<List<String>> = repo.goalsFlow()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )
    
    private val goalTasksCache = mutableMapOf<String, StateFlow<List<TaskEntity>>>()
    
    fun getTasksForGoal(goal: String): StateFlow<List<TaskEntity>> {
        return goalTasksCache.getOrPut(goal) {
            repo.tasksByGoalFlow(goal)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    emptyList()
                )
        }
    }
    
    suspend fun getTaskById(taskId: Long): TaskEntity? {
        return repo.getTaskById(taskId)
    }
    
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    
    fun generate(goal: String) {
        viewModelScope.launch {
            try {
                _loading.value = true
                _error.value = null
                repo.generateTasksForGoal(goal)
            } catch (e: Exception) {
                _error.value = "Failed to generate tasks: ${e.message ?: "Unknown error"}"
                e.printStackTrace()
            } finally {
                _loading.value = false
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun toggle(task: TaskEntity) {
        viewModelScope.launch {
            repo.toggleComplete(task)
        }
    }
}

