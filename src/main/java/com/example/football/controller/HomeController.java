package com.example.football.controller;

import com.example.football.model.Player;
import com.example.football.model.Team;
import com.example.football.model.Match;
import com.example.football.service.DataStore;
import com.example.football.service.StandingsApiClient;
import com.example.football.service.StatisticsService;
import com.example.football.service.TopScorersApiClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    private final DataStore dataStore;
    private final StatisticsService stats;
    private final TopScorersApiClient topScorersApiClient;
    private final StandingsApiClient standingsApiClient;

    public HomeController(DataStore dataStore, StatisticsService stats, TopScorersApiClient topScorersApiClient, StandingsApiClient standingsApiClient) {
        this.dataStore = dataStore;
        this.stats = stats;
        this.topScorersApiClient = topScorersApiClient;
        this.standingsApiClient = standingsApiClient;
    }


    @GetMapping("/")
    public String home(Model model) {
        Collection<Team> teams = dataStore.getTeams();
        Team bestTeam = stats.getTeamsSortedByPoints(teams).stream().findFirst().orElse(null);
        List<Player> scorers = topScorersApiClient.getTopScorers(2023);
        List<Match> recentFive = dataStore.getMatches().stream()
                .sorted(Comparator.comparing(Match::getDate).reversed())
                .limit(5)
                .collect(Collectors.toList());
        Player topScorer = scorers.isEmpty() ? null : scorers.get(0);
        model.addAttribute("topScorer", topScorer);
        model.addAttribute("bestOverall", bestTeam);
        model.addAttribute("players", stats.topScorers(teams, 6));
        model.addAttribute("recentMatches", recentFive);
        model.addAttribute("seasons", 2025);
        return "index";
    }


    @GetMapping("/matches")
    public String matches(Model model) {
        model.addAttribute("matches", dataStore.getMatches());
        return "matches";
    }

    @GetMapping("/standings")
    public String standings(@RequestParam(name = "season", required = false) Integer season,
                            Model model) {
        if (season == null) {
            season = 2023;
        }

        List<Team> table = standingsApiClient.getStandings(season);
        List<Integer> seasons = standingsApiClient.getAvailableSeasons();

        model.addAttribute("table", table);
        model.addAttribute("seasons", seasons);
        model.addAttribute("selectedSeason", season);

        return "standings";
    }

    @GetMapping("/players")
    public String players(@RequestParam(value = "season", required = false) Integer season, Model model) {
        if (season == null) {
            season = 2023;
        }
        model.addAttribute("players", topScorersApiClient.getTopScorers(season));
        model.addAttribute("seasons", topScorersApiClient.getAvailableSeasons());
        model.addAttribute("selectedSeason", season);
        return "players";
    }


    @GetMapping("/about")
    public String about() {
        return "about";
    }
}
