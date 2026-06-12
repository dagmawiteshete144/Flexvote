package com.asamen.felexvote.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.data.repository.VotingRepository;

public class VotingViewModel extends ViewModel {

    private final VotingRepository repository;

    public VotingViewModel() {
        repository = new VotingRepository();
    }

    public LiveData<Result<Boolean>> hasVoted(String electionId) {
        return repository.hasVoted(electionId);
    }

    public LiveData<Result<Void>> castVote(String candidateId, String electionId) {
        return repository.castVote(candidateId, electionId);
    }
}
