import java.awt.*;
import javax.swing.*;

//Classe principal que inicia a aplicação, configurando o tema visual, criando a grade de simulação, a interface gráfica e exibindo as instruções para o usuário
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Erro ao configurar tema: " + e.getMessage());
        }
        
        //Cria uma grade de simulação com 20 linhas e 20 colunas, inicializa a matriz e configura a interface gráfica para exibir a simulação
        Grid grid = new Grid(20, 20);
        grid.inicializar();
        
        //Cria uma instância da interface gráfica, passando a grade como parâmetro para que a interface possa interagir com a simulação
        InterfaceGrafica painel = new InterfaceGrafica(grid);
        
        //Configura a janela principal da aplicação, definindo o título, adicionando o painel da interface gráfica, ajustando o tamanho e comportamento da janela, e centralizando-a na tela
        JFrame frame = new JFrame("Simulacao de Propagacao de Fake News");
        frame.add(painel);
        frame.setSize(1400, 900);
        frame.setMinimumSize(new Dimension(1200, 800));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        
        System.out.println("========================================");
        System.out.println("SIMULACAO DE FAKE NEWS");
        System.out.println("========================================");
        System.out.println("ESTADOS:");
        System.out.println("   - NEUTRO (0) - Sem contato");
        System.out.println("   - DESINFORMADO (1) - Acreditou na fake news");
        System.out.println("   - INFORMADO (2) - Sabe a verdade");
        System.out.println("========================================");
        System.out.println("NIVEIS DE FAKE NEWS:");
        System.out.println("   - FAKE NEWS FRACA: facil de identificar");
        System.out.println("   - FAKE NEWS COMUM: padrao");
        System.out.println("   - FAKE NEWS FORTE: dificil de identificar");
        System.out.println("========================================");
        System.out.println("PARAMETROS POR NIVEL:");
        System.out.println("   FRACA:   N->D:50% | N->I:50% | D->I:20% | I->D:0%");
        System.out.println("   COMUM:   N->D:80% | N->I:20% | D->I:20% | I->D:0.5%");
        System.out.println("   FORTE:   N->D:80% | N->I:20% | D->I:0.5% | I->D:10%");
        System.out.println("========================================");
        System.out.println("INSTRUCOES:");
        System.out.println("   - Clique ESQUERDO -> adicionar agente");
        System.out.println("   - Clique DIREITO -> limpar celula");
        System.out.println("========================================");
    }
}