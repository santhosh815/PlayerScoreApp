package com.example.playerscoreapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText name, score;
    Button addBtn;
    ListView listView;
    DBHelper db;

    boolean isUpdate = false;
    int selectedId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        name = findViewById(R.id.name);
        score = findViewById(R.id.score);
        addBtn = findViewById(R.id.addBtn);
        listView = findViewById(R.id.listView);

        db = new DBHelper(this);

        loadData();

        // ADD / UPDATE
        addBtn.setOnClickListener(v -> {
            String n = name.getText().toString();
            String s = score.getText().toString();

            if(n.isEmpty() || s.isEmpty()) {
                Toast.makeText(this, "Enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int sc = Integer.parseInt(s);

            if(isUpdate) {
                db.updatePlayer(selectedId, n, sc);
                Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
                addBtn.setText("Add Player");
                isUpdate = false;
            } else {
                db.insertPlayer(n, sc);
                Toast.makeText(this, "Player Added", Toast.LENGTH_SHORT).show();
            }

            name.setText("");
            score.setText("");
            loadData();
        });

        // DELETE (Long Press with Popup)
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Cursor c = db.getPlayers();
            int i = 0;

            while(c.moveToNext()) {
                if(i == position) {

                    int playerId = c.getInt(0);
                    String playerName = c.getString(1);

                    new android.app.AlertDialog.Builder(MainActivity.this)
                            .setTitle("Delete Player")
                            .setMessage("Delete " + playerName + "?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                db.deletePlayer(playerId);
                                Toast.makeText(MainActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                                loadData();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();

                    break;
                }
                i++;
            }
            return true;
        });

        // SELECT FOR UPDATE
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Cursor c = db.getPlayers();
            int i = 0;

            while(c.moveToNext()) {
                if(i == position) {
                    selectedId = c.getInt(0);
                    String playerName = c.getString(1);
                    int playerScore = c.getInt(2);

                    name.setText(playerName);
                    score.setText(String.valueOf(playerScore));

                    addBtn.setText("Update Player");
                    isUpdate = true;

                    break;
                }
                i++;
            }
        });
    }

    private void loadData() {
        Cursor c = db.getPlayers();
        ArrayList<String> list = new ArrayList<>();

        while(c.moveToNext()) {
            list.add(c.getString(1) + " - " + c.getInt(2));
        }

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);

        listView.setAdapter(adapter);
    }
}