package com.asamen.felexvote.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.asamen.felexvote.data.model.Candidate;
import com.asamen.felexvote.data.model.Election;
import com.asamen.felexvote.data.model.PoliticalParty;
import com.asamen.felexvote.data.model.Region;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ElectionRepository {

    private static final String COL_ELECTIONS  = "elections";
    private static final String COL_CANDIDATES = "candidates";
    private static final String COL_PARTIES    = "political_parties";
    private static final String COL_REGIONS    = "regions";

    private final FirebaseFirestore db;

    public ElectionRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public LiveData<Result<List<Election>>> getActiveElections() {
        MutableLiveData<Result<List<Election>>> result = new MutableLiveData<>();
        result.setValue(Result.loading());
        db.collection(COL_ELECTIONS)
            .whereEqualTo("status", Election.STATUS_ACTIVE)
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

    public LiveData<Result<List<Election>>> getAllElections() {
        MutableLiveData<Result<List<Election>>> result = new MutableLiveData<>();
        result.setValue(Result.loading());
        db.collection(COL_ELECTIONS)
            .orderBy("startDate")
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

    public LiveData<Result<List<Candidate>>> getCandidates(String electionId) {
        MutableLiveData<Result<List<Candidate>>> result = new MutableLiveData<>();
        result.setValue(Result.loading());
        
        com.google.firebase.firestore.Query query = db.collection(COL_CANDIDATES);
        if (electionId != null && !electionId.isEmpty()) {
            query = query.whereEqualTo("electionId", electionId);
        }
        
        query.addSnapshotListener((snapshots, e) -> {
            if (e != null) { result.setValue(Result.error(e.getMessage())); return; }
            List<Candidate> list = new ArrayList<>();
            if (snapshots != null)
                for (QueryDocumentSnapshot doc : snapshots)
                    list.add(doc.toObject(Candidate.class));
            result.setValue(Result.success(list));
        });
        return result;
    }

    public LiveData<Result<List<PoliticalParty>>> getParties() {
        MutableLiveData<Result<List<PoliticalParty>>> result = new MutableLiveData<>();
        result.setValue(Result.loading());
        db.collection(COL_PARTIES)
            .addSnapshotListener((snapshots, e) -> {
                if (e != null) { result.setValue(Result.error(e.getMessage())); return; }
                List<PoliticalParty> list = new ArrayList<>();
                if (snapshots != null)
                    for (QueryDocumentSnapshot doc : snapshots)
                        list.add(doc.toObject(PoliticalParty.class));
                result.setValue(Result.success(list));
            });
        return result;
    }

    public LiveData<Result<List<Region>>> getRegions() {
        MutableLiveData<Result<List<Region>>> result = new MutableLiveData<>();
        db.collection(COL_REGIONS).get()
            .addOnSuccessListener(snapshots -> {
                List<Region> list = new ArrayList<>();
                for (QueryDocumentSnapshot doc : snapshots)
                    list.add(doc.toObject(Region.class));
                result.setValue(Result.success(list));
            })
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }
}
