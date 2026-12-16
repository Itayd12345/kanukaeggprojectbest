package com.example.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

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

import java.util.ArrayList;

public class MemoryGame extends AppCompatActivity implements
        View.OnClickListener {
    private TextView tv_player1;
    private TextView tv_player2;
    private TextView tv_score1;
    private TextView tv_score2;
    private Button btn_reset;
    private Button btn_scores;
    private ImageView img_gameOver;
    private ImageView img_back;
    private ImageButton[][] images;
    private int[] flowers = {
            R.drawable.egg1,
            R.drawable.egg2,
            R.drawable.egg3,
            R.drawable.egg4,
            R.drawable.egg5,
            R.drawable.egg6,
            R.drawable.egg7,
            R.drawable.egg8,
            R.drawable.egg9,
            R.drawable.egg10};
    private String name1 = "";
    private String name2 = "";
    private String password1 = "";
    private String password2 = "";
    private int score1 = 0;
    private int score2 = 0;
    private int clicks = 0;
    private int imgIndex;
    private int pairs = 0;
    private int currentIndex = -1;
    private int currentI = -1;
    private int currentJ = -1;
    private Player winner;
    private boolean isBusy = false;
    private Handler handler = new Handler();
    private String imgName;
    private MemoryManager mg;
    private String name;
    private String password;
    private int playerNum;
    private String roomID;
    private DatabaseReference roomRef;
    private boolean leaderUpdated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_memory_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        tv_player1 = (TextView) findViewById(R.id.tv_player1);
        tv_player2 = (TextView) findViewById(R.id.tv_player2);
        tv_score1 = (TextView) findViewById(R.id.tv_score1);
        tv_score2 = (TextView) findViewById(R.id.tv_score2);
        img_back = (ImageView) findViewById(R.id.img_back2);
        btn_reset = (Button) findViewById(R.id.btn_reset2);
        btn_scores = (Button) findViewById(R.id.btn_scores2);
        img_gameOver = (ImageView) findViewById(R.id.img_gameover);
        images = new ImageButton[4][5];
        //dbHelper = new DatabaseHelper(this);
        mg = new MemoryManager(this);
        img_back.setOnClickListener(this);
        btn_reset.setOnClickListener(this);
        btn_scores.setOnClickListener(this);
        Intent intent = getIntent();
        name = intent.getStringExtra("name");
        password = intent.getStringExtra("password");
        playerNum = intent.getIntExtra("playerNum", 0);
        roomID = intent.getStringExtra("roomID");
        tv_player1.setText(name1);
        tv_player1.setTextColor(Color.BLUE);
        tv_player2.setText(name2);
        tv_score1.setText(String.valueOf(score1));
        tv_score1.setTextColor(Color.BLUE);
        tv_score2.setText(String.valueOf(score2));
        for (int i = 0; i < this.images.length; i++) {
            for (int j = 0; j < this.images[i].length; j++) {
                imgName = "imgbtn_back" + (i * 5 + j + 1);
                int imgID = getResources().getIdentifier(imgName, "id", getPackageName());
                this.images[i][j] = (ImageButton) findViewById(imgID);
                this.images[i][j].setOnClickListener(this);
            }
        }
        img_gameOver.setVisibility(View.GONE);
        roomRef = FirebaseDatabase.getInstance().getReference("Rooms").child(roomID);
        roomRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    finish();
                    return;
                }
                Room r = snapshot.getValue(Room.class);
                if (r == null) return;
                if (r.getBoard() == null) {
                    if (playerNum == 0)
                        resetGame();
                    return;
                }
                if (r.getMatched() == null) return;
                showRoom(r);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
    public void resetGame() {
        tv_score1.setText("0");
        tv_score2.setText("0");
        score1 = 0;
        score2 = 0;
        pairs = 0;
        mg.setTurn(1);
        tv_player1.setTextColor(Color.BLUE);
        tv_score1.setTextColor(Color.BLUE);
        tv_player2.setTextColor(Color.BLACK);
        tv_score2.setTextColor(Color.BLACK);
        clicks = 0;
        isBusy = false;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                this.images[i][j].setImageResource(R.drawable.cardback2);
                this.images[i][j].setVisibility(View.VISIBLE);
                this.images[i][j].setClickable(true);
            }
        }
        mg.shuffleBoard();
        img_gameOver.setVisibility(View.GONE);
        ArrayList<Integer> board = new ArrayList<Integer>();
        ArrayList<Boolean> matched = new ArrayList<Boolean>();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                board.add(mg.getImageIndex(i, j));
                matched.add(false);
            }
        }
        roomRef.child("score1").setValue(0);
        roomRef.child("score2").setValue(0);
        roomRef.child("first").setValue(-1);
        roomRef.child("second").setValue(-1);
        roomRef.child("turn").setValue(0);
        roomRef.child("matched").setValue(matched);
        roomRef.child("board").setValue(board);
    }

    public int flipImage(int i, int j)
    {
        imgIndex = mg.getImageIndex(i, j);
        int imgID = flowers[imgIndex];
        this.images[i][j].setImageResource(imgID);
        this.images[i][j].setClickable(false);
        return imgIndex;
    }

    public int addScore()
    {
        if (mg.getTurn() == 1) {
            score1++;
            return 1;
        } else {
            score2++;
            return 2;
        }
    }
    public void sameImage(int i, int j)
    {
        pairs++;
        int tmpi = i;
        int tmpj = j;
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                images[tmpi][tmpj].setVisibility(View.INVISIBLE);
                images[currentI][currentJ].setVisibility(View.INVISIBLE);
                isBusy = false;
                roomRef.child("matched").child(String.valueOf(tmpi * 5 + tmpj)).setValue(true);
                roomRef.child("matched").child(String.valueOf(currentI * 5 + currentJ)).setValue(true);
                roomRef.child("first").setValue(-1);
                roomRef.child("second").setValue(-1);
            }
        }, 500);
        int t = addScore();
        if(t == 1)
            tv_score1.setText(String.valueOf(score1));
        if(t == 2)
            tv_score2.setText(String.valueOf(score2));
        roomRef.child("score1").setValue(score1);
        roomRef.child("score2").setValue(score2);
        finishGame();
    }
    public void differentImage(int i, int j)
    {
        int tmpi = i;
        int tmpj = j;
        handler.postDelayed(new Runnable(){
            @Override
            public void run() {
                images[tmpi][tmpj].setImageResource(R.drawable.cardback2);
                images[tmpi][tmpj].setClickable(true);
                images[currentI][currentJ].setImageResource(R.drawable.cardback2);
                images[currentI][currentJ].setClickable(true);
                switchColors();
                if(mg.getTurn() == 1)
                    mg.setTurn(2);
                else
                    mg.setTurn(1);
                isBusy = false;
                roomRef.child("first").setValue(-1);
                roomRef.child("second").setValue(-1);
                roomRef.child("turn").setValue((playerNum + 1) % 2);
            }
        },1000);
    }
    public void switchColors(){
        if (tv_player1.getCurrentTextColor() == Color.BLUE)
        {
            tv_player1.setTextColor(Color.BLACK);
            tv_score1.setTextColor(Color.BLACK);
            tv_player2.setTextColor(Color.BLUE);
            tv_score2.setTextColor(Color.BLUE);
        }
        else
        {
            tv_player1.setTextColor(Color.BLUE);
            tv_score1.setTextColor(Color.BLUE);
            tv_player2.setTextColor(Color.BLACK);
            tv_score2.setTextColor(Color.BLACK);
        }
    }
    public void finishGame()
    {
        if (mg.checkFinish(pairs))
        {
            handler.postDelayed(new Runnable()
            {
                @Override
                public void run() {
                    if (mg.checkFinish(pairs)) {
                        img_gameOver.setVisibility(View.VISIBLE);
                    }
                }
            },500);
            if (leaderUpdated == false) {
                leaderUpdated = true;
                if (mg.findWinner(score1, score2) == 1 && playerNum == 0) {
                    updateLeaderInFB(name, password, score1);
                }
                else{
                    if (mg.findWinner(score1, score2) == 2 && playerNum == 1) {
                        updateLeaderInFB(name, password, score2);
                    }
                }
            }
        }
        else
        {
            img_gameOver.setVisibility(View.GONE);
            leaderUpdated = false;
        }
    }
    public void updateLeaderInFB(String name, String password, int score)
    {
        // בקשת גישה לשחקן הספציפי בכל היררכיית השחקנים
        DatabaseReference LeaderRef =
                FirebaseDatabase.getInstance().getReference("Players").child(name);
        // פניה לשליפת מידע חד פעמית מהענן
        LeaderRef.addListenerForSingleValueEvent(new ValueEventListener()
        {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot)
            {
                if (snapshot.exists())
                {
                    Player p = snapshot.getValue(Player.class);
                    if(p != null)
                    {
                        int newScore = p.getScore()+score;
                        LeaderRef.child("score").setValue(newScore);
                    }
                }
                else
                {
                    Player p = new Player(name, password, 0, score);
                    LeaderRef.setValue(p);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
    public void clickCard(int i, int j) {
        roomRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Room r = snapshot.getValue(Room.class);
                if ((r != null) && (r.getTurn() == playerNum) &&
                        ("ready".equals(r.getStatus())) && (r.getSecond() == -1)) {
                    int num = i * 5 + j;
                    if (r.getFirst() == -1) {
                        roomRef.child("first").setValue(num);
                    } else {
                        if (num != r.getFirst()) {
                            isBusy = true;
                            roomRef.child("second").setValue(num);
                            currentI = r.getFirst() / 5;
                            currentJ = r.getFirst() % 5;
                            boolean b = mg.match(mg.getImageIndex(i, j),
                                    mg.getImageIndex(currentI, currentJ));
                            if (b == true)
                                sameImage(i, j);
                            else
                                differentImage(i, j);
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
    public void onClick(View view) {
        if (view == img_back) {
            finish();
        } else {
            if (view == btn_reset) {
                resetGame();
            } else {
                if (view == btn_scores) {
                    Intent intent = new Intent(MemoryGame.this, activity_players_board.class);
                    intent.putExtra("game", "memory");
                    startActivity(intent);
                } else {
                    if (isBusy)
                        return;
                    for (int i = 0; i < 4; i++) {
                        for (int j = 0; j < 5; j++) {
                            if (view == images[i][j]) {
                                clickCard(i, j);
                            }
                        }
                    }
                }
            }
        }
    }
        public void showRoom(Room r)
        {
            tv_player1.setText(r.getName1());
            tv_player2.setText(r.getName2());
            score1 = r.getScore1();
            score2 = r.getScore2();
            pairs = score1 + score2;
            tv_score1.setText(String.valueOf(score1));
            tv_score2.setText(String.valueOf(score2));
            mg.setTurn(r.getTurn() + 1);
            if (r.getTurn() == 0) {
                tv_player1.setTextColor(Color.BLUE);
                tv_score1.setTextColor(Color.BLUE);
                tv_player2.setTextColor(Color.BLACK);
                tv_score2.setTextColor(Color.BLACK);
            } else {
                tv_player1.setTextColor(Color.BLACK);
                tv_score1.setTextColor(Color.BLACK);
                tv_player2.setTextColor(Color.BLUE);
                tv_score2.setTextColor(Color.BLUE);
            }
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 5; j++) {
                    int num = i * 5 + j;
                    mg.setImageIndex(i, j, r.getBoard().get(num));
                    if (r.getMatched().get(num) == true) {
                        images[i][j].setVisibility(View.INVISIBLE);
                    } else {
                        images[i][j].setVisibility(View.VISIBLE);
                        if (num == r.getFirst() || num == r.getSecond()) {
                            flipImage(i, j);
                        } else {
                            images[i][j].setImageResource(R.drawable.cardback2);
                            images[i][j].setClickable(true);
                        }
                    }
                }
            }
            finishGame();
        }
}