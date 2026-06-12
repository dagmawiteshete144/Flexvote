package com.asamen.felexvote.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.asamen.felexvote.R;
import com.asamen.felexvote.data.model.Election;
import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.databinding.FragmentHomeBinding;
import com.asamen.felexvote.ui.viewmodel.AuthViewModel;
import com.asamen.felexvote.ui.viewmodel.ElectionViewModel;
import com.asamen.felexvote.ui.viewmodel.VotingViewModel;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private AuthViewModel authViewModel;
    private ElectionViewModel electionViewModel;
    private VotingViewModel votingViewModel;

    private User currentUser;
    private Election activeElection;
    private boolean hasVotedInActiveElection = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        electionViewModel = new ViewModelProvider(this).get(ElectionViewModel.class);
        votingViewModel = new ViewModelProvider(this).get(VotingViewModel.class);

        binding.btnProfileHeader.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_homeFragment_to_profileFragment)
        );

        binding.btnLogoutHeader.setOnClickListener(v -> performLogout(view));

        setupMenuClickListeners(view);
        loadUserData();
    }

    private void loadUserData() {
        setLoading(true);
        authViewModel.fetchCurrentUser().observe(getViewLifecycleOwner(), result -> {
            if (!isAdded()) return;
            if (result.getStatus() == Result.Status.SUCCESS && result.getData() != null) {
                currentUser = result.getData();
                configureDashboardForRole(currentUser);
                loadActiveElection();
            } else {
                setLoading(false);
                Toast.makeText(getContext(), "Error loading user profile: " + result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadActiveElection() {
        electionViewModel.getActiveElections().observe(getViewLifecycleOwner(), result -> {
            setLoading(false);
            if (result.getStatus() == Result.Status.SUCCESS && result.getData() != null && !result.getData().isEmpty()) {
                activeElection = result.getData().get(0);
                binding.cardActiveElection.setVisibility(View.VISIBLE);
                binding.txtElectionName.setText(activeElection.getElectionName());

                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.US);
                String endsText = "Ends on " + (activeElection.getEndDate() != null ? sdf.format(activeElection.getEndDate()) : "N/A");
                binding.txtElectionDates.setText(endsText);

                // Show vote CTA only to approved voters
                if (currentUser != null && currentUser.isVoter() && currentUser.isApproved()) {
                    checkVoterParticipation();
                } else {
                    // Admin/Officer: election card is informational only
                    binding.btnVoteNow.setVisibility(View.GONE);
                    binding.txtAlreadyVoted.setVisibility(View.GONE);
                }
            } else {
                binding.cardActiveElection.setVisibility(View.GONE);
                activeElection = null;
            }
        });
    }

    private void checkVoterParticipation() {
        if (currentUser == null || activeElection == null) return;
        votingViewModel.hasVoted(activeElection.getElectionId()).observe(getViewLifecycleOwner(), result -> {
            if (!isAdded()) return;
            if (result != null && result.getStatus() == Result.Status.SUCCESS && result.getData() != null) {
                hasVotedInActiveElection = result.getData();
                if (hasVotedInActiveElection) {
                    binding.btnVoteNow.setVisibility(View.GONE);
                    binding.txtAlreadyVoted.setVisibility(View.VISIBLE);
                } else {
                    binding.btnVoteNow.setVisibility(View.VISIBLE);
                    binding.txtAlreadyVoted.setVisibility(View.GONE);
                    binding.btnVoteNow.setOnClickListener(v -> {
                        try {
                            if (isAdded()) Navigation.findNavController(v).navigate(R.id.action_homeFragment_to_votingFragment);
                        } catch (Exception e) { e.printStackTrace(); }
                    });
                }
            }
        });
    }

    private void configureDashboardForRole(User user) {
        binding.txtGreeting.setText("Melkam Qen, " + user.getFullName() + "!");
        
        String roleText = "Role: " + user.getRole();
        
        // Dynamic Grid Reflow: Clear and re-add active cards to prevent empty gaps
        binding.gridDashboard.removeAllViews();
        
        if (user.isAdmin()) {
            roleText = "Role: Administrator";
            // Admin cards
            binding.cardMenuCandidates.setVisibility(View.VISIBLE);
            binding.cardMenuParties.setVisibility(View.VISIBLE);
            binding.cardMenuResults.setVisibility(View.VISIBLE);
            binding.cardMenuAdmin.setVisibility(View.VISIBLE);
            binding.cardMenuOfficer.setVisibility(View.VISIBLE);
            
            binding.gridDashboard.addView(binding.cardMenuCandidates);
            binding.gridDashboard.addView(binding.cardMenuParties);
            binding.gridDashboard.addView(binding.cardMenuResults);
            binding.gridDashboard.addView(binding.cardMenuAdmin);
            binding.gridDashboard.addView(binding.cardMenuOfficer);
            
            binding.cardStatus.setVisibility(View.GONE);
        } else if (user.isOfficer()) {
            roleText = "Role: Election Officer";
            // Officer cards
            binding.cardMenuResults.setVisibility(View.VISIBLE);
            binding.cardMenuOfficer.setVisibility(View.VISIBLE);
            
            binding.gridDashboard.addView(binding.cardMenuResults);
            binding.gridDashboard.addView(binding.cardMenuOfficer);
            
            binding.cardStatus.setVisibility(View.GONE);
        } else {
            // Voter cards
            binding.cardMenuVote.setVisibility(View.VISIBLE);
            binding.cardMenuCandidates.setVisibility(View.VISIBLE);
            binding.cardMenuParties.setVisibility(View.VISIBLE);
            binding.cardMenuResults.setVisibility(View.VISIBLE);
            
            binding.gridDashboard.addView(binding.cardMenuVote);
            binding.gridDashboard.addView(binding.cardMenuCandidates);
            binding.gridDashboard.addView(binding.cardMenuParties);
            binding.gridDashboard.addView(binding.cardMenuResults);
            
            binding.cardStatus.setVisibility(View.VISIBLE);

            // Configure status card
            binding.txtStatusBadge.setText(user.getStatus());
            if (User.STATUS_APPROVED.equals(user.getStatus())) {
                binding.txtStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_approved));
                binding.txtStatusDesc.setText("Your account has been verified. You are cleared to vote.");
            } else if (User.STATUS_REJECTED.equals(user.getStatus())) {
                binding.txtStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_rejected));
                binding.txtStatusDesc.setText("Your registration was rejected. Please contact support or your region office.");
            } else {
                binding.txtStatusBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_pending));
                binding.txtStatusDesc.setText("Your verification is pending. An election officer will review your ID shortly.");
            }
        }
        binding.txtUserRole.setText(roleText);
    }

    private void setupMenuClickListeners(View view) {
        binding.cardMenuCandidates.setOnClickListener(v -> {
            try {
                if (isAdded()) Navigation.findNavController(view).navigate(R.id.action_homeFragment_to_candidateListFragment);
            } catch (Exception e) { e.printStackTrace(); }
        });

        binding.cardMenuParties.setOnClickListener(v -> {
            try {
                if (isAdded()) Navigation.findNavController(view).navigate(R.id.action_homeFragment_to_partyListFragment);
            } catch (Exception e) { e.printStackTrace(); }
        });

        binding.cardMenuResults.setOnClickListener(v -> {
            try {
                if (isAdded()) Navigation.findNavController(view).navigate(R.id.action_homeFragment_to_resultsFragment);
            } catch (Exception e) { e.printStackTrace(); }
        });

        binding.cardMenuAdmin.setOnClickListener(v -> {
            try {
                if (isAdded()) Navigation.findNavController(view).navigate(R.id.action_homeFragment_to_adminDashboardFragment);
            } catch (Exception e) { e.printStackTrace(); }
        });

        binding.cardMenuOfficer.setOnClickListener(v -> {
            try {
                if (isAdded()) Navigation.findNavController(view).navigate(R.id.action_homeFragment_to_officerApprovalsFragment);
            } catch (Exception e) { e.printStackTrace(); }
        });

        binding.cardMenuVote.setOnClickListener(v -> {
            if (currentUser == null) return;
            
            if (!currentUser.isApproved()) {
                if (isAdded()) Toast.makeText(getContext(), "You cannot vote until your registration is APPROVED.", Toast.LENGTH_LONG).show();
            } else if (activeElection == null) {
                if (isAdded()) Toast.makeText(getContext(), "There is no election currently active.", Toast.LENGTH_LONG).show();
            } else if (hasVotedInActiveElection) {
                if (isAdded()) Toast.makeText(getContext(), "You have already cast your vote in this election.", Toast.LENGTH_LONG).show();
            } else {
                try {
                    if (isAdded()) Navigation.findNavController(view).navigate(R.id.action_homeFragment_to_votingFragment);
                } catch (Exception e) { e.printStackTrace(); }
            }
        });
    }

    private void performLogout(View view) {
        authViewModel.logout();
        if (isAdded()) Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
        try {
            if (isAdded()) Navigation.findNavController(view).navigate(R.id.action_homeFragment_to_loginFragment);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void setLoading(boolean isLoading) {
        binding.progressLoading.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.scrollDashboard.setVisibility(isLoading ? View.INVISIBLE : View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
