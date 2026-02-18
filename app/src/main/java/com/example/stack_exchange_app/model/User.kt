package com.example.stack_exchange_app.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "users")
data class User (
    @PrimaryKey
    var user_id: Int,
    var display_name: String,
    var reputation: Int,
    var location: String ?= "",
    var creation_date: String,
    var profile_image: String ?= "",
) : Parcelable