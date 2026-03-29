package com.example.to_dolist;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText titleInput, dateInput;
    Spinner prioritySpinner;
    ListView listView;

    ArrayList<Task> taskList;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        titleInput = findViewById(R.id.titleInput);
        dateInput = findViewById(R.id.dateInput);
        prioritySpinner = findViewById(R.id.prioritySpinner);
        listView = findViewById(R.id.taskListView);

        taskList = new ArrayList<>();

        // Spinner setup
        String[] priorities = {"Low", "Medium", "High"};
        prioritySpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, priorities));

        // Load saved tasks
        loadTasks();

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, new ArrayList<>());
        listView.setAdapter(adapter);

        updateList();

        // Tap → toggle complete
        listView.setOnItemClickListener((parent, view, position, id) -> {
            taskList.get(position).completed = !taskList.get(position).completed;
            updateList();
        });

        // Long press → options (Edit/Delete)
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            showOptionsDialog(position);
            return true;
        });
    }

    // ➕ Add Task
    public void addTask(View view) {
        String title = titleInput.getText().toString();
        String date = dateInput.getText().toString();
        String priority = prioritySpinner.getSelectedItem().toString();

        if (title.isEmpty()) {
            Toast.makeText(this, "Enter title", Toast.LENGTH_SHORT).show();
            return;
        }

        taskList.add(new Task(title, date, priority));
        updateList();

        titleInput.setText("");
        dateInput.setText("");
    }

    // 🔄 Update UI
    private void updateList() {
        ArrayList<String> displayList = new ArrayList<>();

        for (Task t : taskList) {
            String status = t.completed ? "✔ " : "";
            displayList.add(status + t.title + " (" + t.priority + ") - " + t.date);
        }

        adapter.clear();
        adapter.addAll(displayList);
        adapter.notifyDataSetChanged();
    }

    // 📦 Save Tasks
    @Override
    protected void onPause() {
        super.onPause();

        SharedPreferences prefs = getSharedPreferences("tasks", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putInt("size", taskList.size());

        for (int i = 0; i < taskList.size(); i++) {
            editor.putString("title" + i, taskList.get(i).title);
            editor.putString("date" + i, taskList.get(i).date);
            editor.putString("priority" + i, taskList.get(i).priority);
            editor.putBoolean("completed" + i, taskList.get(i).completed);
        }

        editor.apply();
    }

    // 📥 Load Tasks
    private void loadTasks() {
        SharedPreferences prefs = getSharedPreferences("tasks", MODE_PRIVATE);
        int size = prefs.getInt("size", 0);

        for (int i = 0; i < size; i++) {
            Task t = new Task(
                    prefs.getString("title" + i, ""),
                    prefs.getString("date" + i, ""),
                    prefs.getString("priority" + i, "Low")
            );
            t.completed = prefs.getBoolean("completed" + i, false);
            taskList.add(t);
        }
    }

    // ✏️ Edit/Delete Dialog
    private void showOptionsDialog(int position) {
        String[] options = {"Edit", "Delete"};

        new AlertDialog.Builder(this)
                .setTitle("Choose Option")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) editTask(position);
                    else deleteTask(position);
                })
                .show();
    }

    // ✏️ Edit Task
    private void editTask(int position) {
        EditText input = new EditText(this);
        input.setText(taskList.get(position).title);

        new AlertDialog.Builder(this)
                .setTitle("Edit Task")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    taskList.get(position).title = input.getText().toString();
                    updateList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ❌ Delete Task
    private void deleteTask(int position) {
        taskList.remove(position);
        updateList();
    }
}
