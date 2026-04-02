package com.example.easylarning;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

public class LanguageAdapter extends ArrayAdapter<String> {

    private final Context context;
    private final String[] languages;
    private final int[] icons; // Add an array for your icons

    public LanguageAdapter(Context context, String[] languages, int[] icons) {
        super(context, R.layout.spinner_item, languages);
        this.context = context;
        this.languages = languages;
        this.icons = icons;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        return createView(position, convertView, parent);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        return createView(position, convertView, parent);
    }

    private View createView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        View rowView = inflater.inflate(R.layout.spinner_item, parent, false);

        TextView languageName = rowView.findViewById(R.id.language_name);
        ImageView languageIcon = rowView.findViewById(R.id.language_icon);

        languageName.setText(languages[position]);
        languageIcon.setImageResource(icons[position]);

        return rowView;
    }
}