package com.example.mynote;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView listViewNotes;
    private FloatingActionButton buttonAdd;
    private EditText editSearch;
    private TextView textEmpty;
    private NoteAdapter noteAdapter;
    private DatabaseHelper databaseHelper;
    private final ArrayList<Note> notes = new ArrayList<>();
    private String currentKeyword = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listViewNotes = findViewById(R.id.listNotes);
        buttonAdd = findViewById(R.id.buttonAdd);
        editSearch = findViewById(R.id.editSearch);
        textEmpty = findViewById(R.id.textEmpty);

        databaseHelper = new DatabaseHelper(this);
        noteAdapter = new NoteAdapter(notes, note -> {
            Intent intent = new Intent(MainActivity.this, AddEditNoteActivity.class);
            intent.putExtra(AddEditNoteActivity.EXTRA_NOTE_ID, note.getId());
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        listViewNotes.setLayoutManager(new LinearLayoutManager(this));
        listViewNotes.setAdapter(noteAdapter);

        buttonAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditNoteActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        setupSwipeToDelete();

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                currentKeyword = s.toString().trim();
                loadNotes();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    private void loadNotes() {
        notes.clear();
        if (currentKeyword.isEmpty()) {
            notes.addAll(databaseHelper.getAllNotes());
            textEmpty.setText("Chưa có ghi chú");
        } else {
            notes.addAll(databaseHelper.searchNotesByTitle(currentKeyword));
            textEmpty.setText("Không tìm thấy ghi chú");
        }
        noteAdapter.notifyDataSetChanged();
        textEmpty.setVisibility(notes.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder,
                                  RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Note note = noteAdapter.getNoteAt(position);

                new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Xóa ghi chú?")
                    .setMessage("Bạn có chắc muốn xóa ghi chú này không?")
                    .setNegativeButton("Hủy", (dialog, which) ->
                                noteAdapter.notifyItemChanged(position))
                    .setPositiveButton("Xóa", (dialog, which) -> {
                            databaseHelper.deleteNote(note.getId());
                            loadNotes();
                        })
                        .setOnCancelListener(dialog -> noteAdapter.notifyItemChanged(position))
                        .show();
            }

            @Override
            public void onChildDraw(Canvas c, RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder,
                                    float dX, float dY, int actionState, boolean isCurrentlyActive) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && dX < 0) {
                    Paint paint = new Paint();
                    paint.setColor(ContextCompat.getColor(MainActivity.this, R.color.danger_red));
                    Rect background = new Rect(viewHolder.itemView.getRight() + (int) dX,
                            viewHolder.itemView.getTop(),
                        viewHolder.itemView.getRight(),
                            viewHolder.itemView.getBottom());
                    c.drawRect(background, paint);

                    Paint textPaint = new Paint();
                    textPaint.setColor(ContextCompat.getColor(MainActivity.this, R.color.white));
                    textPaint.setTextSize(spToPx(16));
                    textPaint.setTypeface(Typeface.DEFAULT_BOLD);
                    textPaint.setAntiAlias(true);

                    String text = "Xóa";
                    float textWidth = textPaint.measureText(text);
                    float textX = viewHolder.itemView.getRight() - textWidth - dpToPx(24);
                    float textY = viewHolder.itemView.getTop()
                            + (viewHolder.itemView.getHeight() / 2f)
                            + (textPaint.getTextSize() / 2f);
                    if (textX > viewHolder.itemView.getRight() + dX) {
                        c.drawText(text, textX, textY, textPaint);
                    }
                }

                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(listViewNotes);
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }

    private float spToPx(float sp) {
        return sp * getResources().getDisplayMetrics().scaledDensity;
    }
}