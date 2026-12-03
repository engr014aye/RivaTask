package com.baghammai.rivatask.di

import android.content.Context
import com.baghammai.rivatask.data.local.RivaTaskDatabase
import com.baghammai.rivatask.data.repository.TaskRepositoryImpl
import com.baghammai.rivatask.domain.repository.TaskRepository

interface AppContainer {
    val taskRepository: TaskRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val database: RivaTaskDatabase by lazy {
        RivaTaskDatabase.getInstance(context)
    }

    override val taskRepository: TaskRepository by lazy {
        TaskRepositoryImpl(
            taskDao = database.taskDao(),
            subtaskDao = database.subtaskDao()
        )
    }
}
