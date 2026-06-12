package com.asamen.felexvote.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.asamen.felexvote.R;
import com.asamen.felexvote.data.model.Candidate;
import com.asamen.felexvote.databinding.ItemCandidateBinding;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class CandidateAdapter extends RecyclerView.Adapter<CandidateAdapter.ViewHolder> {

    private final List<Candidate> candidates = new ArrayList<>();
    private final OnCandidateClickListener listener;
    private final boolean isSelectionMode;
    private int selectedPosition = -1;

    public interface OnCandidateClickListener {
        void onCandidateClick(Candidate candidate);
    }

    public CandidateAdapter(OnCandidateClickListener listener, boolean isSelectionMode) {
        this.listener = listener;
        this.isSelectionMode = isSelectionMode;
    }

    public void setCandidates(List<Candidate> newCandidates) {
        this.candidates.clear();
        if (newCandidates != null) {
            this.candidates.addAll(newCandidates);
        }
        this.selectedPosition = -1;
        notifyDataSetChanged();
    }

    public Candidate getSelectedCandidate() {
        if (selectedPosition != -1 && selectedPosition < candidates.size()) {
            return candidates.get(selectedPosition);
        }
        return null;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCandidateBinding binding = ItemCandidateBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Candidate candidate = candidates.get(position);
        holder.bind(candidate, position == selectedPosition);
    }

    @Override
    public int getItemCount() {
        return candidates.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemCandidateBinding binding;

        ViewHolder(ItemCandidateBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Candidate candidate, boolean isSelected) {
            binding.txtName.setText(candidate.getCandidateName());
            binding.txtParty.setText(candidate.getPartyName());
            binding.txtRegion.setText(candidate.getRegionName());

            if (candidate.getPhotoUrl() != null && !candidate.getPhotoUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(candidate.getPhotoUrl())
                        .placeholder(R.drawable.ic_person)
                        .error(R.drawable.ic_person)
                        .into(binding.imgCandidate);
            } else {
                binding.imgCandidate.setImageResource(R.drawable.ic_person);
            }

            if (isSelectionMode) {
                if (isSelected) {
                    binding.getRoot().setStrokeColor(ContextCompat.getColor(itemView.getContext(), R.color.accent_gold));
                    binding.getRoot().setStrokeWidth((int) itemView.getContext().getResources().getDimension(R.dimen.spacing_xs));
                } else {
                    binding.getRoot().setStrokeColor(ContextCompat.getColor(itemView.getContext(), R.color.stroke_color));
                    binding.getRoot().setStrokeWidth(1);
                }
            } else {
                binding.getRoot().setStrokeColor(ContextCompat.getColor(itemView.getContext(), R.color.stroke_color));
                binding.getRoot().setStrokeWidth(1);
            }

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    if (isSelectionMode) {
                        int previousSelected = selectedPosition;
                        selectedPosition = position;
                        notifyItemChanged(previousSelected);
                        notifyItemChanged(selectedPosition);
                    }
                    if (listener != null) {
                        listener.onCandidateClick(candidate);
                    }
                }
            });
        }
    }
}
