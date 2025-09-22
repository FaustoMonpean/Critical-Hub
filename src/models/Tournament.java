package models;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class Tournament {
    private String name;
    private LocalDate date;
    private String format;
    private ArrayList<Player> players;
    private int currentRound = 0;
    private ArrayList<Match> currentMatches = new ArrayList<>();
    private ArrayList<Match> pastMatches = new ArrayList<>();

    public Tournament(String name, int type, String format) {
        this.name = name;
        this.format = format;
        this.date = LocalDate.now();
        this.players = new ArrayList<>();
    }

    public void addPlayerInTournament(Player player) {
        this.players.add(player);
    }

    public String getName() {
        return name;
    }

    public String getFormat() {
        return format;
    }

    public LocalDate getDate() {
        return date;
    }

    public void showPlayersInTournament() {
        for (Player player : players) {
            System.out.println(player.toString());
        }
    }

    private boolean havePlayersPlayed(Player p1, Player p2) {
        for (Match match : pastMatches) {
            if ((match.getPlayer1().equals(p1) && match.getPlayer2().equals(p2)) ||
                    (match.getPlayer1().equals(p2) && match.getPlayer2().equals(p1))) {
                return true;
            }
        }
        return false;
    }

    private int calculateMaxRounds() {
        int playerCount = this.players.size();
        if (playerCount <= 1) {
            return 0;
        }
        return (int) Math.ceil(Math.log(playerCount) / Math.log(2));
    }

    // Metodo que controla o fluxo do torneio
    public void runTournament(Scanner scanner) {
        int maxRounds = calculateMaxRounds();
        System.out.println("Número máximo de rodadas para " + players.size() + " jogadores: " + maxRounds);

        while (currentRound < maxRounds) {
            startNextRound(scanner);
        }

        System.out.println("--- Torneio Finalizado! ---");
        System.out.println("--- Classificação Final ---");
        Collections.sort(players);
        for (int i = 0; i < players.size(); i++) {
            System.out.println((i + 1) + "º Lugar: " + players.get(i).toString());
        }

        saveResultsToFile();
        resetTournament();
    }

    private void saveResultsToFile() {
        String filename = this.name + "_" + this.date + ".csv";
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write("Posição,Primeiro Nome,Sobrenome,Pontuação\n");
            Collections.sort(this.players);
            for (int i = 0; i < this.players.size(); i++) {
                Player player = this.players.get(i);
                bw.write(String.format("%d,%s,%s,%d\n", (i + 1), player.getFirstName(), player.getLastName(), player.getPontuacao()));
            }
            System.out.println("Resultados do torneio salvos em " + filename);
        } catch (IOException e) {
            System.err.println("Erro ao salvar os resultados do torneio: " + e.getMessage());
        }
    }

    private void resetTournament() {
        for (Player player : this.players) {
            player.setPontuacao(0);
        }
        this.currentRound = 0;
        this.currentMatches.clear();
        this.pastMatches.clear();
        System.out.println("Torneio '" + this.name + "' foi resetado. Os jogadores agora têm pontuação zero.");
    }

    // Lógica para iniciar a próxima rodada
    private void startNextRound(Scanner scanner) {
        currentRound++;
        System.out.println("\n--- Rodada " + currentRound + " ---");

        currentMatches.clear();

        ArrayList<Player> playersToPair = new ArrayList<>(players);

        if (currentRound == 1) {
            Collections.shuffle(playersToPair);
        } else {
            Collections.sort(playersToPair);
        }

        if (playersToPair.size() % 2 != 0) {
            System.out.println("O jogador " + playersToPair.get(playersToPair.size() - 1).getFirstName() + " tem uma vitória automática (Bye)!");
            playersToPair.get(playersToPair.size() - 1).setPontuacao(playersToPair.get(playersToPair.size() - 1).getPontuacao() + 3);
            playersToPair.remove(playersToPair.size() - 1);
        }

        while (!playersToPair.isEmpty()) {
            Player p1 = playersToPair.remove(0);

            Player p2 = null;
            int opponentIndex = -1;
            for (int i = 0; i < playersToPair.size(); i++) {
                if (!havePlayersPlayed(p1, playersToPair.get(i))) {
                    p2 = playersToPair.get(i);
                    opponentIndex = i;
                    break;
                }
            }

            if (p2 != null) {
                playersToPair.remove(opponentIndex);
                currentMatches.add(new Match(p1, p2));
            } else {
                System.out.println("Não foi possível encontrar um oponente para " + p1.getFirstName());
                players.remove(p1);
                break;
            }
        }

        System.out.println("\n--- Partidas da Rodada " + currentRound + " ---");
        for (Match match : currentMatches) {
            System.out.println(match.getPlayer1().getFirstName() + " vs " + match.getPlayer2().getFirstName());
        }

        for (Match match : currentMatches) {
            System.out.println("\n--- Inserir Vencedor ---");
            System.out.println("Vencedor de " + match.getPlayer1().getFirstName() + " vs " + match.getPlayer2().getFirstName() + "?");
            System.out.println("Digite o vencedor (1 para " + match.getPlayer1().getFirstName() + ", 2 para " + match.getPlayer2().getFirstName() + "): ");
            int winnerChoice = scanner.nextInt();
            scanner.nextLine();
            if (winnerChoice == 1) {
                match.setWinner(match.getPlayer1());
                match.getPlayer1().setPontuacao(match.getPlayer1().getPontuacao() + 3);
            } else if (winnerChoice == 2) {
                match.setWinner(match.getPlayer2());
                match.getPlayer2().setPontuacao(match.getPlayer2().getPontuacao() + 3);
            }
        }
        pastMatches.addAll(currentMatches);
    }

    @Override
    public String toString() {
        return "Nome: " + this.name + " || Formato: " + this.format;
    }
}