package modelo;

public class Sala {
    private int id;
    private char bloco;
    private int numero;
    private int capacidade;

    public Sala(char bloco, int numero, int capacidade) {
        this(0, bloco, numero, capacidade);
    }

    public Sala(int id, char bloco, int numero, int capacidade) {
        this.id = id;
        setBloco(bloco);
        setNumero(numero);
        setCapacidade(capacidade);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public char getBloco() {
        return bloco;
    }

    public void setBloco(char bloco) {
        if (!Character.isLetter(bloco)) {
            throw new IllegalArgumentException("O bloco deve ser uma letra.");
        }
        this.bloco = Character.toUpperCase(bloco);
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        if (numero <= 0) {
            throw new IllegalArgumentException("O número da sala deve ser maior que zero.");
        }
        this.numero = numero;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(int capacidade) {
        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade da sala deve ser maior que zero.");
        }
        this.capacidade = capacidade;
    }
}
