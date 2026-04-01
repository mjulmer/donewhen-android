package com.todone.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

@Serializable
data class DatesHolder(
    val dates: List<LocalDate>,
)

@Entity(tableName = "todo_data")
data class TodoEntity(
    @PrimaryKey val id: String,
    val text: String,
    val notes: String,
    val categoryid: String,
    val datescompleted: DatesHolder,
)

class Converters {
    var formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    @TypeConverter
    fun deserializeDates(value: String): DatesHolder {
        if (value.isEmpty()) {
            return DatesHolder(emptyList())
        }
        val dates = value.split(",").map { LocalDate.parse(it, formatter) }
        return DatesHolder(dates)
    }

    @TypeConverter
    fun serializeDates(datesHolder: DatesHolder): String {
        return datesHolder.dates.joinToString(",") { it.format(formatter) }
    }
}

@Dao
interface TodoDao {
    @Query("SELECT * FROM todo_data")
    fun getAllTodos(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todo_data WHERE id = :id")
    fun getTodo(id: String): TodoEntity

    @Upsert
    fun upsertTodo(vararg todos: TodoEntity)
}

class TodoRepository(val context: Context) {
    @Database(entities = [TodoEntity::class], version = 1)
    @TypeConverters(Converters::class)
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
                "",
                "uncategorized",
                DatesHolder(emptyList())
            )
        )
    }

    fun addDate(id: String, date: LocalDate) {
        val task = todoDao.getTodo(id)
        todoDao.upsertTodo(
            TodoEntity(
                task.id,
                task.text,
                task.notes,
                task.categoryid,
                DatesHolder(task.datescompleted.dates + date)
            )
        )
    }
}