package TabellenScraper;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.io.IOException;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class TabellenScraper {

    // Class to store one team's standings
    public static class TeamStanding {
        private int position;
        private String teamName;
        private int gamesPlayed;
        private int goalsFor;
        private int goalsAgainst;
        private int points;

        public TeamStanding(int position, String teamName, int gamesPlayed,
                            int goalsFor, int goalsAgainst, int points) {
            this.position = position;
            this.teamName = teamName;
            this.gamesPlayed = gamesPlayed;
            this.goalsFor = goalsFor;
            this.goalsAgainst = goalsAgainst;
            this.points = points;
        }

        @Override
        public String toString() {
            return String.format(
                    "%2d. %-25s | Games: %2d | Goals: %d:%d | Points: %d",
                    position, teamName, gamesPlayed, goalsFor, goalsAgainst, points
            );
        }

        // Getters
        public int getPosition() { return position; }
        public String getTeamName() { return teamName; }
        public int getGamesPlayed() { return gamesPlayed; }
        public int getGoalsFor() { return goalsFor; }
        public int getGoalsAgainst() { return goalsAgainst; }
        public int getPoints() { return points; }
    }

    public static void main(String[] args) {
        try {
            String url = "https://www.handball.net/mannschaften/handball4all.ol-rheinland-pfalz-saar.1124341/tabelle";

            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

            Elements rows = doc.select("table tr");
            List<TeamStanding> standings = new ArrayList<>();

            for (Element row : rows) {
                Elements cells = row.select("td");

                if (cells.size() > 0) {
                    try {
                        int position = Integer.parseInt(cells.get(0).text().trim());
                        String teamName = cells.get(2).text().trim();
                        int gamesPlayed = Integer.parseInt(cells.get(3).text().trim());

                        String[] goals = cells.get(4).text().split(":");
                        int goalsFor = Integer.parseInt(goals[0].trim());
                        int goalsAgainst = Integer.parseInt(goals[1].trim());

                        String pointsText = cells.get(5).text().trim();
                        int points = Integer.parseInt(pointsText.split(":")[0]);

                        TeamStanding team = new TeamStanding(position, teamName, gamesPlayed,
                                goalsFor, goalsAgainst, points);
                        standings.add(team);
                    } catch (NumberFormatException e) {
                        // skip header or invalid rows
                    }
                }
            }

            // Print all standings
            for (TeamStanding t : standings) {
                System.out.println(t);
            }

            // Export to CSV
            exportToCSV(standings, "handball_standings.csv");

            System.out.println("\nData saved to handball_standings.csv");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Method to export standings to CSV
    private static void exportToCSV(List<TeamStanding> standings, String fileName) throws IOException {
        try (FileWriter writer = new FileWriter(fileName)) {
            // CSV header
            writer.write("Position,Team Name,Games Played,Goals For,Goals Against,Points\n");

            // CSV rows
            for (TeamStanding t : standings) {
                writer.write(String.format("%d,%s,%d,%d,%d,%d\n",
                        t.getPosition(),
                        t.getTeamName().replace(",", ""), // remove commas to avoid CSV issues
                        t.getGamesPlayed(),
                        t.getGoalsFor(),
                        t.getGoalsAgainst(),
                        t.getPoints()
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
