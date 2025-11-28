package com.example.tqm_digital.user.view_models;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.tqm_digital.common.database.repositories.CommentRepository;
import com.example.tqm_digital.common.models.Comment;
import com.example.tqm_digital.common.pojo.CommentWithUser;

import java.util.List;

public class CommentViewModel extends AndroidViewModel {
    private CommentRepository repository;

    public CommentViewModel(@NonNull Application application) {
        super(application);
        repository = new CommentRepository(application);
    }

    public LiveData<List<CommentWithUser>> getComment(int articleId) {
        return repository.getComments(articleId);
    }

    public LiveData<List<CommentWithUser>> getAllComment(int articleId) {
        return repository.getAllComments(articleId);
    }

    public LiveData<Integer> count(int articleId){
        return repository.countComment(articleId);
    }

    public void insert(Comment comment){
        repository.insert(comment);
    }
}
