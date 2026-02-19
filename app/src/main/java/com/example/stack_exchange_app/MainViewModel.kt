package com.example.stack_exchange_app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.stack_exchange_app.api.UserRepository
import com.example.stack_exchange_app.database.AppDatabase
import com.example.stack_exchange_app.model.User
import kotlinx.coroutines.launch

//TODO: Improve implementation by using dependency injection.
class MainViewModel(application: Application) : AndroidViewModel(application) {


    private val repository: UserRepository
    private val _users = MutableLiveData<List<User>>()
    val users: LiveData<List<User>> = _users

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _searchName = MutableLiveData<String>(null)
    val searchName: LiveData<String> = _searchName

    private val _page = MutableLiveData<Int>(1)
    val page: LiveData<Int> = _page

    init {
        val userDao = AppDatabase.getDatabase(application).userDao()
        repository = UserRepository(userDao)
        getUsers()
    }

    fun getUsers(didScroll : Boolean = false) {
        if (loading.value == true) return
        _loading.postValue(true)

        viewModelScope.launch {
            val userList = mutableListOf<User>()
            userList.addAll(repository.getAllUsers())

            if (!didScroll && searchName.value == null && userList.isNotEmpty()) {
                // Don't call api anymore to prevent reaching
                // the stack exchange API rate limits and
                // just show the list from the database.
                _users.postValue(userList)
                _loading.postValue(false)
                return@launch
            }
            else {
                try {
                    repository.getUsers(searchName.value, page.value ?: 1)
                    _users.postValue(repository.getAllUsers())
                    _loading.postValue(false)
                    _page.postValue(page.value?.plus(1))
                } catch (e: Exception) {
                    e.printStackTrace()
                    _loading.postValue(false)
                }
            }
        }
    }

    fun setSearchName(name: String) = _searchName.postValue(name)

    fun resetPage() = _page.postValue(1)

}