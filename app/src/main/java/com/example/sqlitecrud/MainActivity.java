package com.example.sqlitecrud;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private ListView listView;
    private TextView tvEmpty;
    private List<Student> studentList;
    private ArrayAdapter<String> adapter;
    private List<String> displayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db       = new DatabaseHelper(this);
        listView = findViewById(R.id.listView);
        tvEmpty  = findViewById(R.id.tvEmpty);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            startActivity(intent);
        });

        // Tap = edit
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Student selected = studentList.get(position);
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            intent.putExtra("student_id", selected.getId()); // pass id for EDIT mode
            startActivity(intent);
        });

        // Long-press = delete
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Student selected = studentList.get(position);
            new AlertDialog.Builder(MainActivity.this)
                .setTitle("Delete Student")
                .setMessage("Delete \"" + selected.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteStudent(selected.getId());
                    Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                    loadStudents();
                })
                .setNegativeButton("Cancel", null)
                .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    private void loadStudents() {
        studentList = db.getAllStudents();
        displayList = new ArrayList<>();

        for (Student s : studentList) {
            displayList.add(s.getName() + "\n" + s.getCourse() + " · Age " + s.getAge());
        }

        adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_list_item_2,
            android.R.id.text1,
            displayList);

        listView.setAdapter(adapter);

        tvEmpty.setVisibility(studentList.isEmpty() ? View.VISIBLE : View.GONE);
        listView.setVisibility(studentList.isEmpty() ? View.GONE   : View.VISIBLE);
    }
}
