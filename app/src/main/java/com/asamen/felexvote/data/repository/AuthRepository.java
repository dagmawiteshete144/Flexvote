package com.asamen.felexvote.data.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.asamen.felexvote.data.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthRepository {

    private static final String USERS_COLLECTION = "users";

    private final FirebaseAuth      auth;
    private final FirebaseFirestore db;

    public AuthRepository() {
        auth = FirebaseAuth.getInstance();
        db   = FirebaseFirestore.getInstance();
    }

    public FirebaseUser getCurrentFirebaseUser() {
        return auth.getCurrentUser();
    }

    /** Register a new user: creates Firebase Auth account then stores profile in Firestore */
    public LiveData<Result<User>> register(String email, String password, User userProfile) {
        MutableLiveData<Result<User>> result = new MutableLiveData<>();
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(authResult -> {
                String uid = authResult.getUser().getUid();
                userProfile.setUserId(uid);
                db.collection(USERS_COLLECTION).document(uid)
                    .set(userProfile)
                    .addOnSuccessListener(v -> result.setValue(Result.success(userProfile)))
                    .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
            })
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    /** Login with email/password */
    public LiveData<Result<User>> login(String email, String password) {
        MutableLiveData<Result<User>> result = new MutableLiveData<>();
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(authResult -> {
                String uid = authResult.getUser().getUid();
                fetchUserProfile(uid, result);
            })
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    /** Fetch user profile from Firestore by UID */
    public LiveData<Result<User>> fetchCurrentUserProfile() {
        MutableLiveData<Result<User>> result = new MutableLiveData<>();
        FirebaseUser firebaseUser = auth.getCurrentUser();
        if (firebaseUser == null) {
            result.setValue(Result.error("Not logged in"));
            return result;
        }
        fetchUserProfile(firebaseUser.getUid(), result);
        return result;
    }

    private void fetchUserProfile(String uid, MutableLiveData<Result<User>> result) {
        db.collection(USERS_COLLECTION).document(uid).get()
            .addOnSuccessListener(doc -> {
                if (doc.exists()) {
                    User user = doc.toObject(User.class);
                    result.setValue(Result.success(user));
                } else {
                    result.setValue(Result.error("User profile not found"));
                }
            })
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
    }

    public LiveData<Result<Boolean>> checkUserExists(String nationalId, String phone) {
        MutableLiveData<Result<Boolean>> result = new MutableLiveData<>();
        db.collection(USERS_COLLECTION)
            .whereEqualTo("nationalId", nationalId)
            .get()
            .addOnSuccessListener(docs -> {
                if (docs != null && !docs.isEmpty()) {
                    result.setValue(Result.success(true));
                } else {
                    // Check phone
                    db.collection(USERS_COLLECTION)
                        .whereEqualTo("phone", phone)
                        .get()
                        .addOnSuccessListener(docs2 -> {
                            result.setValue(Result.success(docs2 != null && !docs2.isEmpty()));
                        })
                        .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
                }
            })
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public LiveData<Result<Void>> updateUserProfile(User user) {
        MutableLiveData<Result<Void>> result = new MutableLiveData<>();
        db.collection(USERS_COLLECTION).document(user.getUserId())
            .set(user)
            .addOnSuccessListener(v -> result.setValue(Result.success(null)))
            .addOnFailureListener(e -> result.setValue(Result.error(e.getMessage())));
        return result;
    }

    public void logout() {
        auth.signOut();
    }

    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }
}
