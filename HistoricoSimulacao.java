import java.util.ArrayList;

//Classe para gerenciar o histórico de estados da simulação, permitindo voltar a estados anteriores e limitar o número de estados armazenados
public class HistoricoSimulacao {
    private ArrayList<int[][]> historico;
    private int indiceAtual;
    private int capacidadeMaxima;
    
    //Construtor que inicializa o histórico com uma capacidade máxima definida, criando uma lista para armazenar os estados e definindo o índice atual
    public HistoricoSimulacao(int capacidadeMaxima) {
        this.historico = new ArrayList<>();
        this.indiceAtual = -1;
        this.capacidadeMaxima = capacidadeMaxima;
    }
    
    //Adiciona um novo estado ao histórico, removendo estados futuros se estiver voltando e depois avançar, fazendo uma cópia profunda do estado para evitar alterações futuras, e limitando o tamanho do histórico para a capacidade máxima definida
    public void adicionarEstado(int[][] estado) {
        // Remove estados futuros se estiver voltando e depois avançar
        while (historico.size() > indiceAtual + 1) {
            historico.remove(historico.size() - 1);
        }
        
        // Faz uma copia profunda do estado
        int[][] copia = copiarEstado(estado);
        
        historico.add(copia);
        indiceAtual++;
        
        // Limita o tamanho do historico - AUMENTADO PARA 200
        while (historico.size() > capacidadeMaxima) {
            historico.remove(0);
            indiceAtual--;
        }
    }
    
    //Permite voltar ao estado anterior no histórico, retornando uma cópia do estado atual, ou null se não for possível voltar
    public int[][] voltar() {
        if (indiceAtual > 0) {
            indiceAtual--;
            return copiarEstado(historico.get(indiceAtual));
        }
        return null;
    }
    
    //Verifica se é possível voltar a um estado anterior, retornando true se o índice atual for maior que zero
    public boolean podeVoltar() {
        return indiceAtual > 0;
    }
    
    //Permite avançar para o próximo estado no histórico, retornando uma cópia do estado atual, ou null se não for possível avançar
    public int getGeracaoAtual() {
        return indiceAtual;
    }
    
    //Cria uma cópia de uma matriz de estado. Evita que alterações externas modifiquem o histórico salvo
    private int[][] copiarEstado(int[][] original) {
        if (original == null) return null;
        int[][] copia = new int[original.length][original[0].length];
        for (int i = 0; i < original.length; i++) {
            System.arraycopy(original[i], 0, copia[i], 0, original[i].length);
        }
        return copia;
    }
    
    //Limpa todo o histórico, removendo todos os estados armazenados e resetando o índice atual
    public void limpar() {
        historico.clear();
        indiceAtual = -1;
    }
    
    //Retorna o número de estados atualmente armazenados no histórico, permitindo verificar quantos estados estão disponíveis para voltar ou avançar
    public int getTamanho() {
        return historico.size();
    }
}