package com.example.easylarning;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class ReportSpinnerAdapter extends ArrayAdapter<ReportItem> {

    public ReportSpinnerAdapter(Context context, List<ReportItem> items) {
        super(context, 0, items);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        return createViewFromResource(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return createViewFromResource(position, convertView, parent);
    }

    private View createViewFromResource(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(getContext());
            convertView = inflater.inflate(R.layout.spinner_item, parent, false);
        }

        ReportItem item = getItem(position);

        ImageView icon = convertView.findViewById(R.id.language_icon);
        TextView name = convertView.findViewById(R.id.language_name);

        if (item != null) {
            icon.setImageResource(item.getIcon());
            name.setText(item.getName());
        }

        return convertView;
    }
}