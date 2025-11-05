package com.zainal.posttest5_pmob_2300018098_rabu_1345_1515.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface PostDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(post: Post)

    @Update
    fun update(post: Post)

    @Delete
    fun delete(post: Post)

    @Query("SELECT * FROM post ORDER BY id DESC")
    fun getAllPosts(): LiveData<List<Post>>
}
