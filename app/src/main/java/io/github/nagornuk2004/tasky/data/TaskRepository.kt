package io.github.nagornuk2004.tasky.data

import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import io.github.nagornuk2004.tasky.data.model.Task
import java.io.File

class TaskRepository(private val file: File) {
    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()
    private val taskListType = object : TypeToken<List<Task>>() {}.type

    @Synchronized
    fun load(): List<Task> {
        if (!file.exists()) return emptyList()

        return runCatching {
            gson.fromJson<List<Task>>(file.readText(), taskListType).orEmpty()
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun save(tasks: List<Task>) {
        file.parentFile?.mkdirs()

        val tempFile = File(file.parentFile, "${file.name}.tmp")
        tempFile.writeText(gson.toJson(tasks, taskListType))

        if (!tempFile.renameTo(file)) {
            file.writeText(tempFile.readText())
            tempFile.delete()
        }
    }
}
