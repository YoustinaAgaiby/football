package com.example.football.service;

import com.example.football.model.Match;
import com.example.football.model.Team;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Component
public class DataStore {

    private final FootballDataApiClient api;

    public DataStore(FootballDataApiClient api) {
        this.api = api;
    }

    public Collection<Team> getTeams() {
        return api.getTeams();
    }

    public List<Match> getMatches() {
        return api.getMatches();
    }

    public List<Team> standingsForSeason(String season) {
        return api.getTeams().stream()
                .sorted((a,b) -> {
                    int byPts = Integer.compare(b.getPoints(), a.getPoints());
                    if (byPts != 0) return byPts;
                    int byGD = Integer.compare(b.getGoalDifference(), a.getGoalDifference());
                    if (byGD != 0) return byGD;
                    return a.getName().compareTo(b.getName());
                })
                .toList();
    }

    public Set<String> seasons() {
        return api.seasons();
    }
}
