package com.example.tqm_digital.admin.view_models;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.tqm_digital.common.database.repositories.UserRepository;
import com.example.tqm_digital.common.models.User;
import java.util.List;

public class UserManagerViewModel extends AndroidViewModel {

    private final UserRepository userRepository;
    private final LiveData<List<User>> allUsers;

    public UserManagerViewModel(@NonNull Application application) {
        super(application);
        userRepository = new UserRepository(application);
        allUsers = userRepository.getAllUsers();
    }

    public LiveData<List<User>> getAllUsers() {
        return allUsers;
    }

    public void insert(User user) {
        userRepository.registerUser(user, new UserRepository.RegistrationCallback() {
            @Override
            public void onSuccess() {
                // Handle success
            }

            @Override
            public void onError(String errorMessage) {
                // Handle error
            }
        });
    }

    public void update(User user) {
        userRepository.updateUser(user, new UserRepository.UpdateCallback() {
            @Override
            public void onSuccess() {
                // Handle success
            }

            @Override
            public void onError(String errorMessage) {
                // Handle error
            }
        });
    }

    public void delete(User user) {
        userRepository.deleteUser(user, new UserRepository.DeleteCallback() {
            @Override
            public void onSuccess() {
                // Handle success
            }

            @Override
            public void onError(String errorMessage) {
                // Handle error
            }
        });
    }
}