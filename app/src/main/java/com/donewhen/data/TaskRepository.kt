package com.donewhen.data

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

data class TasksHolder(
    val taskIds: List<String>,
)

@Entity(tableName = "task_data")
data class TaskEntity(
    @PrimaryKey val id: String,
    val text: String,
    val notes: String,
    val datescompleted: DatesHolder,
)

@Entity(tableName = "category_data")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val text: String,
    val tasks: TasksHolder,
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

    @TypeConverter
    fun deserializeTaskIds(value: String): TasksHolder {
        if (value.isEmpty()) {
            return TasksHolder(emptyList())
        }
        return TasksHolder(value.split(","))
    }

    @TypeConverter
    fun serializeTaskIds(tasksHolder: TasksHolder): String {
        return tasksHolder.taskIds.joinToString(",")
    }
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM task_data")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM task_data WHERE id = :id")
    fun getTask(id: String): TaskEntity

    @Query("SELECT * FROM task_data WHERE id = :id")
    fun getTaskFlow(id: String): Flow<TaskEntity>

    @Upsert
    fun upsertTask(vararg tasks: TaskEntity)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM category_data")
    fun getCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM category_data WHERE id = :categoryid")
    fun getCategory(categoryid: String): CategoryEntity?

    @Upsert
    fun upsertCategory(categoryEntity: CategoryEntity)
}

class TaskRepository(val context: Context) {
    // TODO: export schema once the schema is finalized
    // https://stackoverflow.com/questions/44322178/room-schema-export-directory-is-not-provided-to-the-annotation-processor-so-we
    @Database(
        entities = [TaskEntity::class, CategoryEntity::class],
        version = 1,
        exportSchema = false
    )
    @TypeConverters(Converters::class)
    abstract class AppDatabase : RoomDatabase() {
        abstract fun taskDao(): TaskDao
        abstract fun categoryDao(): CategoryDao
    }

    val db = Room.databaseBuilder(
        context,
        AppDatabase::class.java, "database-name"
    ).build()

    val taskDao = db.taskDao()
    val categoryDao = db.categoryDao()

    fun getTasks(): Flow<List<TaskEntity>> {
        return taskDao.getAllTasks()
    }

    fun getTask(id: String): Flow<TaskEntity> {
        return taskDao.getTaskFlow(id)
    }

    fun addNewTask(newTaskText: String, categoryid: String) {
        val newUUID = UUID.randomUUID().toString()
        taskDao.upsertTask(
            TaskEntity(
                newUUID,
                newTaskText,
                "",
                DatesHolder(emptyList())
            )
        )
        val category = getCategoryOrDefault(categoryid)
        categoryDao.upsertCategory(category.copy(tasks = TasksHolder(category.tasks.taskIds + newUUID)))

    }

    fun editTask(taskEntity: TaskEntity, oldCategoryId: String?, newCategoryId: String?) {
        taskDao.upsertTask(taskEntity)
        if (newCategoryId != null) {
            changeTaskCategory(taskEntity.id, oldCategoryId, newCategoryId)
        }
    }

    fun changeTaskCategory(taskId: String, oldCategoryId: String?, newCategoryId: String) {
        // TODO implement
    }

    fun addDate(id: String, date: LocalDate) {
        val task = taskDao.getTask(id)
        taskDao.upsertTask(task.copy(datescompleted = DatesHolder(task.datescompleted.dates + date)))
    }

    fun getCategories(): Flow<List<CategoryEntity>> {
        return categoryDao.getCategories()
    }

    fun updateTasksInCategory(categoryid: String, taskIds: List<String>) {
        val category = getCategoryOrDefault(categoryid)
        categoryDao.upsertCategory(category.copy(tasks = TasksHolder(taskIds)))
    }

    private fun getCategoryOrDefault(categoryid: String): CategoryEntity {
        return categoryDao.getCategory(categoryid) ?: CategoryEntity(
            categoryid,
            if (categoryid == "uncategorized") "Uncategorized" else "New Category",
            TasksHolder(emptyList<String>())
        )
    }
}