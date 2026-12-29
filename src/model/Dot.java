package model;

public class Dot {
    public int row, col;
    public boolean eaten = false;
    public Dot next = null; // 为链表做准备

    public Dot(int row, int col) {
        this.row = row;
        this.col = col;
    }
} 