package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {
    TextView tv_title;
    TextView tv_helpme;
    TextView tv_count;
    ImageButton imgbtn_egg;
    Button btn_reset;
    Button btn_back;
    Switch swtch_lightdark;
    Button btn_scores;
    private DatabaseHelper dbHelper;
    private EggManager em;
    private int playerNum;
    private String roomID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        em = new EggManager(this);
        Intent intent = getIntent();
        em.setName(intent.getStringExtra("name"));
        em.setPassword(intent.getStringExtra("password"));
        playerNum = intent.getIntExtra("playerNum", 0);
        roomID = intent.getStringExtra("roomID");
        tv_count = findViewById(R.id.tv_count);
        imgbtn_egg = findViewById(R.id.imgbtn_egg);
        btn_reset = findViewById(R.id.btn_reset);
        btn_back = findViewById(R.id.btn_back);
        tv_helpme = findViewById(R.id.tv_helpme);
        btn_scores = findViewById(R.id.btn_scores);
        swtch_lightdark = findViewById(R.id.swch_lightdark);
        dbHelper = new DatabaseHelper(this);
        tv_helpme.setText(em.getName() + " help me");
        imgbtn_egg.setOnClickListener(this);
        btn_reset.setOnClickListener(this);
        btn_back.setOnClickListener(this);
        swtch_lightdark.setOnClickListener(this);
        btn_scores.setOnClickListener(this);
        tv_count.setText(String.valueOf(em.getCount()));
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tv_title), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        DatabaseReference roomRef =
                FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
        roomRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    finish();
                    return;
                }
                Room r = snapshot.getValue(Room.class);
                if (r == null) return;
                if ("waiting".equals(r.getStatus())) {
                    tv_helpme.setText("Waiting for player 2...");
                    imgbtn_egg.setEnabled(false);
                } else {
                    if ("ready".equals(r.getStatus())) {
                        if (r.getEggCount() == 0) {
                            imgbtn_egg.setImageResource(R.drawable.hatchchicken);
                            tv_count.setVisibility(View.INVISIBLE);
                            tv_helpme.setVisibility(View.INVISIBLE);
                        } else {
                            imgbtn_egg.setEnabled(true);
                            em.setCount(r.getEggCount());
                            imgbtn_egg.setImageResource(R.drawable.niceegg);
                            tv_count.setVisibility(View.VISIBLE);
                            tv_helpme.setVisibility(View.VISIBLE);
                            tv_count.setText(String.valueOf(r.getEggCount()));
                            if (r.getTurn() == playerNum) {
                                tv_helpme.setText("Your turn!");
                            } else {
                                tv_helpme.setText("Opponent's turn...");
                            }
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }

    @Override
    public void onClick(View v) {
        if (v == imgbtn_egg) {
            clickEgg();
        }
        if (v == btn_reset) {
            em.setCount(10);
            FirebaseDatabase.getInstance().getReference("Rooms").child(roomID).child("eggCount").setValue(10);
            tv_count.setText(String.valueOf(em.getCount()));
            imgbtn_egg.setImageResource(R.drawable.niceegg);
            tv_count.setVisibility(View.VISIBLE);
            tv_helpme.setVisibility(View.VISIBLE);
        }
        if (em.isItTime())
            imgbtn_egg.setImageResource(R.drawable.hatchchicken);
        if (v == btn_back)
            finish();
        if (v == swtch_lightdark) {
            if (swtch_lightdark.isChecked())
                imgbtn_egg.setAlpha(0.5f);
            else
                imgbtn_egg.setAlpha(1f);
        }
        if (v == btn_scores) {
            Intent intent = new Intent(this, activity_players_board.class);
            intent.putExtra("game", "egg");
            startActivity(intent);
        }
    }

    public void updateGamesInFB(String name, String password) {
        DatabaseReference playerRef = FirebaseDatabase.getInstance().getReference("Players").child(name);
        playerRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Player p = new Player(name, password, 1);
                    playerRef.setValue(p);
                } else {
                    Player p = snapshot.getValue(Player.class);
                    if (p != null) {
                        int games = p.getGames() + 1;
                        playerRef.child("games").setValue(games);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
            }
        });
    }
    public void clickEgg() {
        DatabaseReference roomRef =
                FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
        roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    finish();
                } else {
                    Room r = snapshot.getValue(Room.class);
                    if ((r != null) && (r.getTurn() == playerNum) &&
                            (r.getStatus().equals("ready")) && (r.getEggCount() > 0)) {
                        em.setCount(r.getEggCount() - 1);
                        roomRef.child("eggCount").setValue(em.getCount());
                        if (em.isItTime()) {
                            imgbtn_egg.setImageResource(R.drawable.hatchchicken);
                            tv_count.setVisibility(View.INVISIBLE);
                            tv_helpme.setVisibility(View.INVISIBLE);
                            updateGamesInFB(em.getName(), em.getPassword());
                        } else {
                            tv_count.setText(String.valueOf(em.getCount()));
                            roomRef.child("turn").setValue((playerNum + 1) % 2);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
}