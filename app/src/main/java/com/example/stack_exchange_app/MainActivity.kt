package com.example.stack_exchange_app

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stack_exchange_app.databinding.ActivityMainBinding
import com.example.stack_exchange_app.model.User
import com.example.stack_exchange_app.ui.UserDetailsBottomSheet

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    private val userListAdapter : MainAdapter = MainAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        bindView()
    }

    private fun bindView() {
        binding.searchButton.setOnClickListener {
            viewModel.setSearchName(binding.searchEditText.text.toString())
        }

        val rvLayoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.VERTICAL, false)
        binding.recyclerView.apply {
            layoutManager = rvLayoutManager
            adapter = userListAdapter
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    if (dy <= 0) return // Only check when scrolling down

                    val totalItemCount = rvLayoutManager.itemCount
                    val lastVisibleItemPosition = rvLayoutManager.findLastVisibleItemPosition()

                    if (viewModel.loading.value == false) {
                        if (lastVisibleItemPosition >= totalItemCount - 1) {
                            viewModel.getUsers(true)
                        }
                    }
                }
            })
        }

        userListAdapter.listener = object : MainAdapter.UserListAdapterListener {
            override fun onClick(user: User) {
                showUserInfo(user)
            }
        }

        viewModel.users.observe(this) { users ->
            userListAdapter.submitUpdate(users)
        }

        viewModel.loading.observe(this) { isLoading ->
            if (isLoading) {
                binding.tvLoading.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
            } else {
                binding.tvLoading.visibility = View.GONE
                binding.recyclerView.visibility = View.VISIBLE
            }
        }

        viewModel.searchName.observe(this) {
            //Reset page when search name changes.
            viewModel.resetPage()
        }

    }

    private fun showUserInfo(user: User) {
        val userDetailsSheet = UserDetailsBottomSheet.newInstance(user)
        userDetailsSheet.show(supportFragmentManager, UserDetailsBottomSheet.TAG)
    }

}
