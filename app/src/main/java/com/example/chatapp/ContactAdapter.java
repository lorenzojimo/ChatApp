package com.example.chatapp;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

/**
 * Displays chat partners in the RecyclerView.
 */
public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    private final List<Contact> contactList;
    private final FirebaseFirestore db;

    /**
     * Creates an adapter using the supplied contact list.
     */
    public ContactAdapter(List<Contact> contactList) {
        this.contactList = contactList;
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Creates a view holder for a contact card.
     */
    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);

        return new ContactViewHolder(view);
    }

    /**
     * Displays contact information and loads the contact's avatar.
     */
    @Override
    public void onBindViewHolder(
            @NonNull ContactViewHolder holder, int position) {

        Contact contact = contactList.get(position);

        holder.tvContactName.setText(contact.getFullName());
        holder.tvContactEmail.setText(contact.getEmail());

        // Display a default avatar while Firestore loads.
        holder.ivContactProfileImage.setImageResource(
                R.drawable.avatar_male_1
        );

        String userId = contact.getUserId();

        if (userId != null && !userId.isEmpty()) {

            db.collection("users")
                    .document(userId)
                    .get()
                    .addOnSuccessListener(document -> {

                        // Make sure this holder still represents this contact.
                        int currentPosition =
                                holder.getAdapterPosition();

                        if (currentPosition == RecyclerView.NO_POSITION
                                || !contactList.get(currentPosition)
                                .getUserId().equals(userId)) {
                            return;
                        }

                        if (document.exists()) {

                            String avatarName =
                                    document.getString("avatar");

                            if (avatarName != null) {

                                int avatarResource =
                                        holder.itemView.getResources()
                                                .getIdentifier(
                                                        avatarName,
                                                        "drawable",
                                                        holder.itemView.getContext()
                                                                .getPackageName()
                                                );

                                if (avatarResource != 0) {
                                    holder.ivContactProfileImage
                                            .setImageResource(
                                                    avatarResource
                                            );
                                }
                            }
                        }
                    });
        }

        // Open the conversation when a contact is selected.
        holder.itemView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    ChatActivity.class
            );

            intent.putExtra("partnerId", contact.getUserId());
            intent.putExtra("partnerName", contact.getFullName());
            intent.putExtra("partnerEmail", contact.getEmail());

            v.getContext().startActivity(intent);
        });
    }

    /**
     * Returns the number of contacts in the list.
     */
    @Override
    public int getItemCount() {
        return contactList.size();
    }

    /**
     * Holds references to the contact card views.
     */
    static class ContactViewHolder extends RecyclerView.ViewHolder {

        ImageView ivContactProfileImage;
        TextView tvContactName;
        TextView tvContactEmail;

        /**
         * Initializes the views in a contact card.
         */
        public ContactViewHolder(@NonNull View itemView) {
            super(itemView);

            ivContactProfileImage =
                    itemView.findViewById(R.id.ivContactProfileImage);

            tvContactName =
                    itemView.findViewById(R.id.tvContactName);

            tvContactEmail =
                    itemView.findViewById(R.id.tvContactEmail);
        }
    }
}
