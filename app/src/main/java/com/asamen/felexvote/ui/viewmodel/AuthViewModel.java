package com.asamen.felexvote.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.data.repository.AuthRepository;
import com.asamen.felexvote.data.repository.Result;

public class AuthViewModel extends ViewModel {

    private final AuthRepository repository;

    private final MutableLiveData<Boolean> _logoutEvent = new MutableLiveData<>();
    public  final LiveData<Boolean>         logoutEvent  = _logoutEvent;

    public AuthViewModel() {
        repository = new AuthRepository();
    }

    public boolean isLoggedIn() {
        return repository.isLoggedIn();
    }

    public LiveData<Result<User>> login(String email, String password) {
        return repository.login(email, password);
    }

    public LiveData<Result<User>> register(String email, String password, User userProfile) {
        return repository.register(email, password, userProfile);
    }

    public LiveData<Result<User>> fetchCurrentUser() {
        return repository.fetchCurrentUserProfile();
    }

    public LiveData<Result<Void>> updateUserProfile(User user) {
        return repository.updateUserProfile(user);
    }

    public LiveData<Result<Boolean>> checkUserExists(String nationalId, String phone) {
        return repository.checkUserExists(nationalId, phone);
    }

    public void logout() {
        repository.logout();
        _logoutEvent.setValue(true);
    }
}
