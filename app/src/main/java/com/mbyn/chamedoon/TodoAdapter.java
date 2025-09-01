
package com.mbyn.chamedoon;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DatabaseReference;
import java.util.List;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {

    private List<TodoItem> todoList;
    private DatabaseReference todosRef;

    public TodoAdapter(List<TodoItem> todoList, DatabaseReference todosRef) {
        this.todoList = todoList;
        this.todosRef = todosRef;
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.todo_item, parent, false);
        return new TodoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        TodoItem currentItem = todoList.get(position);


        holder.todoCheckBox.setText(currentItem.getItemText());
        holder.todoCheckBox.setChecked(currentItem.isChecked());


        if (currentItem.isChecked()) {
            holder.todoCheckBox.setPaintFlags(holder.todoCheckBox.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.todoCheckBox.setPaintFlags(holder.todoCheckBox.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }
    }

    @Override
    public int getItemCount() {
        return todoList.size();
    }

    class TodoViewHolder extends RecyclerView.ViewHolder {
        CheckBox todoCheckBox;
        ImageButton deleteItemBtn;

        public TodoViewHolder(@NonNull View itemView) {
            super(itemView);

            todoCheckBox = itemView.findViewById(R.id.todoCheckBox);
            deleteItemBtn = itemView.findViewById(R.id.deleteItemBtn);


            todoCheckBox.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    TodoItem clickedItem = todoList.get(position);
                    boolean isNowChecked = todoCheckBox.isChecked();


                    todosRef.child(clickedItem.getItemId()).child("checked").setValue(isNowChecked)
                            .addOnFailureListener(e -> {

                                todoCheckBox.setChecked(!isNowChecked);
                                Toast.makeText(itemView.getContext(), "خطا در بروزرسانی", Toast.LENGTH_SHORT).show();
                            });
                }
            });


            deleteItemBtn.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    TodoItem itemToDelete = todoList.get(position);


                    todosRef.child(itemToDelete.getItemId()).removeValue()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(itemView.getContext(), "آیتم حذف شد", Toast.LENGTH_SHORT).show();

                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(itemView.getContext(), "خطا در حذف آیتم", Toast.LENGTH_SHORT).show();
                            });
                }
            });
        }
    }
}