package com.asamen.felexvote.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.asamen.felexvote.data.model.Candidate;
import com.asamen.felexvote.data.model.Election;
import com.asamen.felexvote.data.model.PoliticalParty;
import com.asamen.felexvote.data.model.Region;
import com.asamen.felexvote.data.repository.ElectionRepository;
import com.asamen.felexvote.data.repository.Result;

import java.util.List;

public class ElectionViewModel extends ViewModel {

    private final ElectionRepository repository;

    public ElectionViewModel() {
        repository = new ElectionRepository();
    }

    public LiveData<Result<List<Election>>> getActiveElections() {
        return repository.getActiveElections();
    }

    public LiveData<Result<List<Election>>> getAllElections() {
        return repository.getAllElections();
    }

    public LiveData<Result<List<Candidate>>> getCandidates(String electionId) {
        return repository.getCandidates(electionId);
    }

    public LiveData<Result<List<PoliticalParty>>> getParties() {
        return repository.getParties();
    }

    public LiveData<Result<List<Region>>> getRegions() {
        return repository.getRegions();
    }
}
