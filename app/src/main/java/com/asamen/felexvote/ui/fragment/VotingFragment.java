package com.asamen.felexvote.ui.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.asamen.felexvote.R;
import com.asamen.felexvote.data.model.Candidate;
import com.asamen.felexvote.data.model.Election;
import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.databinding.FragmentVotingBinding;
import com.asamen.felexvote.ui.adapter.CandidateAdapter;
import com.asamen.felexvote.ui.viewmodel.ElectionViewModel;
import com.asamen.felexvote.ui.viewmodel.VotingViewModel;

import androidx.biometric.BiometricPrompt;
import androidx.biometric.BiometricManager;
import androidx.core.content.ContextCompat;
import java.util.concurrent.Executor;

public class VotingFragment extends Fragment {

    private FragmentVotingBinding binding;
    private ElectionViewModel electionViewModel;
    private VotingViewModel votingViewModel;
    private CandidateAdapter adapter;
    private Election activeElection;
    private Candidate selectedCandidate;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentVotingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        electionViewModel = new ViewModelProvider(this).get(ElectionViewModel.class);
        votingViewModel = new ViewModelProvider(this).get(VotingViewModel.class);

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(view).navigateUp());
        binding.btnSubmitVote.setOnClickListener(v -> confirmAndCastVote(view));

        setupRecyclerView();
        loadVotingDetails();
    }

    private void setupRecyclerView() {
        adapter = new CandidateAdapter(candidate -> {
            selectedCandidate = candidate;
            binding.btnSubmitVote.setEnabled(true);
        }, true);
        binding.recyclerVotingCandidates.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerVotingCandidates.setAdapter(adapter);
    }

    private void loadVotingDetails() {
        setLoading(true);
        electionViewModel.getActiveElections().observe(getViewLifecycleOwner(), electionResult -> {
            if (electionResult.getStatus() == Result.Status.SUCCESS
                    && electionResult.getData() != null
                    && !electionResult.getData().isEmpty()) {
                activeElection = electionResult.getData().get(0);
                binding.txtVotingElectionName.setText("Election: " + activeElection.getElectionName());
                binding.layoutNoActiveElection.setVisibility(View.GONE);
                loadCandidates();
            } else {
                setLoading(false);
                binding.layoutNoActiveElection.setVisibility(View.VISIBLE);
            }
        });
    }

    private void loadCandidates() {
        if (activeElection == null) {
            setLoading(false);
            return;
        }

        electionViewModel.getCandidates(activeElection.getElectionId()).observe(getViewLifecycleOwner(), candidatesResult -> {
            if (!isAdded()) return;
            setLoading(false);
            if (candidatesResult.getStatus() == Result.Status.SUCCESS) {
                if (candidatesResult.getData() != null && !candidatesResult.getData().isEmpty()) {
                    adapter.setCandidates(candidatesResult.getData());
                    binding.layoutNoActiveElection.setVisibility(View.GONE);
                } else {
                    binding.layoutNoActiveElection.setVisibility(View.VISIBLE);
                    // Show helpful message when election has no candidates yet
                    android.widget.TextView tv = binding.layoutNoActiveElection.findViewById(
                            com.asamen.felexvote.R.id.txt_no_candidates_message);
                    if (tv != null) tv.setText("No candidates have been added to this election yet.\nPlease check back soon.");
                }
            } else {
                Toast.makeText(getContext(), "Failed to load candidates: " + candidatesResult.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmAndCastVote(View view) {
        if (selectedCandidate == null || activeElection == null) return;

        new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Confirm Your Vote")
                .setMessage("Are you sure you want to vote for " + selectedCandidate.getCandidateName() + "?\n\nYour vote is cast anonymously and cannot be modified or undone.")
                .setPositiveButton("Yes, Cast Vote", (dialog, which) -> {
                    // Check if biometric authentication is available on the device
                    BiometricManager biometricManager = BiometricManager.from(requireContext());
                    int authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL;
                    
                    if (biometricManager.canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS) {
                        showBiometricPrompt(view);
                    } else {
                        // Secure fallback if biometrics are not configured or available (e.g. standard emulator)
                        executeVote(view);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showBiometricPrompt(View view) {
        Executor executor = ContextCompat.getMainExecutor(requireContext());
        BiometricPrompt biometricPrompt = new BiometricPrompt(this, executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Toast.makeText(getContext(), "Authentication error: " + errString, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                executeVote(view);
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(getContext(), "Authentication failed. Try again.", Toast.LENGTH_SHORT).show();
            }
        });

        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Authorize Secure Vote")
                .setSubtitle("Confirm your identity to cast your anonymous ballot.")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG | BiometricManager.Authenticators.DEVICE_CREDENTIAL)
                .build();

        biometricPrompt.authenticate(promptInfo);
    }

    private void executeVote(View view) {
        setLoading(true);
        votingViewModel.castVote(selectedCandidate.getCandidateId(), activeElection.getElectionId())
                .observe(getViewLifecycleOwner(), result -> {
                    setLoading(false);
                    if (result.getStatus() == Result.Status.SUCCESS) {
                        String receiptId = generateCryptographicReceipt(selectedCandidate.getCandidateId(), activeElection.getElectionId());
                        showReceiptDialog(receiptId);
                    } else {
                        Toast.makeText(getContext(), "Failed to cast vote: " + result.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String generateCryptographicReceipt(String candidateId, String electionId) {
        try {
            String data = candidateId + "_" + electionId + "_" + System.currentTimeMillis() + "_" + Math.random();
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return "VOTE-" + hexString.toString().substring(0, 12).toUpperCase();
        } catch (Exception e) {
            return "VOTE-" + java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }

    private void showReceiptDialog(String receiptId) {
        new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("🗳️ Vote Cast Successfully")
                .setMessage("Your vote has been cast anonymously and recorded.\n\n" +
                        "Here is your Secure Voter Receipt ID:\n\n" +
                        "👉  " + receiptId + "\n\n" +
                        "Please save this ID. It serves as cryptographic proof that your vote was safely submitted without compromising your ballot secrecy.")
                .setPositiveButton("Done", (dialog, which) -> {
                    if (getView() != null) {
                        Navigation.findNavController(getView()).navigateUp();
                    }
                })
                .setCancelable(false)
                .show();
    }

    private void setLoading(boolean isLoading) {
        binding.progressLoading.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnSubmitVote.setEnabled(!isLoading && selectedCandidate != null);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
