package com.example.football.service;

import com.example.football.model.Match;
import com.example.football.model.Team;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class FootballDataApiClient {

    @Value("${football.api.baseUrl:https://api.football-data.org/v4}")
    private String baseUrl;

    @Value("${football.api.key}")
    private String apiKey;

    @Value("${football.api.competition:PL}")
    private String competition;

    @Value("${football.api.season:2024}")
    private String season;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();
    private Map<String, Team> teamCache = new ConcurrentHashMap<>();
    private List<Match> matchesCache = Collections.synchronizedList(new ArrayList<>());
    private boolean initialized = false;

    private HttpEntity<String> authedEntity() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Auth-Token", apiKey);
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        return new HttpEntity<>(headers);
    }

    private void ensureLoaded() {
        if (initialized) return;
        loadTeams();
        loadMatchesAndUpdateStandings();
        initialized = true;
    }


    private void loadTeams() {
        try {
            String url = String.format("%s/competitions/%s/standings?season=%s", baseUrl, competition, season);
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, authedEntity(), String.class);
            JsonNode root = mapper.readTree(resp.getBody());
            JsonNode standings = root.get("standings");

            if (standings != null && standings.isArray()) {
                for (JsonNode table : standings.get(0).get("table")) {
                    String name = table.get("team").get("name").asText();
                    int playedGames = table.get("playedGames").asInt();
                    int won = table.get("won").asInt();
                    int draw = table.get("draw").asInt();
                    int lost = table.get("lost").asInt();
                    int goalsFor = table.get("goalsFor").asInt();
                    int goalsAgainst = table.get("goalsAgainst").asInt();
                    int points = table.get("points").asInt();
                    int goalDiff = table.get("goalDifference").asInt();

                    Team team = new Team(name, won, draw, lost, goalsFor, goalsAgainst, goalDiff, points);
                    teamCache.put(name, team);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load standings: " + e.getMessage());
        }
    }


    private void loadMatchesAndUpdateStandings() {
        try {
            String url = String.format("%s/competitions/%s/matches?season=%s&status=FINISHED", baseUrl, competition, season);
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, authedEntity(), String.class);
            JsonNode root = mapper.readTree(resp.getBody());
            JsonNode arr = root.get("matches");
            if (arr != null && arr.isArray()) {
                for (JsonNode m : arr) {
                    String utcDate = m.get("utcDate").asText();
                    LocalDate date = LocalDate.parse(utcDate.substring(0, 10));
                    JsonNode homeNode = m.get("homeTeam");
                    JsonNode awayNode = m.get("awayTeam");
                    String homeName = homeNode.get("name").asText();
                    String awayName = awayNode.get("name").asText();

                    Team home = teamCache.computeIfAbsent(homeName, Team::new);
                    Team away = teamCache.computeIfAbsent(awayName, Team::new);

                    JsonNode score = m.get("score");
                    JsonNode fullTime = score.get("fullTime");
                    int hg = fullTime.get("home").isNull() ? 0 : fullTime.get("home").asInt();
                    int ag = fullTime.get("away").isNull() ? 0 : fullTime.get("away").asInt();

                    String seasonLabel = buildSeasonLabel(season);
                    Match match = new Match(home, away, hg, ag, date, seasonLabel);
                    matchesCache.add(match);
                    match.applyToTeams();
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load matches: " + e.getMessage());
        }
    }

    private String buildSeasonLabel(String year) {
        try {
            int y = Integer.parseInt(year);
            return y + "/" + String.valueOf((y + 1) % 100).format("%02d");
        } catch (Exception e) {
            return year;
        }
    }

    public Collection<Team> getTeams() {
        ensureLoaded();
        return teamCache.values();
    }

    public List<Match> getMatches() {
        ensureLoaded();
        return matchesCache;
    }

    public String getSeasonLabel() {
        return buildSeasonLabel(season);
    }

    public Set<String> seasons() {
        return new TreeSet<>(Collections.singleton(getSeasonLabel()));
    }
}