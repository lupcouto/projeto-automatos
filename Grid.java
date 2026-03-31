//classe Grid representa a grade usada para simulações
public class Grid {
    int linhas;
    int colunas;
    int[][] matriz;
    boolean simulacaoAtiva = false;

    //construtor que inicializa a grade com o número de linhas e colunas especificado
    public Grid(int linhas, int colunas) {
        this.linhas = linhas;
        this.colunas = colunas;
        matriz = new int[linhas][colunas];
    }

    //inicializa a matriz com zeros, representando um estado inicial vazio
    public void inicializar() { 
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                matriz[i][j] = 0;
            }
        }
    }
    
    //alterna o estado da simulação entre ativa e inativa
    public void alternarSimulacao() { 
        simulacaoAtiva = !simulacaoAtiva;
    }
    
    //reinicia a simulação, limpando a matriz e definindo a simulação como inativa
    public void reiniciar() {
        inicializar();
        simulacaoAtiva = false;
    }
    
    //adiciona um estado específico em uma posição da matriz, se as coordenadas forem válidas
    public void adicionarEstado(int x, int y, int estado) {
        if (x >= 0 && x < linhas && y >= 0 && y < colunas) {
            matriz[x][y] = estado;
        }
    }
    
    //conta quantas células na matriz estão em um estado específico, retornando o total
    public int contarEstado(int estado) {
        int count = 0;
        for (int i = 0; i < linhas; i++) {
            for (int j = 0; j < colunas; j++) {
                if (matriz[i][j] == estado) count++;
            }
        }
        return count;
    }
}