package com.asamen.felexvote.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.data.repository.OfficerRepository;
import com.asamen.felexvote.data.repository.Result;

import java.util.List;

public class OfficerViewModel extends ViewModel {

    private final OfficerRepository repository;

    public OfficerViewModel() {
        repository = new OfficerRepository();
    }

    public LiveData<Result<List<User>>> getPendingUsers(String currentRole) {
        return repository.getPendingUsers(currentRole);
    }

    public LiveData<Result<Void>> approveVoter(String userId) {
        return repository.approveVoter(userId);
    }

    public LiveData<Result<Void>> rejectVoter(String userId) {
        return repository.rejectVoter(userId);
    }
}
