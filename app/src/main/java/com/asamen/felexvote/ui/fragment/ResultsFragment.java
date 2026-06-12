package com.asamen.felexvote.ui.fragment;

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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.asamen.felexvote.data.model.Candidate;
import com.asamen.felexvote.data.model.Election;
import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.databinding.FragmentResultsBinding;
import com.asamen.felexvote.ui.adapter.CandidateResultAdapter;
import com.asamen.felexvote.ui.viewmodel.AdminViewModel;
import com.asamen.felexvote.ui.viewmodel.ElectionViewModel;

import java.util.List;
import java.util.Locale;

public class ResultsFragment extends Fragment {

    private FragmentResultsBinding binding;
    private ElectionViewModel electionViewModel;
    private AdminViewModel adminViewModel;
    private CandidateResultAdapter adapter;
    private Election activeElection;
    
    private long totalRegisteredVoters = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentResultsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        electionViewModel = new ViewModelProvider(this).get(ElectionViewModel.class);
        adminViewModel = new ViewModelProvider(this).get(AdminViewModel.class);

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(view).navigateUp());

        setupRecyclerView();
        loadRegisteredVotersCount();
    }

    private void setupRecyclerView() {
        adapter = new CandidateResultAdapter();
        binding.recyclerResults.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerResults.setAdapter(adapter);
    }

    private void loadRegisteredVotersCount() {
        setLoading(true);
        adminViewModel.getAllVoters().observe(getViewLifecycleOwner(), result -> {
            if (result.getStatus() == Result.Status.SUCCESS && result.getData() != null) {
                totalRegisteredVoters = result.getData().size();
                binding.txtRegisteredVoters.setText(String.format(Locale.US, "%,d", totalRegisteredVoters));
            } else {
                totalRegisteredVoters = 0;
                binding.txtRegisteredVoters.setText("0");
            }
            loadResults();
        });
    }

    private void loadResults() {
        setLoading(true);
        electionViewModel.getActiveElections().observe(getViewLifecycleOwner(), result -> {
            if (result.getStatus() == Result.Status.SUCCESS && result.getData() != null && !result.getData().isEmpty()) {
                activeElection = result.getData().get(0);
                binding.txtResultsElectionName.setText(activeElection.getElectionName());
                loadCandidatesResults(activeElection.getElectionId());
            } else {
                setLoading(false);
                binding.txtResultsElectionName.setText("No Active Election Results");
                binding.txtResultsStatus.setText("Status: Offline");
                binding.txtTotalVotes.setText("0");
                binding.txtTurnoutPercent.setText("0.0%");
                adapter.setResults(null, 0);
            }
        });
    }

    private void loadCandidatesResults(String electionId) {
        electionViewModel.getCandidates(electionId).observe(getViewLifecycleOwner(), result -> {
            setLoading(false);
            if (result.getStatus() == Result.Status.SUCCESS && result.getData() != null) {
                List<Candidate> candidates = result.getData();
                long totalVotes = 0;
                for (Candidate c : candidates) {
                    totalVotes += c.getVoteCount();
                }
                binding.txtTotalVotes.setText(String.format(Locale.US, "%,d", totalVotes));
                
                // Calculate turnout percentage
                double turnout = 0.0;
                if (totalRegisteredVoters > 0) {
                    turnout = ((double) totalVotes / totalRegisteredVoters) * 100.0;
                }
                binding.txtTurnoutPercent.setText(String.format(Locale.US, "%.1f%%", turnout));
                
                adapter.setResults(candidates, totalVotes);
            } else {
                Toast.makeText(getContext(), "Failed to load results details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLoading(boolean isLoading) {
        binding.progressLoading.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
