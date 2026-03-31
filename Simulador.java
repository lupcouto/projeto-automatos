//Classe responsável por definir as regras de propagação das fake news na simulação, com diferentes níveis de dificuldade e parâmetros ajustáveis para influenciar o comportamento dos agentes neutros, desinformados e informados
public class Simulador {
    
    // ========== NIVEIS DE FAKE NEWS ==========
    // 0 = Fake News Fraca (facil de identificar)
    // 1 = Fake News Comum (padrao)
    // 2 = Fake News Forte (dificil de identificar)
    public static int nivelFakeNews = 1;
    
    // ========== PARAMETROS POR NIVEL ==========
    
    // ---------- NIVEL 0: FAKE NEWS FRACA ----------
    // Facil de identificar - chance equilibrada, informado e imune
    private static final double NEUTRO_PARA_DESINFORMADO_N0 = 0.50;      // 50% vira desinformado
    private static final double NEUTRO_PARA_INFORMADO_N0 = 0.50;         // 50% vira informado
    private static final double DESINFORMADO_VIRA_INFORMADO_N0 = 0.20;   // 20% e curado
    private static final double INFORMADO_VIRA_DESINFORMADO_N0 = 0.00;   // 0% impossivel ser enganado
    
    // ---------- NIVEL 1: FAKE NEWS COMUM ----------
    // Dificuldade media
    private static final double NEUTRO_PARA_DESINFORMADO_N1 = 0.80;      // 80% vira desinformado
    private static final double NEUTRO_PARA_INFORMADO_N1 = 0.20;         // 20% vira informado
    private static final double DESINFORMADO_VIRA_INFORMADO_N1 = 0.20;   // 20% e curado
    private static final double INFORMADO_VIRA_DESINFORMADO_N1 = 0.005;  // 0.5% pode ser enganado
    
    // ---------- NIVEL 2: FAKE NEWS FORTE ----------
    // Dificil de identificar - baixa chance de se informar, alta chance de ser enganado
    private static final double NEUTRO_PARA_DESINFORMADO_N2 = 0.80;      // 80% vira desinformado
    private static final double NEUTRO_PARA_INFORMADO_N2 = 0.20;         // 20% vira informado
    private static final double DESINFORMADO_VIRA_INFORMADO_N2 = 0.005;  // 0.5% e curado
    private static final double INFORMADO_VIRA_DESINFORMADO_N2 = 0.10;   // 10% pode ser enganado
    
    // ========== PARAMETROS COMUNS ==========
    // Eficacia de influencia dos agentes
    private static final double EFICACIA_DESINFORMADO = 0.80;    // Desinformado influencia neutro com 80%
    private static final double EFICACIA_INFORMADO = 0.80;       // Informado influencia desinformado com 80%
    
    // ========== METODOS PARA AJUSTAR NIVEL ==========
    
    //Permite ajustar o nível de fake news, garantindo que o valor esteja entre 0 e 2, onde cada nível representa uma dificuldade diferente na identificação das fake news
    public static void setNivelFakeNews(int nivel) {
        nivelFakeNews = Math.max(0, Math.min(2, nivel));
    }
    
    //Retorna o nível atual de fake news, permitindo que outras partes do código verifiquem qual é o nível configurado para ajustar o comportamento da simulação de acordo com a dificuldade escolhida
    public static int getNivelFakeNews() {
        return nivelFakeNews;
    }
    
    //Retorna o nome do nível atual de fake news, facilitando a exibição de informações para o usuário sobre qual nível está ativo na simulação
    public static String getNivelFakeNewsNome() {
        if (nivelFakeNews == 0) {
            return "FAKE NEWS FRACA";
        } else if (nivelFakeNews == 1) {
            return "FAKE NEWS COMUM";
        } else {
            return "FAKE NEWS FORTE";
        }
    }
    
    // ========== PARAMETROS ATUAIS (baseado no nivel) ==========
    
    //Retorna a probabilidade de um agente neutro se tornar desinformado, baseada no nível atual de fake news, permitindo que a simulação ajuste a taxa de conversão de neutros para desinformados de acordo com a dificuldade escolhida
    private static double getNeutroParaDesinformado() {
        if (nivelFakeNews == 0) {
            return NEUTRO_PARA_DESINFORMADO_N0;
        } else if (nivelFakeNews == 1) {
            return NEUTRO_PARA_DESINFORMADO_N1;
        } else {
            return NEUTRO_PARA_DESINFORMADO_N2;
        }
    }
    
    //Retorna a probabilidade de um agente neutro se tornar informado, baseada no nível atual de fake news, permitindo que a simulação ajuste a taxa de conversão de neutros para informados de acordo com a dificuldade escolhida
    private static double getNeutroParaInformado() {
        if (nivelFakeNews == 0) {
            return NEUTRO_PARA_INFORMADO_N0;
        } else if (nivelFakeNews == 1) {
            return NEUTRO_PARA_INFORMADO_N1;
        } else {
            return NEUTRO_PARA_INFORMADO_N2;
        }
    }
    
    //Retorna a probabilidade de um agente desinformado se tornar informado, baseada no nível atual de fake news, permitindo que a simulação ajuste a taxa de cura de desinformados para informados de acordo com a dificuldade escolhida
    private static double getDesinformadoViraInformado() {
        if (nivelFakeNews == 0) {
            return DESINFORMADO_VIRA_INFORMADO_N0;
        } else if (nivelFakeNews == 1) {
            return DESINFORMADO_VIRA_INFORMADO_N1;
        } else {
            return DESINFORMADO_VIRA_INFORMADO_N2;
        }
    }
    
