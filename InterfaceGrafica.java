import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.TitledBorder;

//Classe responsável por criar a interface gráfica da simulação, permitindo ao usuário interagir com a grade, configurar parâmetros, controlar a simulação e visualizar informações sobre o estado atual da simulação
public class InterfaceGrafica extends JPanel {
    private Grid grid;
    private HistoricoSimulacao historico;
    private int tamanhoCelula = 30;
    private javax.swing.Timer timer;
    private int velocidadeMs = 500;
    private JLabel lblVelocidade;
    private JLabel lblNivelFakeNews;
    
    private JButton btnIniciar, btnPausar, btnVoltar, btnPasso, btnReiniciar;
    private JButton btnVelocidade100, btnVelocidade500, btnVelocidade1000, btnVelocidade2000;
    private JButton btnFakeFraca, btnFakeComum, btnFakeForte;
    private JLabel lblGeracao, lblDesinformados, lblInformados;
    private JPanel painelBotoes;
    private JPanel painelInfo;
    private JPanel painelConfig;
    private int offsetX, offsetY;
    
    //Construtor que inicializa a interface gráfica, configurando o layout, cores, tamanhos e adicionando os componentes necessários para controlar a simulação e exibir informações, além de configurar os eventos de clique para interagir com a grade e os botões de controle
    public InterfaceGrafica(Grid grid) {
        this.grid = grid;
        this.historico = new HistoricoSimulacao(200);  // AUMENTADO PARA 200 GERACOES
        
        //Configura o layout do painel principal, definindo um layout de borda para organizar os subpainéis, e configura as cores e tamanhos para criar uma interface visualmente agradável e funcional
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(1200, 850));
        
        //Inicializa o histórico com o estado inicial da grade, garantindo que a primeira geração da simulação seja salva para permitir voltar a ela posteriormente
        salvarEstadoHistorico();
        criarPainelConfig();
        criarPainelBotoes();
        criarPainelInfo();
        
        //Configura o timer para controlar a velocidade da simulação, definindo um intervalo baseado na velocidade selecionada e uma ação que avança a geração da simulação a cada tick do timer, e inicia o timer para garantir que a simulação possa ser controlada imediatamente, mesmo que a simulação ainda não tenha sido iniciada, permitindo que o usuário ajuste a velocidade antes de começar a simulação
        atualizarTimer();
        
