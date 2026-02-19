package com.example.stack_exchange_app.api

import com.example.stack_exchange_app.db.UserDao
import com.example.stack_exchange_app.model.User
import com.example.stack_exchange_app.model.UserApiResponse
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

class UserRepository(private val userDao: UserDao) {

    private val client = OkHttpClient()
    private val gson = Gson()

    suspend fun getUsers(name: String? = null, page: Int = 1) {

        withContext(Dispatchers.IO) {
            //TODO: Hide base url in an env variable instead.
            val url = if (name != null) "https://api.stackexchange.com/2.3/users?page=$page&pagesize=20&order=desc&sort=name&inname=$name&site=stackoverflow"
            else "https://api.stackexchange.com/2.3/users?page=$page&pagesize=20&order=desc&sort=name&site=stackoverflow"

            val request = Request.Builder()
                .url(url)
                .build()

            try {
                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    if (responseBody != null) {
                        val apiResponse = gson.fromJson(responseBody, UserApiResponse::class.java)
                        if (page == 1) {
                            userDao.deleteAllUsers()
                        }
                        userDao.insertUsers(apiResponse.items)
                    }
                } else {
                    //TODO: Return a error response so we can show error dialog.
                    throw IOException("Unexpected code $response")
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    suspend fun getAllUsers(): List<User> = userDao.getAllUsers()
}