package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
public class activity_players_board extends AppCompatActivity implements
        View.OnClickListener {
    // declare visible variables:
    private RecyclerView rv_players;
    private Button btn_back;
    // variables related to DB helper and adapter:
    private DatabaseHelper dbHelper;
    private ArrayList<Player> players;
    private adapter ea;
    private Button btn_delete;
    private Boolean deletetime = false;
    private String game;
    // initiate the screen:
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_players_board);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.pb_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        Intent intent = getIntent();
        game = intent.getStringExtra("game");
        if (game == null)
            game = "egg";
        players = new ArrayList<>();
        rv_players = (RecyclerView) findViewById(R.id.rv_players);
        btn_back = (Button)findViewById(R.id.btn_back);
        btn_delete = findViewById(R.id.btn_delete);
        ea = new adapter(players, game);
        this.btn_back.setOnClickListener(this);
        btn_delete.setOnClickListener(this);
        rv_players.setAdapter(ea);
        rv_players.setLayoutManager(new LinearLayoutManager(this));
        DatabaseReference playersRef = FirebaseDatabase.getInstance().getReference("Players");
        playersRef.addValueEventListener(new ValueEventListener(){
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot){
                players.clear();
                for (DataSnapshot data : snapshot.getChildren())
                {
                    Player p = data.getValue(Player.class);
                    if (p != null) {
                        if (game.equals("memory") && p.getScore() > 0)
                            players.add(p);
                        if (game.equals("egg") && p.getGames() > 0)
                            players.add(p);
                    }
                }
                if (game.equals("memory"))
                    Collections.sort(players, (a, b) -> b.getScore() - a.getScore());
                else
                    Collections.sort(players);
                ea.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
    @Override
    public void onClick(View view)
    {
        if (view == btn_back)
        {
            finish();
        }
        if (view == btn_delete && deletetime == false) {
            EditText input = new EditText(this);

            new AlertDialog.Builder(this)
                    .setView(input).setPositiveButton("Delete", (d, w) -> {
                        String name = input.getText().toString();
                        if (!name.isEmpty()) {
                            FirebaseDatabase.getInstance().getReference("Players").child(name).removeValue();
                        }
                    })
                    .setNegativeButton("Cancel", null).show();
        }
    }
}