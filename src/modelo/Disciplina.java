package modelo;

public class Disciplina {
    private int codigo;
    private String nome;
    private int cargaHoraria;
    private int vagas;
    private int vagasDisponiveis;
    private Curso curso;
    private Professor professor;
    private Sala sala;

    public Disciplina(int codigo, String nome, int cargaHoraria, int vagas) {
        this.codigo = codigo;
        this.nome = nome;
        setCargaHoraria(cargaHoraria);
        setVagas(vagas);
        this.vagasDisponiveis = vagas;
    }

    public boolean atribuirProfessor(Professor professor) {
        if (this.professor != null) {
            return false;
        }
        this.professor = professor;
        return true;
    }

    public void atribuirSala(Sala sala) {
        this.sala = sala;
    }

    public Professor getProfessor() {
        return professor;
    }

    public void setProfessor(Professor professor) {
        this.professor = professor;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public Curso getCurso() {
        return curso;
    }

    public void setCurso(Curso curso) {
        this.curso = curso;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(int cargaHoraria) {
        if (cargaHoraria <= 0) {
            throw new IllegalArgumentException("A carga horária deve ser maior que zero.");
        }
        this.cargaHoraria = cargaHoraria;
    }

    public int getVagas() {
        return vagas;
    }

    public void setVagas(int vagas) {
        if (vagas <= 0) {
            throw new IllegalArgumentException("O número de vagas deve ser maior que zero.");
        }
        this.vagas = vagas;
    }

    public int getVagasDisponiveis() {
        return vagasDisponiveis;
    }

    public void setVagasDisponiveis(int vagasDisponiveis) {
        if (vagasDisponiveis < 0) {
            throw new IllegalArgumentException("As vagas disponíveis não podem ser negativas.");
        }
        this.vagasDisponiveis = vagasDisponiveis;
    }
}