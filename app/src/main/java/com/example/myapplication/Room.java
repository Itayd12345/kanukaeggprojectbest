package com.example.myapplication;

public class Room
{
    private String roomId;
    private String name1;
    private String name2;
    private int eggCount;
    private String status;
    private int turn;
    public Room(){}
    public Room (String roomId, String name1, String name2, int eggCount, String
            status) {
        this.roomId = roomId;
        this.name1 = name1;
        this.name2 = name2;
        this.eggCount = eggCount;
        this.status = status;
        this.turn = 0;
    }
    public void setRoomId(String roomId){this.roomId = roomId;}
    public void setName1(String name1){this.name1 = name1;}
    public void setName2(String name2){this.name2 = name2;}
    public void setEggCount(int eggCount){this.eggCount = eggCount;}
    public void setStatus(String status){this.status = status;}
    public void setTurn(int turn){this.turn = turn;}
    public String getRoomId(){return roomId;}
    public String getName1(){return name1;}
    public String getName2(){return name2;}
    public int getEggCount(){return eggCount;}
    public String getStatus() {return status;}
    public int getTurn(){return turn;}
}