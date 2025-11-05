package com.zainal.posttest5_pmob_2300018098_rabu_1345_1515.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "post")
data class Post(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "username")
    val username: String,

    @ColumnInfo(name = "caption")
    val caption: String,

    @ColumnInfo(name = "imageUri")
    val imageUri: String
)
