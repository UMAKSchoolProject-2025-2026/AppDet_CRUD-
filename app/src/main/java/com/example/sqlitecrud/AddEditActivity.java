package com.example.sqlitecrud;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddEditActivity extends AppCompatActivity {

    private EditText etName, etCourse, etAge;
    private DatabaseHelper db;
    private int studentId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        db       = new DatabaseHelper(this);
        etName   = findViewById(R.id.etName);
        etCourse = findViewById(R.id.etCourse);
        etAge    = findViewById(R.id.etAge);
        Button btnSave = findViewById(R.id.btnSave);

        if (getIntent().hasExtra("student_id")) {
            studentId = getIntent().getIntExtra("student_id", -1);
            setTitle("Edit Student");
            populateFields(studentId);
        } else {
            setTitle("Add Student");
        }

        btnSave.setOnClickListener(v -> saveStudent());
    }

    private void populateFields(int id) {
        Student s = db.getStudent(id);
        if (s != null) {
            etName.setText(s.getName());
            etCourse.setText(s.getCourse());
            etAge.setText(String.valueOf(s.getAge()));
        }
    }

    private void saveStudent() {
        String name   = etName.getText().toString().trim();
        String course = etCourse.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();

        // Basic validation
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(course)) {
            etCourse.setError("Course is required");
            return;
        }
        if (TextUtils.isEmpty(ageStr)) {
            etAge.setError("Age is required");
            return;
        }

        int age = Integer.parseInt(ageStr);
        if (age <= 0 || age > 120) {
            etAge.setError("Enter a valid age");
            return;
        }

        Student student = new Student();
        student.setName(name);
        student.setCourse(course);
        student.setAge(age);

        if (studentId == -1) {
            // ── CREATE ──
            long result = db.addStudent(student);
            if (result != -1) {
                Toast.makeText(this, "Student added!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Error adding student", Toast.LENGTH_SHORT).show();
            }
        } else {
            // ── UPDATE ──
            student.setId(studentId);
            int rows = db.updateStudent(student);
            if (rows > 0) {
                Toast.makeText(this, "Student updated!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Error updating student", Toast.LENGTH_SHORT).show();
            }
        }

        finish();
    }
}
