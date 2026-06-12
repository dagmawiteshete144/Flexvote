package com.asamen.felexvote.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.asamen.felexvote.data.model.Candidate;
import com.asamen.felexvote.databinding.ItemCandidateResultBinding;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class CandidateResultAdapter extends RecyclerView.Adapter<CandidateResultAdapter.ViewHolder> {

    private final List<Candidate> candidates = new ArrayList<>();
    private long totalVotes = 0;

    public void setResults(List<Candidate> newCandidates, long totalVotes) {
        this.candidates.clear();
        if (newCandidates != null) {
            this.candidates.addAll(newCandidates);
            // Sort by vote count descending
            Collections.sort(this.candidates, (c1, c2) -> Long.compare(c2.getVoteCount(), c1.getVoteCount()));
        }
        this.totalVotes = totalVotes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCandidateResultBinding binding = ItemCandidateResultBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(candidates.get(position));
    }

    @Override
    public int getItemCount() {
        return candidates.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemCandidateResultBinding binding;

        ViewHolder(ItemCandidateResultBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Candidate candidate) {
            binding.txtCandidateName.setText(candidate.getCandidateName());
            binding.txtCandidateParty.setText(candidate.getPartyName());

            double percentage = 0.0;
            if (totalVotes > 0) {
                percentage = ((double) candidate.getVoteCount() / totalVotes) * 100.0;
            }

            binding.txtVotePercent.setText(String.format(Locale.US, "%.1f%%", percentage));
            binding.progressVoteShare.setProgress((int) percentage);
            binding.txtVoteCount.setText(String.format(Locale.US, "%,d votes", candidate.getVoteCount()));
        }
    }
}
