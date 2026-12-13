package com.example.myapplication;

import java.util.List;

public class Room
{
    private String roomId;
    private String name1;
    private String name2;
    private int eggCount;
    private String status;
    private int turn;
    private String game = "egg";
    private List<Integer> board;
    private List<Boolean> matched;
    private int first = -1;
    private int second = -1;
    private int score1;
    private int score2;
    public Room(){}
    public Room (String roomId, String name1, String name2, int eggCount, String status) {
        this.roomId = roomId;
        this.name1 = name1;
        this.name2 = name2;
        this.eggCount = eggCount;
        this.status = status;
        this.turn = 0;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getName1() {
        return name1;
    }

    public String getName2() {
        return name2;
    }

    public int getEggCount() {
        return eggCount;
    }

    public String getStatus() {
        return status;
    }

    public int getTurn() {
        return turn;
    }

    public String getGame() {
        return game;
    }

    public List<Integer> getBoard() {
        return board;
    }

    public List<Boolean> getMatched() {
        return matched;
    }

    public int getFirst() {
        return first;
    }

    public int getSecond() {
        return second;
    }

    public int getScore1() {
        return score1;
    }

    public int getScore2() {
        return score2;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public void setName1(String name1) {
        this.name1 = name1;
    }

    public void setName2(String name2) {
        this.name2 = name2;
    }

    public void setEggCount(int eggCount) {
        this.eggCount = eggCount;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setTurn(int turn) {
        this.turn = turn;
    }

    public void setGame(String game) {
        this.game = game;
    }

    public void setBoard(List<Integer> board) {
        this.board = board;
    }

    public void setMatched(List<Boolean> mached) {
        this.matched = mached;
    }

    public void setFirst(int first) {
        this.first = first;
    }

    public void setSecond(int second) {
        this.second = second;
    }

    public void setScore1(int score1) {
        this.score1 = score1;
    }

    public void setScore2(int score2) {
        this.score2 = score2;
    }
}