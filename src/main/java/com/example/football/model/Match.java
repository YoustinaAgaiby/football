package com.example.football.model;

import java.time.LocalDate;

public class Match {
    private Team homeTeam;
    private Team awayTeam;
    private int homeGoals;
    private int awayGoals;
    private LocalDate date;
    private String season;

    public Match(Team homeTeam, Team awayTeam, int homeGoals, int awayGoals, LocalDate date, String season) {
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.homeGoals = homeGoals;
        this.awayGoals = awayGoals;
        this.date = date;
        this.season = season;
        updateTeamStats();
    }

    private void updateTeamStats() {
        homeTeam.recordMatch(homeGoals, awayGoals);
        awayTeam.recordMatch(awayGoals, homeGoals);
    }


    public void applyToTeams() {
        homeTeam.recordMatch(homeGoals, awayGoals);
        awayTeam.recordMatch(awayGoals, homeGoals);
    }
    
    public String getResultLine() {
        return date + " — " + homeTeam.getName() + " " + homeGoals + " : " + awayGoals + " " + awayTeam.getName();
    }

    public Team getHomeTeam() { return homeTeam; }
    public Team getAwayTeam() { return awayTeam; }
    public int getHomeGoals() { return homeGoals; }
    public int getAwayGoals() { return awayGoals; }
    public LocalDate getDate() { return date; }
    public String getSeason() { return season; }
}
