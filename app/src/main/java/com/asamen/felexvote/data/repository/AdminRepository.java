package com.asamen.felexvote.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.asamen.felexvote.data.model.Candidate;
import com.asamen.felexvote.data.model.Election;
import com.asamen.felexvote.data.model.PoliticalParty;
import com.asamen.felexvote.data.model.User;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminRepository {

    private static final String COL_ELECTIONS  = "elections";
    private static final String COL_CANDIDATES = "candidates";
    private static final String COL_PARTIES    = "political_parties";
    private static final String COL_USERS      = "users";

    private final FirebaseFirestore db;

    public AdminRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // --- Candidates ---
    public LiveData<Result<Void>> addCandidate(Candidate candidate) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_CANDIDATES).add(candidate)
            .addOnSuccessListener(ref -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public LiveData<Result<Void>> updateCandidate(Candidate candidate) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_CANDIDATES).document(candidate.getCandidateId())
            .set(candidate)
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public LiveData<Result<Void>> deleteCandidate(String candidateId) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_CANDIDATES).document(candidateId).delete()
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    // --- Political Parties ---
    public LiveData<Result<Void>> addParty(PoliticalParty party) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_PARTIES).add(party)
            .addOnSuccessListener(ref -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public LiveData<Result<Void>> updateParty(PoliticalParty party) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_PARTIES).document(party.getPartyId())
            .set(party)
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public LiveData<Result<Void>> deleteParty(String partyId) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_PARTIES).document(partyId).delete()
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    // --- Elections ---
    public LiveData<Result<Void>> createElection(Election election) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_ELECTIONS).add(election)
            .addOnSuccessListener(ref -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public LiveData<Result<Void>> updateElection(Election election) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_ELECTIONS).document(election.getElectionId())
            .set(election)
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public LiveData<Result<Void>> deleteElection(String electionId) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_ELECTIONS).document(electionId).delete()
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public LiveData<Result<Void>> updateElectionStatus(String electionId, String status) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_ELECTIONS).document(electionId)
            .update("status", status)
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public LiveData<Result<Void>> publishResults(String electionId) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_ELECTIONS).document(electionId)
            .update("resultsPublished", true, "status", Election.STATUS_CLOSED)
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    // --- All Elections (real-time) ---
    public LiveData<Result<List<Election>>> getAllElections() {
        MutableLiveData<Result<List<Election>>> result = new MutableLiveData<>();
        result.setValue(Result.loading());
        db.collection(COL_ELECTIONS)
            .addSnapshotListener((snapshots, e) -> {
                if (e != null) { result.setValue(Result.error(e.getMessage())); return; }
                List<Election> list = new ArrayList<>();
                if (snapshots != null)
                    for (QueryDocumentSnapshot doc : snapshots)
                        list.add(doc.toObject(Election.class));
                result.setValue(Result.success(list));
            });
        return result;
    }

    // --- Voters ---
    public LiveData<Result<List<User>>> getAllVoters() {
        MutableLiveData<Result<List<User>>> result = new MutableLiveData<>();
        db.collection(COL_USERS)
            .whereEqualTo("role", User.ROLE_VOTER)
            .addSnapshotListener((snapshots, e) -> {
                if (e != null) { result.setValue(Result.error(e.getMessage())); return; }
                List<User> list = new ArrayList<>();
                if (snapshots != null)
                    for (QueryDocumentSnapshot doc : snapshots)
                        list.add(doc.toObject(User.class));
                result.setValue(Result.success(list));
            });
        return result;
    }

    public LiveData<Result<Void>> promoteToOfficer(String identifier) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        result.setValue(Result.loading());

        String field = identifier.contains("@") ? "email" : "nationalId";

        db.collection(COL_USERS)
            .whereEqualTo(field, identifier)
            .get()
            .addOnSuccessListener(docs -> {
                if (docs != null && !docs.isEmpty()) {
                    String userId = docs.getDocuments().get(0).getId();
                    db.collection(COL_USERS).document(userId)
                        .update("role", User.ROLE_OFFICER, "status", User.STATUS_APPROVED)
                        .addOnSuccessListener(v -> result.setValue(Result.success(null)))
                        .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
                } else {
                    result.setValue(Result.error("User not found."));
                }
            })
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));

        return result;
    }
}
