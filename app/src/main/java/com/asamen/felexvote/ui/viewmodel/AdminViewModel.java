package com.asamen.felexvote.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.asamen.felexvote.data.model.Candidate;
import com.asamen.felexvote.data.model.Election;
import com.asamen.felexvote.data.model.PoliticalParty;
import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.data.repository.AdminRepository;
import com.asamen.felexvote.data.repository.Result;

import java.util.List;

public class AdminViewModel extends ViewModel {

    private final AdminRepository repository;

    public AdminViewModel() {
        repository = new AdminRepository();
    }

    public LiveData<Result<Void>> addCandidate(Candidate candidate) {
        return repository.addCandidate(candidate);
    }

    public LiveData<Result<Void>> updateCandidate(Candidate candidate) {
        return repository.updateCandidate(candidate);
    }

    public LiveData<Result<Void>> deleteCandidate(String candidateId) {
        return repository.deleteCandidate(candidateId);
    }

    public LiveData<Result<Void>> addParty(PoliticalParty party) {
        return repository.addParty(party);
    }

    public LiveData<Result<Void>> updateParty(PoliticalParty party) {
        return repository.updateParty(party);
    }

    public LiveData<Result<Void>> deleteParty(String partyId) {
        return repository.deleteParty(partyId);
    }

    public LiveData<Result<Void>> createElection(Election election) {
        return repository.createElection(election);
    }

    public LiveData<Result<Void>> updateElection(Election election) {
        return repository.updateElection(election);
    }

    public LiveData<Result<Void>> deleteElection(String electionId) {
        return repository.deleteElection(electionId);
    }

    public LiveData<Result<Void>> updateElectionStatus(String electionId, String status) {
        return repository.updateElectionStatus(electionId, status);
    }

    public LiveData<Result<Void>> publishResults(String electionId) {
        return repository.publishResults(electionId);
    }

    public LiveData<Result<List<Election>>> getAllElections() {
        return repository.getAllElections();
    }

    public LiveData<Result<List<User>>> getAllVoters() {
        return repository.getAllVoters();
    }

    public LiveData<Result<Void>> promoteToOfficer(String identifier) {
        return repository.promoteToOfficer(identifier);
    }
}
