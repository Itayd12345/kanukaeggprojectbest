package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Lobby extends AppCompatActivity implements View.OnClickListener {
    private TextView tv_welcome;
    private EditText et_code;
    private Button btn_create;
    private Button btn_join;
    private Button btn_close;
    private ImageView img_back;
    private String name;
    private String password;
    private String roomID;
    private boolean isCreator = true;
    private Button btn_egg;
    private  Button btn_memory;
    private String game = "egg";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lobby);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.loginMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        tv_welcome = (TextView) findViewById(R.id.tv_welcome);
        et_code = (EditText) findViewById(R.id.et_code);
        btn_create = (Button) findViewById(R.id.btn_create);
        btn_join = (Button) findViewById(R.id.btn_join);
        btn_close = (Button) findViewById(R.id.btn_close);
        img_back = (ImageView) findViewById(R.id.img_back);
        btn_egg = findViewById(R.id.btn_egg);
        btn_memory = findViewById(R.id.btn_memory);
        btn_create.setOnClickListener(this);
        btn_join.setOnClickListener(this);
        btn_create.setOnClickListener(this);
        btn_close.setOnClickListener(this);
        img_back.setOnClickListener(this);
        btn_egg.setOnClickListener(this);
        btn_memory.setOnClickListener(this);
        btn_close.setVisibility(View.INVISIBLE);
        Intent intent = getIntent();
        name = intent.getStringExtra("name");
        password = intent.getStringExtra("password");
        tv_welcome.setText("Welcome " + name);
    }
    @Override
    public void onClick(View view) {
        if (view == btn_create) {
            roomID = et_code.getText().toString().trim();
            if (roomID.isEmpty())
                Toast.makeText(this, "please enter room id", Toast.LENGTH_LONG).show();
            else {
                // בודקים אם הקוד כבר קיים במשחק
                DatabaseReference roomRef =
                        FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
                roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            Toast.makeText(Lobby.this, "room id already exists",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            // צור חדר חדש ועבור למסך המשחק
                            isCreator = true;
                            btn_close.setText("Close Room");
                            btn_close.setVisibility(View.VISIBLE);
                            Room newRoom = new Room(roomID, name, "", 10, "waiting");
                            newRoom.setGame(game);
                            roomRef.setValue(newRoom);
                            Intent intent;
                            if (game.equals("memory"))
                                intent = new Intent(Lobby.this, MemoryGame.class);
                            else
                                intent = new Intent(Lobby.this, MainActivity.class);
                            intent.putExtra("name", name);
                            intent.putExtra("password", password);
                            intent.putExtra("roomId", roomID);
                            intent.putExtra("playerNum", 0);
                            intent.putExtra("roomID", roomID);
                            startActivity(intent);
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(Lobby.this, "Database error: " +
                                error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
        if (view == btn_join) {
            roomID = et_code.getText().toString().trim();
            if (roomID.isEmpty())
                Toast.makeText(this, "please enter room id", Toast.LENGTH_LONG).show();
            else {
                // בודקים אם הקוד כבר קיים במשחק
                DatabaseReference roomRef =
                        FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
                roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            Toast.makeText(Lobby.this, "room id does not exists",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Room r = snapshot.getValue(Room.class);
                            roomRef.child("status").setValue("ready");
                            if (r != null && r.getName2().isEmpty()) {
                                isCreator = false;
                                btn_close.setText("Leave Room");
                                btn_close.setVisibility(View.VISIBLE);
                                roomRef.child("name2").setValue(name);
                                roomRef.child("status").setValue("ready");
                                Intent intent;
                                if ("memory".equals(r.getGame()))
                                    intent = new Intent(Lobby.this, MemoryGame.class);
                                else
                                    intent = new Intent(Lobby.this, MainActivity.class);
                                intent.putExtra("name", name);
                                intent.putExtra("password", password);
                                intent.putExtra("roomId", roomID);
                                intent.putExtra("playerNum", 1);
                                intent.putExtra("roomID", roomID);
                                startActivity(intent);
                            } else {
                                Toast.makeText(Lobby.this, "room is full",
                                        Toast.LENGTH_LONG).show();
                            }
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(Lobby.this, "Database error: " +
                                error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }
        if (view == img_back) {
            finish();
        }
        if (view == btn_close) {
            if (roomID != null) {
                DatabaseReference roomRef =
                        FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
                if (isCreator) {
                    roomRef.removeValue();
                    btn_close.setVisibility(View.INVISIBLE);
                } else {
                    roomRef.child("name2").setValue("");
                    roomRef.child("status").setValue("waiting");
                    btn_close.setVisibility(View.INVISIBLE);
                }
                roomID = null;
            }
        }
        if (view == btn_egg){
            game = "egg";
        }
        if (view == btn_memory){
            game = "memory";
        }
    }
}