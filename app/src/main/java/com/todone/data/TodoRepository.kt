package com.todone.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import java.util.UUID

data class TodoItem(
    val id: String,
    val text: String,
    val categoryId: String,
)

@Entity(tableName = "todo_data")
data class TodoEntity(
    @PrimaryKey val id: String,
    val text: String,
    val categoryid: String,
)

@Dao
interface TodoDao {
    @Query("SELECT * FROM todo_data")
    fun getAllTodos(): Flow<List<TodoEntity>>

    @Upsert
    fun upsertTodo(vararg todos: TodoEntity)
}

class TodoRepository(val context: Context) {
    @Database(entities = [TodoEntity::class], version = 1)
    abstract class AppDatabase : RoomDatabase() {
        abstract fun todoDao(): TodoDao
    }

    val db = Room.databaseBuilder(
        context,
        AppDatabase::class.java, "database-name"
    ).build()

    val todoDao = db.todoDao()

    fun getTodos(): Flow<List<TodoEntity>> {
        return todoDao.getAllTodos()
    }

    fun addNewTodo(newTodoText: String) {
        todoDao.upsertTodo(
            TodoEntity(
                UUID.randomUUID().toString(),
                newTodoText,
                "uncategorized"
            )
        )
    }
}