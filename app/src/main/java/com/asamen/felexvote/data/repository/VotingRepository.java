package com.asamen.felexvote.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.asamen.felexvote.data.model.Vote;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.HashMap;
import java.util.Map;

public class VotingRepository {

    private static final String COL_VOTES         = "votes";
    private static final String COL_PARTICIPATION = "voter_participations";
    private static final String COL_CANDIDATES    = "candidates";

    private final FirebaseFirestore db;
    private final FirebaseAuth      auth;

    public VotingRepository() {
        db   = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    /**
     * Checks if the current user has already voted in the given election.
     */
    public LiveData<Result<Boolean>> hasVoted(String electionId) {
        MutableLiveData<Result<Boolean>> result = new MutableLiveData<>();
        String uid = auth.getCurrentUser().getUid();
        db.collection(COL_PARTICIPATION).document(uid).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    String votedElection = doc.getString("electionId");
                    result.setValue(Result.success(electionId.equals(votedElection)));
                } else {
                    result.setValue(Result.success(false));
                }
            })
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    /**
     * Atomically:
     * 1. Writes participation record (prevents double voting)
     * 2. Writes anonymous vote (no userId link — ensures secrecy)
     * 3. Increments candidate voteCount
     */
    public LiveData<Result<Void>> castVote(String candidateId, String electionId) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        result.setValue(Result.loading());

        String uid             = auth.getCurrentUser().getUid();
        String participationId = uid; // keyed by user, only one record per user

        // First check participation to prevent race conditions
        db.collection(COL_PARTICIPATION).document(participationId).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    result.setValue(Result.error("You have already voted in this election."));
                    return;
                }
                commitVote(uid, candidateId, electionId, result);
            })
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));

        return result;
    }

    private void commitVote(String uid, String candidateId, String electionId,
                             MutableLiveData<Result<Void>> result) {
        WriteBatch batch = db.batch();

        // 1. Mark participation (prevents double voting)
        Map<String, Object> participation = new HashMap<>();
        participation.put("electionId", electionId);
        participation.put("timestamp", FieldValue.serverTimestamp());
        batch.set(db.collection(COL_PARTICIPATION).document(uid), participation);

        // 2. Write anonymous vote (NO userId stored)
        Vote vote = new Vote(candidateId, electionId);
        batch.set(db.collection(COL_VOTES).document(), vote);

        // 3. Increment candidate vote count
        batch.update(
            db.collection(COL_CANDIDATES).document(candidateId),
            "voteCount", FieldValue.increment(1)
        );

        batch.commit()
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
    }
}
