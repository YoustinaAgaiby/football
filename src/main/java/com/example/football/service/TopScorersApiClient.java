package com.example.football.service;

import com.example.football.model.Player;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Component
public class TopScorersApiClient {

    @Value("${apifootball.baseUrl}")
    private String baseUrl;

    @Value("${apifootball.apiKey}")
    private String apiKey;

    @Value("${apifootball.leagueId}")
    private Integer leagueId;

    @Value("${apifootball.season}")
    private Integer season;

    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<Player> getTopScorers(int season) {
        List<Player> scorers = new ArrayList<>();
        try {
            String url = String.format("%s/players/topscorers?league=%d&season=%d",
                    baseUrl, leagueId, season);

            HttpHeaders headers = new HttpHeaders();
            headers.set("x-apisports-key", apiKey);
            HttpEntity<Void> req = new HttpEntity<>(headers);

            ResponseEntity<String> resp = rest.exchange(url, HttpMethod.GET, req, String.class);
            JsonNode root = mapper.readTree(resp.getBody()).get("response");

            for (JsonNode node : root) {
                String name = node.get("player").get("name").asText();
                String team = node.get("statistics").get(0).get("team").get("name").asText();
                int goals = node.get("statistics").get(0).get("goals").get("total").asInt();

                scorers.add(new Player(name, team, goals));
            }
        } catch (Exception e) {
            System.err.println("Error fetching top scorers: " + e.getMessage());
        }
        return scorers;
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

            for (JsonNode season : root) {
                seasons.add(season.get("year").asInt());
            }
        } catch (Exception e) {
            System.err.println("Error fetching seasons: " + e.getMessage());
        }
        return seasons;
    }
}

