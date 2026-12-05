package com.example.chatapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.view.Gravity;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Displays messages in the conversation RecyclerView.
 */
public class MessageAdapter
        extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private final List<Message> messageList;
    private final String currentUserId;

    /**
     * Creates an adapter for the supplied messages.
     */
    public MessageAdapter(List<Message> messageList, String currentUserId) {
        this.messageList = messageList;
        this.currentUserId = currentUserId;
    }

    /**
     * Creates a view holder for a message.
     */
    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);

        return new MessageViewHolder(view);
    }
    /**
     * Displays messages with appropriate alignment, colors,
     * and formatted timestamps.
     */
    @Override
    public void onBindViewHolder(
            @NonNull MessageViewHolder holder, int position) {

        Message message = messageList.get(position);

        // Format the message timestamp.
        SimpleDateFormat timeFormat =
                new SimpleDateFormat("h:mm a", Locale.getDefault());

        String formattedTime = timeFormat.format(
                new Date(message.getTimestamp())
        );

        holder.tvMessageText.setText(message.getMessageText());
        holder.tvMessageTime.setText(formattedTime);

        if (message.getSenderId().equals(currentUserId)) {

            // Sent messages appear on the right.
            holder.messageContainer.setGravity(Gravity.END);

            holder.tvMessageText.setTextColor(0xFFFFFFFF);
            holder.tvMessageText.setBackgroundResource(
                    R.drawable.bg_sent_message
            );

        } else {

            // Received messages appear on the left.
            holder.messageContainer.setGravity(Gravity.START);

            holder.tvMessageText.setTextColor(0xFF202D42);
            holder.tvMessageText.setBackgroundResource(
                    R.drawable.bg_received_message
            );
        }
    }

    /**
     * Returns the number of messages.
     */
    @Override
    public int getItemCount() {
        return messageList.size();
    }

    /**
     * Holds the views for an individual message.
     */
    static class MessageViewHolder extends RecyclerView.ViewHolder {

        LinearLayout messageContainer;
        TextView tvMessageText;
        TextView tvMessageTime;

        /**
         * Initializes the message text view.
         */
        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);

            messageContainer = (LinearLayout) itemView;
            tvMessageText = itemView.findViewById(R.id.tvMessageText);
            tvMessageTime = itemView.findViewById(R.id.tvMessageTime);
        }
    }
}
