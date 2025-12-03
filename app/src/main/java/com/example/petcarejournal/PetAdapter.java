package com.example.petcarejournal;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class PetAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<PetModel> petList;

    public PetAdapter(Context context, ArrayList<PetModel> petList) {
        this.context = context;
        this.petList = petList;
    }

    @Override
    public int getCount() {
        return petList.size();
    }

    @Override
    public Object getItem(int position) {
        return petList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.pet_card_item, parent, false);
        }

        TextView tvName = convertView.findViewById(R.id.tvPetName);
        TextView tvTask = convertView.findViewById(R.id.tvPetTask);
        TextView tvDate = convertView.findViewById(R.id.tvPetDate);

        PetModel pet = petList.get(position);

        tvName.setText(pet.getName());
        tvTask.setText("Task: " + pet.getTask());
        tvDate.setText("Date: " + pet.getDate());

        return convertView;
    }
}
