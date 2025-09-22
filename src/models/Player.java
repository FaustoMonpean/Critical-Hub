package models;

public class Player implements Comparable<Player> {
    private final String firstName;
    private final String lastName;
    private String email;
    private int pontuacao;

    public Player(String fName, String lName, String email){
        this.firstName = fName;
        this.lastName = lName;
        this.email = email;
        this.pontuacao = 0;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public void setPontuacao(int pontuacao) {
        this.pontuacao = pontuacao;
    }

    @Override
    public String toString() {
        return "Nome: " + firstName + " " + lastName + " | Pontuação: " + pontuacao;
    }

    @Override
    public int compareTo(Player outroJogador) {
        return Integer.compare(outroJogador.getPontuacao(), this.pontuacao);
    }
}