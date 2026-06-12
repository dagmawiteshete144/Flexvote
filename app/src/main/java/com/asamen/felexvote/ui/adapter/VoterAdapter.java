package com.asamen.felexvote.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.databinding.ItemVoterBinding;

import java.util.ArrayList;
import java.util.List;

public class VoterAdapter extends RecyclerView.Adapter<VoterAdapter.ViewHolder> {

    private final List<User> voters = new ArrayList<>();
    private final OnVoterActionListener listener;

    public interface OnVoterActionListener {
        void onApprove(User voter);
        void onReject(User voter);
    }

    public VoterAdapter(OnVoterActionListener listener) {
        this.listener = listener;
    }

    public void setVoters(List<User> newVoters) {
        this.voters.clear();
        if (newVoters != null) {
            this.voters.addAll(newVoters);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVoterBinding binding = ItemVoterBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(voters.get(position));
    }

    @Override
    public int getItemCount() {
        return voters.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemVoterBinding binding;

        ViewHolder(ItemVoterBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(User voter) {
            binding.txtVoterName.setText(voter.getFullName());
            binding.txtVoterEmail.setText(voter.getEmail() + " • [" + voter.getRole() + "]");
            binding.txtVoterId.setText(voter.getNationalId());
            binding.txtVoterPhone.setText(voter.getPhone());
            binding.txtVoterRegion.setText(voter.getRegionName());

            binding.btnApprove.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onApprove(voter);
                }
            });

            binding.btnReject.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onReject(voter);
                }
            });
        }
    }
}
