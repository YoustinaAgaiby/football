package com.example.football.service;

import com.example.football.model.Player;
import com.example.football.model.Team;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    public Player getTopScorer(Collection<Team> teams) {
        return teams.stream()
                .flatMap(t -> t.getPlayers().stream())
                .max(Comparator.comparingInt(Player::getGoals))
                .orElse(null);
    }

    public Team getBestTeamOverall(Collection<Team> teams) {
        return teams.stream()
                .sorted(Comparator.comparingInt(Team::getPoints).reversed()
                        .thenComparingInt(Team::getGoalDifference).reversed())
                .findFirst()
                .orElse(null);
    }

    public List<Player> topScorers(Collection<Team> teams, int limit) {
        return teams.stream()
                .flatMap(t -> t.getPlayers().stream())
                .sorted(Comparator.comparingInt(Player::getGoals).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<Team> getTeamsSortedByPoints(Collection<Team> teams) {
        return teams.stream()
                .sorted(Comparator.comparingInt(Team::getPoints).reversed()
                        .thenComparingInt(Team::getGoalDifference).reversed())
                .collect(Collectors.toList());
    }

}
