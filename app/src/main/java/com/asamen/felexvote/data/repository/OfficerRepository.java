package com.asamen.felexvote.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.asamen.felexvote.data.model.User;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OfficerRepository {

    private static final String COL_USERS = "users";

    private final FirebaseFirestore db;

    public OfficerRepository() {
        db = FirebaseFirestore.getInstance();
    }

    /** Get all users with PENDING status awaiting approval, filtered by role access */
    public LiveData<Result<List<User>>> getPendingUsers(String currentRole) {
        MutableLiveData<Result<List<User>>> result = new MutableLiveData<>();
        result.setValue(Result.loading());
        
        com.google.firebase.firestore.Query query;
        if (User.ROLE_ADMIN.equals(currentRole)) {
            // Admins can approve both Voters and Officers
            query = db.collection(COL_USERS)
                .whereEqualTo("status", User.STATUS_PENDING);
        } else {
            // Officers can only approve Voters
            query = db.collection(COL_USERS)
                .whereEqualTo("role", User.ROLE_VOTER)
                .whereEqualTo("status", User.STATUS_PENDING);
        }

        query.addSnapshotListener((snapshots, e) -> {
            if (e != null) { result.setValue(Result.error(e.getMessage())); return; }
            List<User> list = new ArrayList<>();
            if (snapshots != null) {
                for (QueryDocumentSnapshot doc : snapshots) {
                    list.add(doc.toObject(User.class));
                }
            }
            result.setValue(Result.success(list));
        });
        return result;
    }

    /** Approve a voter registration */
    public LiveData<Result<Void>> approveVoter(String userId) {
        return updateVoterStatus(userId, User.STATUS_APPROVED);
    }

    /** Reject a voter registration */
    public LiveData<Result<Void>> rejectVoter(String userId) {
        return updateVoterStatus(userId, User.STATUS_REJECTED);
    }

    private LiveData<Result<Void>> updateVoterStatus(String userId, String status) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(COL_USERS).document(userId)
            .update("status", status)
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }
}
