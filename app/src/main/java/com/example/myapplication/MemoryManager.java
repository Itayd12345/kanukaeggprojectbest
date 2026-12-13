package com.example.myapplication;

import java.util.ArrayList;
import java.util.Random;

public class MemoryManager
{
    private MemoryGame mg;
    private int turn = 1;
    private int[][] imageNums = new int[4][5];
    public MemoryManager(MemoryGame mg)
    {
        this.mg = mg;
    }
    public int getTurn(){return turn;}
    public void setTurn(int turn){this.turn = turn;}
    public int getImageIndex(int i, int j)
    {
        return imageNums[i][j];
    }
    public void setImageIndex(int i, int j, int num)
    {
        imageNums[i][j] = num;
    }
    public void shuffleBoard()
    {
        ArrayList<Integer> nums = new ArrayList<Integer>();
        for (int i = 0; i <= 9; i++) {
            nums.add(i);
            nums.add(i);
        }
        Random r = new Random();
        int index;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                index = r.nextInt(nums.size());
                imageNums[i][j] = nums.get(index);
                nums.remove(index);
            }
        }
    }
    public boolean match(int index1, int index2)
    {
        return (index1 == index2);
    }
    public boolean checkFinish(int pairs)
    {
        return(pairs == 10);
    }
    public int findWinner(int i, int j)
    {
        if(i>j)
            return 1;
        else
        {
            if (j>i)
                return 2;
            else return 0;
        }
    }
}