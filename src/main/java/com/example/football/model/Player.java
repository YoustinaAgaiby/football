package com.example.football.model;

public class Player {
    private String name;
    private String team;
    private int goals;
    private int assists;

    public Player(String name, String team, int goals) {
        this.name = name;
        this.team = team;
        this.goals = goals;
    }

    public void addGoal() { goals++; }
    public void addAssist() { assists++; }

    public String getName() { return name; }
    public String getTeam(){return team; }
    public int getGoals() { return goals; }
    public int getAssists() { return assists; }

    public void setGoals(int goals) { this.goals = goals; }
    public void setAssists(int assists) { this.assists = assists; }
}
