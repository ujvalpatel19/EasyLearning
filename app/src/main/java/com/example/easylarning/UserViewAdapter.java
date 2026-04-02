package com.example.easylarning;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import java.util.List;

public class UserViewAdapter extends ArrayAdapter<ViewUser> {
    private final List<ViewUser> users;
    private final Context context;

    public UserViewAdapter(Context context, List<ViewUser> users) {
        super(context, 0, users);
        this.context = context;
        this.users = users;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.user_list_item, parent, false);
        }

        ViewUser user = users.get(position);

        TextView indexTextView = convertView.findViewById(R.id.indexTextView);
        TextView usernameTextView = convertView.findViewById(R.id.usernameTextView);
        TextView emailTextView = convertView.findViewById(R.id.emailTextView);

        // Set the index number
        indexTextView.setText(String.valueOf(position + 1)); // Start index from 1
        usernameTextView.setText(user.getUsername());
        emailTextView.setText(user.getEmail());

        return convertView;
    }

}