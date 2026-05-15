package com.example.mynote;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddEditNoteActivity extends AppCompatActivity {

    public static final String EXTRA_NOTE_ID = "note_id";

    private EditText editTitle;
    private EditText editContent;
    private Button buttonSave;
    private TextView textScreenTitle;
    private DatabaseHelper databaseHelper;
    private long noteId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_note);

        editTitle = findViewById(R.id.editTitle);
        editContent = findViewById(R.id.editContent);
        buttonSave = findViewById(R.id.buttonSave);
        textScreenTitle = findViewById(R.id.textScreenTitle);

        databaseHelper = new DatabaseHelper(this);

        if (getIntent() != null && getIntent().hasExtra(EXTRA_NOTE_ID)) {
            noteId = getIntent().getLongExtra(EXTRA_NOTE_ID, -1);
            Note note = databaseHelper.getNoteById(noteId);
            if (note != null) {
                textScreenTitle.setText("Sửa ghi chú");
                editTitle.setText(note.getTitle());
                editContent.setText(note.getContent());
            }
        } else {
            textScreenTitle.setText("Thêm ghi chú");
        }

        buttonSave.setOnClickListener(v -> saveNote());
    }

    private void saveNote() {
        String title = editTitle.getText().toString().trim();
        String content = editContent.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            Toast.makeText(this, "Vui lòng nhập tiêu đề", Toast.LENGTH_SHORT).show();
            return;
        }

        if (noteId == -1) {
            databaseHelper.insertNote(title, content);
        } else {
            databaseHelper.updateNote(noteId, title, content);
        }

        setResult(RESULT_OK);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
