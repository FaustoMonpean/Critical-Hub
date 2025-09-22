import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import models.Player;
import models.Tournament;

public class Main {

    private static final String PLAYERS_FILE = "players.csv";
    private static final String TOURNAMENTS_FILE = "tournaments.csv";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int menu;
        boolean menuStatus = true;

        List<Tournament> tournamentList = new ArrayList<>();
        List<Player> playersList = new ArrayList<>();

        // Tenta carregar os dados salvos ao iniciar o programa
        loadData(playersList, tournamentList);

        while (menuStatus) {
            System.out.println(String.format("""
                    ------------
                    CRITICAL HUB
                    ------------
                    
                    [ 1 ] Criar Torneio
                    [ 2 ] Cadastrar Jogador
                    [ 3 ] Exibir Jogadores Cadastrados
                    [ 4 ] Acessar um Torneio Criado
                    [ 5 ]
                    [ 0 ] Finalizar e Salvar
                    """));
            menu = scanner.nextInt();
            scanner.nextLine();
            switch (menu) {
                case 1:
                    System.out.println("Digite o nome do torneio: ");
                    String name = scanner.nextLine();
                    System.out.println("Digite o formato do torneio: ");
                    String format = scanner.nextLine();
                    Tournament newTournament = new Tournament(name, 1, format);
                    tournamentList.add(newTournament);
                    System.out.println("Torneio " + name + " criado com sucesso!");
                    break;
                case 2:
                    System.out.println("Digite o primeiro nome do jogador: ");
                    String fName = scanner.nextLine();
                    System.out.println("Digite o último nome do jogador: ");
                    String lName = scanner.nextLine();
                    System.out.println("Digite o email do jogador: ");
                    String email = scanner.nextLine();
                    Player newPlayer = new Player(fName, lName, email);
                    playersList.add(newPlayer);
                    System.out.println("Jogador " + fName + " " + lName + " cadastrado com sucesso!");
                    break;
                case 3:
                    System.out.println("--- Jogadores Cadastrados ---");
                    for (Player player : playersList) {
                        System.out.println(player.toString());
                    }
                    break;
                case 4:
                    System.out.println("Selecione o Torneio Desejado: ");
                    for (Tournament tournament : tournamentList) {
                        System.out.println("[" + tournamentList.indexOf(tournament) + "] " + tournament.toString());
                    }
                    System.out.println("Digite o número correspondente ao torneio: ");
                    int tournamentSelected = scanner.nextInt();
                    scanner.nextLine();

                    if (tournamentSelected >= 0 && tournamentSelected < tournamentList.size()) {
                        boolean tournamentMenu = true;
                        while (tournamentMenu) {
                            System.out.println(tournamentList.get(tournamentSelected).getName() + " Data: " + tournamentList.get(tournamentSelected).getDate());
                            System.out.println(" ");
                            System.out.println("""
                                    [ 1 ] Adicionar Jogador
                                    [ 2 ] Exibir Inscritos
                                    [ 3 ] Iniciar Torneio
                                    [ 4 ] Voltar ao menu
                    
                                    Digite a opção desejada:
                                    """);
                            int editTournament = scanner.nextInt();
                            scanner.nextLine();
                            if (editTournament == 1) {
                                for (Player player : playersList) {
                                    System.out.println("[" + playersList.indexOf(player) + "] " + player.toString());
                                }
                                System.out.println("Digite o número correspondente ao player que quer adicionar ao torneio: ");
                                int selectPlayer = scanner.nextInt();
                                scanner.nextLine();
                                if (selectPlayer >= 0 && selectPlayer < playersList.size()) {
                                    tournamentList.get(tournamentSelected).addPlayerInTournament(playersList.get(selectPlayer));
                                } else {
                                    System.out.println("Jogador não encontrado. Voltando ao menu do torneio.");
                                }
                            } else if (editTournament == 2) {
                                tournamentList.get(tournamentSelected).showPlayersInTournament();
                            } else if (editTournament == 3) {
                                tournamentList.get(tournamentSelected).runTournament(scanner);
                                tournamentMenu = false;
                            } else if (editTournament == 4) {
                                tournamentMenu = false;
                            }
                        }
                    } else {
                        System.out.println("Torneio não encontrado. Por favor, digite um número válido.");
                    }
                    break;
                case 0:
                    saveData(playersList, tournamentList);
                    menuStatus = false;
                    System.out.println("Dados salvos e programa finalizado.");
                    break;
            }
        }
    }

    private static void loadData(List<Player> playersList, List<Tournament> tournamentList) {
        // Carregar Jogadores
        try (BufferedReader br = new BufferedReader(new FileReader(PLAYERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    Player player = new Player(parts[0], parts[1], parts[2]);
                    player.setPontuacao(Integer.parseInt(parts[3]));
                    playersList.add(player);
                }
            }
        } catch (IOException e) {
            System.out.println("Arquivo de jogadores não encontrado ou vazio. Iniciando com dados novos.");
        }

        // Carregar Torneios (simples, sem jogadores inscritos)
        try (BufferedReader br = new BufferedReader(new FileReader(TOURNAMENTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    Tournament tournament = new Tournament(parts[0], 1, parts[1]);
                    tournamentList.add(tournament);
                }
            }
        } catch (IOException e) {
            System.out.println("Arquivo de torneios não encontrado ou vazio. Iniciando com dados novos.");
        }
    }

    private static void saveData(List<Player> playersList, List<Tournament> tournamentList) {
        // Salvar Jogadores
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(PLAYERS_FILE))) {
            for (Player player : playersList) {
                bw.write(String.format("%s,%s,%s,%d%n", player.getFirstName(), player.getLastName(), player.getEmail(), player.getPontuacao()));
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar jogadores: " + e.getMessage());
        }

        // Salvar Torneios
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(TOURNAMENTS_FILE))) {
            for (Tournament tournament : tournamentList) {
                bw.write(String.format("%s,%s%n", tournament.getName(), tournament.getFormat()));
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar torneios: " + e.getMessage());
        }
    }
}