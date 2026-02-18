package com.example.stack_exchange_app.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.stack_exchange_app.model.User

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)

    @Query("SELECT * FROM users ORDER BY display_name DESC")
    suspend fun getAllUsers(): List<User>

    @Query("SELECT * FROM users WHERE display_name LIKE '%' || :name || '%' ORDER BY reputation DESC")
    suspend fun findUser(name: String): User

    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()
}