        //Adiciona um listener de mouse para a área da grade, permitindo que o usuário clique para adicionar agentes ou limpar células, verificando se a simulação está ativa para evitar alterações durante a execução, calculando as coordenadas da célula clicada com base na posição do clique e os offsets para centralizar a grade, e abrindo um menu de seleção para escolher o estado do agente ou limpando a célula dependendo do botão do mouse clicado
        addMouseListener(new MouseAdapter() {

            //Verifica se a simulação está ativa antes de permitir interações, garantindo que o usuário não possa modificar a grade enquanto a simulação estiver em execução, o que poderia causar inconsistências ou erros na simulação
            @Override
            public void mouseClicked(MouseEvent e) {
                if (grid.simulacaoAtiva) return;
                
                int gridWidth = grid.colunas * tamanhoCelula;
                offsetX = (getWidth() - gridWidth) / 2;
                offsetY = 100;
                
                int linha = (e.getY() - offsetY) / tamanhoCelula;
                int coluna = (e.getX() - offsetX) / tamanhoCelula;
                
                if (linha >= 0 && linha < grid.linhas && 
                    coluna >= 0 && coluna < grid.colunas &&
                    e.getY() >= offsetY && e.getY() < offsetY + (grid.linhas * tamanhoCelula)) {
                    
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        abrirMenuSelecao(linha, coluna, e.getX(), e.getY());
                    } else if (SwingUtilities.isRightMouseButton(e)) {
                        grid.matriz[linha][coluna] = 0;
                        repaint();
                    }
                }
            }
        });
        
        //Adiciona os subpainéis de configuração, controle e informações ao painel principal, organizando a interface de forma clara e acessível para o usuário, permitindo fácil acesso às configurações da simulação, aos botões de controle e à visualização das informações sobre o estado atual da simulação
        add(painelConfig, BorderLayout.WEST);
        add(painelBotoes, BorderLayout.NORTH);
        add(painelInfo, BorderLayout.SOUTH);
    }
    
    //Cria o painel de configurações, adicionando botões para selecionar o nível de fake news e a velocidade da simulação, além de exibir informações sobre os parâmetros atuais de cada nível, permitindo que o usuário configure a simulação de acordo com suas preferências e entenda os efeitos de cada configuração
    private void criarPainelConfig() {
        painelConfig = new JPanel();
        painelConfig.setLayout(new BoxLayout(painelConfig, BoxLayout.Y_AXIS));
        painelConfig.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1),
            "CONFIGURACOES",
            TitledBorder.CENTER,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12)
        ));
        painelConfig.setBackground(new Color(250, 250, 250));
        painelConfig.setPreferredSize(new Dimension(220, 500));
        
        // Titulo do nivel
        JLabel lblTituloNivel = new JLabel("NIVEL DA FAKE NEWS");
        lblTituloNivel.setFont(new Font("Arial", Font.BOLD, 12));
        lblTituloNivel.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelConfig.add(Box.createVerticalStrut(10));
        painelConfig.add(lblTituloNivel);
        painelConfig.add(Box.createVerticalStrut(5));
        
        // Botao Fake News Fraca
        btnFakeFraca = new JButton("FAKE NEWS FRACA");
        btnFakeFraca.setFont(new Font("Arial", Font.BOLD, 10));
        btnFakeFraca.setBackground(new Color(200, 255, 200));
        btnFakeFraca.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnFakeFraca.setMaximumSize(new Dimension(200, 35));
        btnFakeFraca.addActionListener(e -> setNivelFakeNews(0));
        painelConfig.add(btnFakeFraca);
        painelConfig.add(Box.createVerticalStrut(5));
        
        // Botao Fake News Comum
        btnFakeComum = new JButton("FAKE NEWS COMUM");
        btnFakeComum.setFont(new Font("Arial", Font.BOLD, 10));
        btnFakeComum.setBackground(new Color(255, 220, 180));
        btnFakeComum.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnFakeComum.setMaximumSize(new Dimension(200, 35));
        btnFakeComum.addActionListener(e -> setNivelFakeNews(1));
        painelConfig.add(btnFakeComum);
        painelConfig.add(Box.createVerticalStrut(5));
        
        // Botao Fake News Forte
        btnFakeForte = new JButton("FAKE NEWS FORTE");
        btnFakeForte.setFont(new Font("Arial", Font.BOLD, 10));
        btnFakeForte.setBackground(new Color(255, 200, 200));
        btnFakeForte.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnFakeForte.setMaximumSize(new Dimension(200, 35));
        btnFakeForte.addActionListener(e -> setNivelFakeNews(2));
        painelConfig.add(btnFakeForte);
        painelConfig.add(Box.createVerticalStrut(15));
        
        // Label do nivel atual
        lblNivelFakeNews = new JLabel("ATUAL: FAKE NEWS COMUM");
        lblNivelFakeNews.setFont(new Font("Arial", Font.BOLD, 11));
        lblNivelFakeNews.setForeground(new Color(0, 100, 0));
        lblNivelFakeNews.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelConfig.add(lblNivelFakeNews);
        
        painelConfig.add(Box.createVerticalStrut(20));
        
        // Separador
        JSeparator separador = new JSeparator();
        separador.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelConfig.add(separador);
        painelConfig.add(Box.createVerticalStrut(10));
        
        // Descricao do nivel atual
        JLabel lblDescricao = new JLabel("PARÂMETROS ATUAIS:");
        lblDescricao.setFont(new Font("Arial", Font.BOLD, 10));
        lblDescricao.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelConfig.add(lblDescricao);
        
        JTextArea txtParametros = new JTextArea(9, 18);
        txtParametros.setFont(new Font("Monospaced", Font.PLAIN, 9));
        txtParametros.setEditable(false);
        txtParametros.setBackground(new Color(240, 240, 240));
        txtParametros.setAlignmentX(Component.CENTER_ALIGNMENT);
        txtParametros.setText(getParametrosTexto());
        painelConfig.add(txtParametros);
        
        painelConfig.add(Box.createVerticalStrut(20));
        
        // Separador
        JSeparator separador2 = new JSeparator();
        separador2.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelConfig.add(separador2);
        painelConfig.add(Box.createVerticalStrut(10));
        
        // Titulo da velocidade
        JLabel lblVelTitulo = new JLabel("VELOCIDADE");
        lblVelTitulo.setFont(new Font("Arial", Font.BOLD, 12));
        lblVelTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelConfig.add(lblVelTitulo);
        painelConfig.add(Box.createVerticalStrut(10));
        
        // Botao 100ms
        btnVelocidade100 = new JButton("EXTREMAMENTE RÁPIDO (100ms)");
        btnVelocidade100.setFont(new Font("Arial", Font.BOLD, 9));
        btnVelocidade100.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnVelocidade100.setMaximumSize(new Dimension(200, 30));
        btnVelocidade100.addActionListener(e -> setVelocidade(100));
        painelConfig.add(btnVelocidade100);
        painelConfig.add(Box.createVerticalStrut(5));
        
        // Botao 500ms (padrao)
        btnVelocidade500 = new JButton("PADRÃO (500ms)");
        btnVelocidade500.setFont(new Font("Arial", Font.BOLD, 9));
        btnVelocidade500.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnVelocidade500.setMaximumSize(new Dimension(200, 30));
        btnVelocidade500.addActionListener(e -> setVelocidade(500));
        painelConfig.add(btnVelocidade500);
        painelConfig.add(Box.createVerticalStrut(5));
        
        // Botao 1000ms
        btnVelocidade1000 = new JButton("LENTO (1000ms)");
        btnVelocidade1000.setFont(new Font("Arial", Font.BOLD, 9));
        btnVelocidade1000.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnVelocidade1000.setMaximumSize(new Dimension(200, 30));
        btnVelocidade1000.addActionListener(e -> setVelocidade(1000));
        painelConfig.add(btnVelocidade1000);
        painelConfig.add(Box.createVerticalStrut(5));
        
        // Botao 2000ms
        btnVelocidade2000 = new JButton("MUITO LENTO (2000ms)");
        btnVelocidade2000.setFont(new Font("Arial", Font.BOLD, 9));
        btnVelocidade2000.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnVelocidade2000.setMaximumSize(new Dimension(200, 30));
        btnVelocidade2000.addActionListener(e -> setVelocidade(2000));
        painelConfig.add(btnVelocidade2000);
        painelConfig.add(Box.createVerticalStrut(15));
        
        // Label da velocidade atual
        lblVelocidade = new JLabel("ATUAL: 500 ms");
        lblVelocidade.setFont(new Font("Arial", Font.BOLD, 11));
        lblVelocidade.setForeground(new Color(0, 100, 200));
        lblVelocidade.setAlignmentX(Component.CENTER_ALIGNMENT);
        painelConfig.add(lblVelocidade);
        
        painelConfig.add(Box.createVerticalGlue());
    }
    
    //Retorna uma string com a descrição dos parâmetros atuais de cada nível de fake news, permitindo que o usuário entenda os efeitos de cada configuração e tome decisões informadas ao escolher o nível de fake news para a simulação
    private String getParametrosTexto() {
        if (Simulador.nivelFakeNews == 0) {
            return "NÍVEL: FAKE FRACA\n" +
                   "--------------------\n" +
                   "Neutro -> Desinf: 50%\n" +
                   "Neutro -> Inform: 50%\n" +
                   "Desinf -> Inform: 20%\n" +
                   "Inform -> Desinf: 0%\n" +
                   "--------------------\n" +
                   "Fake News tem\n" +
                   "baixa influência.\n" +
                   "Informados não podem\n"+
                   "ser enganados";
        } else if (Simulador.nivelFakeNews == 1) {
            return "NÍVEL: FAKE COMUM\n" +
                   "--------------------\n" +
                   "Neutro -> Desinf: 80%\n" +
                   "Neutro -> Inform: 20%\n" +
                   "Desinf -> Inform: 20%\n" +
                   "Inform -> Desinf: 0.005%\n" +
                   "--------------------\n" +
                   "Fake news tem\n" +
                   "média influência\n" +
                   "Informados podem ser\n" +
                   "enganados (chance baixa)";
        } else {
            return "NÍVEL: FAKE FORTE\n" +
                   "--------------------\n" +
                   "Neutro -> Desinf: 80%\n" +
                   "Neutro -> Inform: 20%\n" +
                   "Desinf -> Inform: 0.005%\n" +
                   "Inform -> Desinf: 10%\n" +
                   "--------------------\n" +
                   "Fake News tem\n" +
                   "alta influência\n" +
                   "Informados podem ser\n" +
                   "enganados (chance alta)";
        }
    }
    
    //Configura a velocidade da simulação, atualizando o timer com o novo intervalo, atualizando o rótulo de velocidade para refletir a nova configuração, e ajustando o estado dos botões de velocidade para indicar qual velocidade está atualmente selecionada, além de reiniciar o timer se a simulação estiver ativa para aplicar a nova velocidade imediatamente
    private void setVelocidade(int ms) {
        velocidadeMs = ms;
        atualizarTimer();
        atualizarLabelVelocidade();
        
        btnVelocidade100.setBackground(null);
        btnVelocidade500.setBackground(null);
        btnVelocidade1000.setBackground(null);
        btnVelocidade2000.setBackground(null);
        
        if (ms == 100) {
            btnVelocidade100.setBackground(new Color(100, 200, 100));
        } else if (ms == 500) {
            btnVelocidade500.setBackground(new Color(100, 200, 100));
        } else if (ms == 1000) {
            btnVelocidade1000.setBackground(new Color(100, 200, 100));
        } else if (ms == 2000) {
            btnVelocidade2000.setBackground(new Color(100, 200, 100));
        }
        
        if (grid.simulacaoAtiva) {
            boolean estavaRodando = grid.simulacaoAtiva;
            grid.simulacaoAtiva = false;
            grid.simulacaoAtiva = estavaRodando;
            atualizarTimer();
            if (estavaRodando) timer.start();
        }
    }
    
    //Configura o nível de fake news para a simulação, atualizando os parâmetros do simulador, atualizando o rótulo do nível de fake news para refletir a nova configuração, ajustando o estado dos botões de nível de fake news para indicar qual nível está atualmente selecionado, e exibindo uma mensagem com os detalhes dos parâmetros e efeitos do novo nível de fake news para informar o usuário sobre as mudanças na simulação, além de pausar a simulação se ela estiver ativa para evitar mudanças de configuração durante a execução, garantindo que as alterações sejam aplicadas de forma consistente e que o usuário tenha a oportunidade de entender as mudanças antes de retomar a simulação
    private void setNivelFakeNews(int nivel) {
        if (grid.simulacaoAtiva) {
            pausarSimulacao();
        }
        Simulador.setNivelFakeNews(nivel);
        
        String nome = Simulador.getNivelFakeNewsNome();
        lblNivelFakeNews.setText("ATUAL: " + nome);
        
        btnFakeFraca.setBackground(new Color(200, 255, 200));
        btnFakeComum.setBackground(new Color(255, 220, 180));
        btnFakeForte.setBackground(new Color(255, 200, 200));
        
        if (nivel == 0) {
            btnFakeFraca.setBackground(new Color(100, 200, 100));
        } else if (nivel == 1) {
            btnFakeComum.setBackground(new Color(100, 200, 100));
        } else {
            btnFakeForte.setBackground(new Color(100, 200, 100));
        }
        
        // Atualizar descricao dos parametros
        Component[] components = painelConfig.getComponents();
        for (Component comp : components) {
            if (comp instanceof JTextArea) {
                ((JTextArea) comp).setText(getParametrosTexto());
                break;
            }
        }
        
        // Exibir mensagem com detalhes dos parametros e efeitos do novo nivel de fake news para informar o usuario sobre as mudancas na simulacao, alem de pausar a simulacao se ela estiver ativa para evitar mudancas de configuracao durante a execucao, garantindo que as alteracoes sejam aplicadas de forma consistente e que o usuario tenha a oportunidade de entender as mudancas antes de retomar a simulacao
        String mensagem;
        if (nivel == 0) {
            mensagem = "Nível: FAKE NEWS FRACA\n\n" +
                       "Parametros:\n" +
                       "- Neutro -> Desinformado: 50%\n" +
                       "- Neutro -> Informado: 50%\n" +
                       "- Desinformado -> Informado: 20%\n" +
                       "- Informado -> Desinformado: 0%\n\n" +
                       "Efeito: Informados são IMUNES e\n" +
                       "a fake news é escrachada. Difícil\n" +
                       "de acreditar.";
        } else if (nivel == 1) {
            mensagem = "Nível: FAKE NEWS COMUM\n\n" +
                       "Parametros:\n" +
                       "- Neutro -> Desinformado: 80%\n" +
                       "- Neutro -> Informado: 20%\n" +
                       "- Desinformado -> Informado: 20%\n" +
                       "- Informado -> Desinformado: 0.005%\n\n" +
                       "Efeito: Fake news tem média\n" +
                       "influência sobre neutros.\n" +
                       "Informados raramente são\n" +
                       "enganados.";
        } else {
            mensagem = "Nível: FAKE NEWS FORTE\n\n" +
                       "Parametros:\n" +
                       "- Neutro -> Desinformado: 80%\n" +
                       "- Neutro -> Informado: 20%\n" +
                       "- Desinformado -> Informado: 0.005%\n" +
                       "- Informado -> Desinformado: 10%\n\n" +
                       "Efeito: Fake news difícil de\n" +
                       "identificar. Desinformados\n" +
                       "dificilmente se informam.\n" +
                       "Informados podem ser enganados.";
        }
        
        JOptionPane.showMessageDialog(this, mensagem, "Configuração Alterada", JOptionPane.INFORMATION_MESSAGE);
    }
    
    //Atualiza o timer com o novo intervalo de tempo, garantindo que a simulação seja executada na velocidade selecionada, e reinicia o timer se a simulação estiver ativa para aplicar a nova velocidade imediatamente, permitindo que o usuário ajuste a velocidade da simulação em tempo real sem precisar reiniciar a simulação
    private void atualizarTimer() {
        if (timer != null && timer.isRunning()) {
            boolean estavaRodando = grid.simulacaoAtiva;
            timer.stop();
            timer = new javax.swing.Timer(velocidadeMs, e -> {
                if (grid.simulacaoAtiva) {
                    avancarGeracao();
                }
            });
            if (estavaRodando) {
                timer.start();
            }
        } else {
            timer = new javax.swing.Timer(velocidadeMs, e -> {
                if (grid.simulacaoAtiva) {
                    avancarGeracao();
                }
            });
        }
    }
    
    //Atualiza o rótulo de velocidade para refletir a nova configuração, exibindo o tempo em milissegundos ou segundos dependendo do valor, para fornecer feedback visual ao usuário sobre a velocidade atual da simulação, e garantir que o usuário tenha uma compreensão clara da velocidade selecionada, especialmente para valores mais altos que são mais intuitivamente compreendidos em segundos
    private void atualizarLabelVelocidade() {
        String texto;
        if (velocidadeMs >= 1000) {
            texto = String.format("ATUAL: %.1f s", velocidadeMs / 1000.0);
        } else {
            texto = String.format("ATUAL: %d ms", velocidadeMs);
        }
        lblVelocidade.setText(texto);
    }
    
    //Cria o painel de botões de controle, adicionando botões para avançar e voltar gerações, iniciar, pausar e reiniciar a simulação, configurando os estilos e eventos de clique para cada botão, permitindo que o usuário controle a execução da simulação de forma intuitiva e eficiente, com acesso fácil aos controles principais para manipular a simulação conforme desejado
    private void criarPainelBotoes() {
        painelBotoes = new JPanel();
        painelBotoes.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 12));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painelBotoes.setBackground(new Color(240, 240, 240));
        
        btnVoltar = new JButton("VOLTAR");
        btnVoltar.setFont(new Font("Arial", Font.BOLD, 12));
        btnVoltar.setPreferredSize(new Dimension(100, 40));
        btnVoltar.addActionListener(e -> voltarGeracao());
        
        btnPasso = new JButton("AVANCAR");
        btnPasso.setFont(new Font("Arial", Font.BOLD, 12));
        btnPasso.setPreferredSize(new Dimension(100, 40));
        btnPasso.addActionListener(e -> avancarGeracao());
        
        btnIniciar = new JButton("INICIAR");
        btnIniciar.setBackground(new Color(100, 200, 100));
        btnIniciar.setFont(new Font("Arial", Font.BOLD, 12));
        btnIniciar.setPreferredSize(new Dimension(100, 40));
        btnIniciar.addActionListener(e -> iniciarSimulacao());
        
        btnPausar = new JButton("PAUSAR");
        btnPausar.setBackground(new Color(255, 200, 100));
        btnPausar.setFont(new Font("Arial", Font.BOLD, 12));
        btnPausar.setPreferredSize(new Dimension(100, 40));
        btnPausar.addActionListener(e -> pausarSimulacao());
        btnPausar.setEnabled(false);
        
        btnReiniciar = new JButton("REINICIAR");
        btnReiniciar.setFont(new Font("Arial", Font.BOLD, 12));
        btnReiniciar.setPreferredSize(new Dimension(100, 40));
        btnReiniciar.addActionListener(e -> reiniciarSimulacao());
        
        painelBotoes.add(btnVoltar);
        painelBotoes.add(btnPasso);
        painelBotoes.add(btnIniciar);
        painelBotoes.add(btnPausar);
        painelBotoes.add(btnReiniciar);
    }
    
    //Cria o painel de informações, adicionando rótulos para exibir a geração atual, o número de desinformados e informados, configurando os estilos e layout para criar uma seção clara e informativa na interface, permitindo que o usuário acompanhe facilmente o progresso da simulação e o estado atual da população em termos de desinformação e informação, e atualizando as informações sempre que a simulação avança ou volta para garantir que os dados exibidos estejam sempre precisos e atualizados, proporcionando uma experiência de usuário informativa e envolvente
    private void criarPainelInfo() {
        painelInfo = new JPanel();
        painelInfo.setLayout(new GridLayout(1, 3, 20, 10));
        painelInfo.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        painelInfo.setBackground(new Color(50, 50, 50));
        
        lblGeracao = new JLabel("GERAÇÕES: 0", SwingConstants.CENTER);
        lblGeracao.setFont(new Font("Arial", Font.BOLD, 16));
        lblGeracao.setForeground(Color.WHITE);
        
        lblDesinformados = new JLabel("DESINFORMADOS: 0", SwingConstants.CENTER);
        lblDesinformados.setFont(new Font("Arial", Font.BOLD, 14));
        lblDesinformados.setForeground(new Color(255, 80, 80));
        
        lblInformados = new JLabel("INFORMADOS: 0", SwingConstants.CENTER);
        lblInformados.setFont(new Font("Arial", Font.BOLD, 14));
        lblInformados.setForeground(new Color(100, 255, 100));
        
        painelInfo.add(lblGeracao);
        painelInfo.add(lblDesinformados);
        painelInfo.add(lblInformados);
        
        atualizarInfo();
    }
    
    //Abre um menu de seleção para escolher o estado do agente ou limpar a célula, dependendo do botão do mouse clicado, permitindo que o usuário interaja diretamente com a grade para configurar os agentes de forma rápida e intuitiva, e garantindo que as alterações sejam refletidas imediatamente na interface gráfica para fornecer feedback visual ao usuário sobre as mudanças feitas, além de verificar se a simulação está ativa para evitar alterações durante a execução, garantindo que as modificações sejam feitas de forma consistente e que o usuário tenha controle total sobre a configuração da grade antes de iniciar a simulação
    private void abrirMenuSelecao(int linha, int coluna, int x, int y) {
        String[] opcoes = {
            "NEUTRO (0) - Sem contato",
            "DESINFORMADO (1) - Acreditou na fake news",
            "INFORMADO (2) - Sabe a verdade"
        };
        
        int[] estados = {0, 1, 2};
        
        JPopupMenu menu = new JPopupMenu();
        menu.setFont(new Font("Arial", Font.PLAIN, 12));
        
        for (int i = 0; i < opcoes.length; i++) {
            final int estado = estados[i];
            JMenuItem item = new JMenuItem(opcoes[i]);
            item.setFont(new Font("Arial", Font.PLAIN, 12));
            item.addActionListener(e -> {
                grid.matriz[linha][coluna] = estado;
                repaint();
            });
            menu.add(item);
        }
        menu.show(this, x, y);
    }
    
    //Avança a geração da simulação, atualizando o estado da grade com base nas regras definidas no simulador, salvando o estado atual no histórico para permitir voltar posteriormente, atualizando as informações exibidas na interface gráfica para refletir o novo estado da simulação, e repintando a interface para mostrar as mudanças visuais na grade, além de atualizar os botões de controle para garantir que eles estejam no estado correto após avançar a geração, proporcionando uma experiência de usuário fluida e informativa ao acompanhar o progresso da simulação, e garantindo que o usuário tenha acesso a informações precisas e atualizadas sobre o estado da simulação a cada passo, permitindo que ele tome decisões informadas sobre como interagir com a simulação conforme ela avança
    private void avancarGeracao() {
        salvarEstadoHistorico();
        Simulador.atualizar(grid);
        atualizarInfo();
        repaint();
        atualizarBotoes();
    }
    
    //Volta para a geração anterior da simulação, recuperando o estado anterior do histórico, atualizando a grade com esse estado, atualizando as informações exibidas na interface gráfica para refletir o estado recuperado, e repintando a interface para mostrar as mudanças visuais na grade, além de atualizar os botões de controle para garantir que eles estejam no estado correto após voltar a geração, proporcionando uma experiência de usuário fluida e informativa ao acompanhar o progresso da simulação, e garantindo que o usuário tenha acesso a informações precisas e atualizadas sobre o estado da simulação a cada passo, permitindo que ele tome decisões informadas sobre como interagir com a simulação conforme ela avança ou retrocede
    private void voltarGeracao() {
        int[][] estadoAnterior = historico.voltar();
        if (estadoAnterior != null) {
            grid.matriz = estadoAnterior;
            atualizarInfo();
            repaint();
            atualizarBotoes();
        }
    }
    
    //Salva o estado atual da grade no histórico, permitindo que o usuário volte para esse estado posteriormente, garantindo que cada geração da simulação seja registrada no histórico para fornecer uma funcionalidade de retrocesso completa e consistente, e permitindo que o usuário tenha controle total sobre a navegação pelas gerações da simulação, podendo avançar e retroceder conforme desejado para explorar diferentes cenários e resultados da simulação, além de garantir que o histórico seja gerenciado de forma eficiente para evitar problemas de desempenho ou consumo excessivo de memória, especialmente considerando que o número de gerações pode ser alto dependendo das interações do usuário e da duração da simulação
    private void salvarEstadoHistorico() {
        historico.adicionarEstado(grid.matriz);
    }
    
    //Inicia a simulação, ativando o timer para avançar as gerações automaticamente, e atualizando o estado dos botões de controle para refletir que a simulação está em execução, garantindo que o usuário tenha uma experiência de controle intuitiva e consistente ao iniciar a simulação, e permitindo que ele ajuste as configurações ou pause a simulação conforme necessário durante a execução, proporcionando uma experiência de usuário fluida e envolvente ao acompanhar o progresso da simulação em tempo real, e garantindo que o usuário tenha acesso a informações precisas e atualizadas sobre o estado da simulação a cada passo, permitindo que ele tome decisões informadas sobre como interagir com a simulação conforme ela avança
    private void iniciarSimulacao() {
        grid.simulacaoAtiva = true;
        timer.start();
        btnIniciar.setEnabled(false);
        btnPausar.setEnabled(true);
        btnPasso.setEnabled(false);
        btnVoltar.setEnabled(false);
    }
    
    //Pausa a simulação, parando o timer para interromper o avanço automático das gerações, e atualizando o estado dos botões de controle para refletir que a simulação está pausada, permitindo que o usuário retome a simulação ou avance manualmente as gerações conforme desejado, proporcionando uma experiência de usuário flexível e controlada ao acompanhar o progresso da simulação, e garantindo que o usuário tenha acesso a informações precisas e atualizadas sobre o estado da simulação a cada passo, permitindo que ele tome decisões informadas sobre como interagir com a simulação conforme ela avança ou é pausada, além de garantir que a funcionalidade de pausa seja implementada de forma eficiente para evitar problemas de desempenho ou inconsistências na simulação, especialmente considerando que o usuário pode pausar e retomar a simulação várias vezes durante a execução
    private void pausarSimulacao() {
        grid.simulacaoAtiva = false;
        timer.stop();
        btnIniciar.setEnabled(true);
        btnPausar.setEnabled(false);
        btnPasso.setEnabled(true);
        btnVoltar.setEnabled(historico.podeVoltar());
    }
    
    //Reinicia a simulação, pausando-a se estiver ativa, reinicializando a grade para o estado inicial, limpando o histórico para remover todas as gerações anteriores, salvando o estado inicial no histórico para permitir voltar a ele posteriormente, atualizando as informações exibidas na interface gráfica para refletir o estado reiniciado da simulação, repintando a interface para mostrar as mudanças visuais na grade, e atualizando os botões de controle para garantir que eles estejam no estado correto após reiniciar a simulação, proporcionando uma experiência de usuário fluida e informativa ao acompanhar o progresso da simulação, e garantindo que o usuário tenha acesso a informações precisas e atualizadas sobre o estado da simulação a cada passo, permitindo que ele tome decisões informadas sobre como interagir com a simulação conforme ela avança ou é reiniciada, além de garantir que a funcionalidade de reinício seja implementada de forma eficiente para evitar problemas de desempenho ou inconsistências na simulação, especialmente considerando que o usuário pode reiniciar a simulação várias vezes durante a execução
    private void reiniciarSimulacao() {
        pausarSimulacao();
        grid.inicializar();
        historico.limpar();
        salvarEstadoHistorico();
        atualizarInfo();
        repaint();
        atualizarBotoes();
    }
    
    //Atualiza as informações exibidas na interface gráfica, contando o número de desinformados e informados na grade, e atualizando os rótulos correspondentes para refletir esses valores, além de atualizar o rótulo da geração atual para mostrar a geração em que a simulação se encontra, garantindo que o usuário tenha acesso a informações precisas e atualizadas sobre o estado da simulação a cada passo, permitindo que ele tome decisões informadas sobre como interagir com a simulação conforme ela avança ou é pausada, proporcionando uma experiência de usuário fluida e informativa ao acompanhar o progresso da simulação, e garantindo que as informações sejam apresentadas de forma clara e acessível para facilitar a compreensão do usuário sobre o estado atual da simulação, especialmente em relação à quantidade de desinformados e informados, que são métricas-chave para entender o impacto da propagação da fake news na população simulada
    private void atualizarInfo() {
        int desinformados = grid.contarEstado(1);
        int informados = grid.contarEstado(2);
        
        lblGeracao.setText("GERAÇÕES: " + historico.getGeracaoAtual());
        lblDesinformados.setText("DESINFORMADOS: " + desinformados);
        lblInformados.setText("INFORMADOS: " + informados);
    }
    
    //Atualiza o estado dos botões de controle com base no estado atual da simulação e do histórico, garantindo que os botões estejam habilitados ou desabilitados de forma apropriada para refletir as ações que o usuário pode realizar em cada momento, proporcionando uma experiência de usuário intuitiva e consistente ao interagir com a simulação, e garantindo que o usuário tenha acesso a controles claros e funcionais para manipular a simulação conforme desejado, especialmente considerando as ações de avançar, voltar, iniciar, pausar e reiniciar a simulação, que são fundamentais para a navegação pelas gerações da simulação e para o controle da execução da mesma, além de garantir que a atualização dos botões seja feita de forma eficiente para evitar problemas de desempenho ou inconsistências na interface, especialmente considerando que o estado da simulação pode mudar rapidamente dependendo das interações do usuário e do avanço automático das gerações quando a simulação está ativa
    private void atualizarBotoes() {
        btnVoltar.setEnabled(historico.podeVoltar() && !grid.simulacaoAtiva);
    }
    
    //Sobrescreve o método paintComponent para desenhar a grade da simulação, utilizando cores diferentes para representar os estados neutro, desinformado e informado, e adicionando uma legenda ao lado da grade para explicar o significado de cada cor, além de configurar o layout e as dimensões da grade para garantir que ela seja exibida de forma clara e visualmente agradável na interface gráfica, proporcionando uma experiência de usuário envolvente e informativa ao acompanhar a propagação da fake news na população simulada, e garantindo que as informações visuais sejam apresentadas de forma clara e acessível para facilitar a compreensão do usuário sobre o estado atual da simulação, especialmente em relação à distribuição dos estados neutro, desinformado e informado na grade, que são fundamentais para entender o impacto da propagação da fake news na população simulada, além de garantir que a renderização da grade seja feita de forma eficiente para evitar problemas de desempenho ou inconsistências na interface, especialmente considerando que a grade pode ser atualizada frequentemente durante a execução da simulação, seja por avanços automáticos das gerações ou por interações do usuário para configurarr os agentes diretamente na grade
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        int gridWidth = grid.colunas * tamanhoCelula;
        offsetX = (getWidth() - gridWidth) / 2;
        offsetY = 100;
        
        g.setColor(new Color(240, 240, 240));
        g.fillRect(offsetX - 5, offsetY - 5, gridWidth + 10, (grid.linhas * tamanhoCelula) + 10);
        
        for (int i = 0; i < grid.linhas; i++) {
            for (int j = 0; j < grid.colunas; j++) {
                int estado = grid.matriz[i][j];
                int x = offsetX + j * tamanhoCelula;
                int y = offsetY + i * tamanhoCelula;
                
                if (estado == 0) {
                    g.setColor(Color.WHITE);
                } else if (estado == 1) {
                    g.setColor(new Color(220, 50, 50));
                } else {
                    g.setColor(new Color(100, 220, 100));
                }
                
                g.fillRect(x, y, tamanhoCelula, tamanhoCelula);
                g.setColor(new Color(180, 180, 180));
                g.drawRect(x, y, tamanhoCelula, tamanhoCelula);
            }
        }
        
        desenharLegenda(g, offsetX + gridWidth + 20, offsetY);
    }
    
    //Desenha a legenda ao lado da grade para explicar o significado de cada cor, utilizando retângulos coloridos e texto para representar os estados neutro, desinformado e informado, além de incluir uma seção de controles para informar o usuário sobre as ações disponíveis na interface gráfica, proporcionando uma experiência de usuário informativa e envolvente ao acompanhar a propagação da fake news na população simulada, e garantindo que as informações visuais sejam apresentadas de forma clara e acessível para facilitar a compreensão do usuário sobre o estado atual da simulação, especialmente em relação à distribuição dos estados neutro, desinformado e informado na grade, que são fundamentais para entender o impacto da propagação da fake news na população simulada, além de garantir que a renderização da legenda seja feita de forma eficiente para evitar problemas de desempenho ou inconsistências na interface, especialmente considerando que a legenda pode ser atualizada frequentemente durante a execução da simulação, seja por avanços automáticos das gerações ou por interações do usuário para configurarr os agentes diretamente na grade e que o usuário pode precisar consultar a legenda para entender o significado das cores e os controles disponíveis na interface gráfica
    private void desenharLegenda(Graphics g, int x, int y) {
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("LEGENDA", x, y);
        
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        
        String[][] legendas = {
            {"NEUTRO (0)", "Sem contato com a notícia"},
            {"DESINFORMADO (1)", "Acreditou na fake news"},
            {"INFORMADO (2)", "Sabe a verdade"}
        };
        
        int yOffset = y + 35;
        for (int i = 0; i < legendas.length; i++) {
            if (i == 0) {
                g.setColor(Color.WHITE);
            } else if (i == 1) {
                g.setColor(new Color(220, 50, 50));
            } else {
                g.setColor(new Color(100, 220, 100));
            }
            g.fillRect(x, yOffset, 20, 20);
            g.setColor(Color.BLACK);
            g.drawRect(x, yOffset, 20, 20);
            
            g.setFont(new Font("Arial", Font.BOLD, 12));
            g.drawString(legendas[i][0], x + 28, yOffset + 16);
            g.setFont(new Font("Arial", Font.PLAIN, 10));
            g.drawString(legendas[i][1], x + 28, yOffset + 32);
            
            yOffset += 50;
        }
        
        yOffset += 20;
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("CONTROLES", x, yOffset);
        g.setFont(new Font("Arial", Font.PLAIN, 10));
        yOffset += 25;
        g.drawString("Clique ESQUERDO -> adicionar agente", x, yOffset);
        yOffset += 18;
        g.drawString("Clique DIREITO -> limpar celula", x, yOffset);
        yOffset += 18;
        g.drawString("VOLTAR -> retroceder 1 geração", x, yOffset);
        yOffset += 18;
        g.drawString("AVANCAR -> avancar 1 geração", x, yOffset);
        yOffset += 18;
        g.drawString("Níveis de Fake News -> configurar", x, yOffset);
        yOffset += 18;
        g.drawString("Velocidade -> escolher tempo", x, yOffset);
    }
}