    //Retorna a probabilidade de um agente informado se tornar desinformado, baseada no nível atual de fake news, permitindo que a simulação ajuste a taxa de engano de informados para desinformados de acordo com a dificuldade escolhida
    private static double getInformadoViraDesinformado() {
        if (nivelFakeNews == 0) {
            return INFORMADO_VIRA_DESINFORMADO_N0;
        } else if (nivelFakeNews == 1) {
            return INFORMADO_VIRA_DESINFORMADO_N1;
        } else {
            return INFORMADO_VIRA_DESINFORMADO_N2;
        }
    }
    
    // ========== METODOS AUXILIARES ==========
    
    //Conta quantos vizinhos de um agente em uma posição específica estão desinformados, verificando as quatro direções (cima, baixo, esquerda, direita) e retornando o total de vizinhos desinformados encontrados
    public static int contarDesinformadosVizinhos(Grid grid, int x, int y) {
        int count = 0;
        int[][] direcoes = {{-1,0}, {1,0}, {0,-1}, {0,1}};
        
        for (int[] dir : direcoes) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            
            if (nx >= 0 && nx < grid.linhas && ny >= 0 && ny < grid.colunas) {
                if (grid.matriz[nx][ny] == 1) {
                    count++;
                }
            }
        }
        return count;
    }
    
    //Conta quantos vizinhos de um agente em uma posição específica estão informados, verificando as quatro direções (cima, baixo, esquerda, direita) e retornando o total de vizinhos informados encontrados
    public static int contarInformadosVizinhos(Grid grid, int x, int y) {
        int count = 0;
        int[][] direcoes = {{-1,0}, {1,0}, {0,-1}, {0,1}};
        
        for (int[] dir : direcoes) {
            int nx = x + dir[0];
            int ny = y + dir[1];
            
            if (nx >= 0 && nx < grid.linhas && ny >= 0 && ny < grid.colunas) {
                if (grid.matriz[nx][ny] == 2) {
                    count++;
                }
            }
        }
        return count;
    }
    
    // ========== REGRA PRINCIPAL DE ATUALIZACAO ==========
    
    //Atualiza o estado da simulação para a próxima geração, criando uma nova matriz baseada na matriz atual e aplicando as regras de propagação para cada célula, considerando o estado atual da célula e a influência dos vizinhos desinformados e informados, e depois substituindo a matriz original pela nova matriz atualizada
    public static void atualizar(Grid grid) {
        int[][] nova = new int[grid.linhas][grid.colunas];
        
        //Percorre cada célula da matriz, aplicando as regras de propagação de acordo com o estado atual da célula (neutro, desinformado ou informado) e a influência dos vizinhos, para determinar o novo estado da célula na próxima geração
        for (int i = 0; i < grid.linhas; i++) {
            for (int j = 0; j < grid.colunas; j++) {
                int estado = grid.matriz[i][j];
                int desinformadosVizinhos = contarDesinformadosVizinhos(grid, i, j);
                int informadosVizinhos = contarInformadosVizinhos(grid, i, j);
                
                // ===== CASO 0: NEUTRO =====
                // Neutro sofre influencia APENAS de desinformados
                // Pode se tornar desinformado OU informado
                if (estado == 0) {
                    if (desinformadosVizinhos > 0) {
                        if (Math.random() < EFICACIA_DESINFORMADO) {
                            double r = Math.random();
                            double chanceDesinformado = getNeutroParaDesinformado();
                            double chanceInformado = getNeutroParaInformado();
                            
                            if (r < chanceDesinformado) {
                                nova[i][j] = 1;  // Vira desinformado
                            } else if (r < chanceDesinformado + chanceInformado) {
                                nova[i][j] = 2;  // Vira informado
                            } else {
                                nova[i][j] = 0;  // Permanece neutro
                            }
                        } else {
                            nova[i][j] = 0;
                        }
                    } else {
                        nova[i][j] = 0;
                    }
                }
                // ===== CASO 1: DESINFORMADO =====
                // Desinformado pode ser convertido por informados vizinhos
                else if (estado == 1) {
                    if (informadosVizinhos > 0 && Math.random() < EFICACIA_INFORMADO) {
                        if (Math.random() < getDesinformadoViraInformado()) {
                            nova[i][j] = 2;  // Vira informado (curado)
                        } else {
                            nova[i][j] = 1;  // Permanece desinformado
                        }
                    } else {
                        nova[i][j] = 1;  // Permanece desinformado
                    }
                }
                // ===== CASO 2: INFORMADO =====
                // Informado pode ser enganado por desinformados vizinhos (depende do nivel)
                else if (estado == 2) {
                    if (desinformadosVizinhos > 0 && Math.random() < getInformadoViraDesinformado()) {
                        nova[i][j] = 1;  // Vira desinformado (enganado)
                    } else {
                        nova[i][j] = 2;  // Permanece informado
                    }
                }
                else {
                    nova[i][j] = 0;
                }
            }
        }
        
        //Substitui a matriz original pela nova matriz atualizada, refletindo as mudanças de estado para a próxima geração da simulação
        grid.matriz = nova;
    }
}