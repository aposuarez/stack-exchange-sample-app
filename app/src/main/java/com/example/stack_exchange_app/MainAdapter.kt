package com.example.stack_exchange_app

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.example.stack_exchange_app.model.User

class MainAdapter : RecyclerView.Adapter<MainAdapter.UserListViewHolder>() {

    interface UserListAdapterListener{
        fun onClick(user: User)
    }
    private val mList = mutableListOf<User>()

    var listener : UserListAdapterListener?= null

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): UserListViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserListViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: UserListViewHolder,
        position: Int
    ) {
        holder.onBind(mList[position])
    }

    override fun getItemCount(): Int = mList.size

    inner class UserListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val clUserContainer : ConstraintLayout by lazy { itemView.findViewById(R.id.clUserContainer) }
        private val tvReputation : TextView by lazy { itemView.findViewById(R.id.tvReputation) }
        private val tvUserName : TextView by lazy { itemView.findViewById(R.id.tvUserName) }

        fun onBind(user : User){
            tvReputation.text = user.reputation.toString()
            tvUserName.text = user.display_name
            clUserContainer.setOnClickListener {
                listener?.onClick(user)
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun submitUpdate(list: List<User>){
        mList.clear()
        mList.addAll(list)
        notifyDataSetChanged()
    }

}