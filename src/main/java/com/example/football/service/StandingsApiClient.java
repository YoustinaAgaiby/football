package com.example.football.service;

import com.example.football.model.Team;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Component
public class StandingsApiClient {

    private final String apiKey = "9aa0618e4b206ed016e1abe21b77eaa9";
    private final String baseUrl = "https://v3.football.api-sports.io";
    private final int leagueId = 39;
    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();


    public List<Team> getStandings(int season) {
        List<Team> table = new ArrayList<>();
        try {
            String url = String.format("%s/standings?league=%d&season=%d", baseUrl, leagueId, season);

            HttpHeaders headers = new HttpHeaders();
            headers.set("x-apisports-key", apiKey);
            HttpEntity<Void> req = new HttpEntity<>(headers);

            ResponseEntity<String> resp = rest.exchange(url, HttpMethod.GET, req, String.class);
            JsonNode root = mapper.readTree(resp.getBody())
                    .get("response").get(0)
                    .get("league").get("standings").get(0);

            for (JsonNode node : root) {
                String name = node.get("team").get("name").asText();
                int wins = node.get("all").get("win").asInt();
                int draws = node.get("all").get("draw").asInt();
                int losses = node.get("all").get("lose").asInt();
                int gf = node.get("all").get("goals").get("for").asInt();
                int ga = node.get("all").get("goals").get("against").asInt();
                int gd = gf - ga;
                int pts = node.get("points").asInt();

                table.add(new Team(name, wins, draws, losses, gf, ga, gd, pts));
            }
        } catch (Exception e) {
            System.err.println("Error fetching standings: " + e.getMessage());
        }
        return table;
    }


    public List<Integer> getAvailableSeasons() {
        List<Integer> seasons = new ArrayList<>();
        try {
            String url = String.format("%s/leagues?id=%d", baseUrl, leagueId);

            HttpHeaders headers = new HttpHeaders();
            headers.set("x-apisports-key", apiKey);
            HttpEntity<Void> req = new HttpEntity<>(headers);

            ResponseEntity<String> resp = rest.exchange(url, HttpMethod.GET, req, String.class);
            JsonNode root = mapper.readTree(resp.getBody())
                    .get("response").get(0).get("seasons");

            for (JsonNode s : root) {
                seasons.add(s.get("year").asInt());
            }
        } catch (Exception e) {
            System.err.println("Error fetching seasons: " + e.getMessage());
        }
        return seasons;
    }
}
