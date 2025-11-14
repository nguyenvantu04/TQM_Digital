package com.example.tqm_digital.common.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.tqm_digital.common.models.Comment;
import com.example.tqm_digital.common.pojo.CommentWithUser;

import java.util.List;

@Dao
public interface CommentDao {

    @Insert
    void insert(Comment comment);

    @Query("SELECT * FROM comment_table WHERE articleId = :id ORDER BY createdAt DESC LIMIT 4")
    LiveData<List<CommentWithUser>> getComments(int id);

    @Query("SELECT * FROM comment_table WHERE articleId = :id ORDER BY createdAt DESC")
    LiveData<List<CommentWithUser>> getAllComment(int id);

    @Query("SELECT COUNT(*) FROM comment_table WHERE articleId = :articleId")
    LiveData<Integer> count(int articleId);
}
