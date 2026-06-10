import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Calculadora extends JFrame implements ActionListener {

    private final JTextField campoVisor;
    private double primeiroNumero;
    private String operadorAtual;
    private boolean aguardandoNovoNumero;

    public Calculadora() {
        primeiroNumero = 0;
        operadorAtual = "";
        aguardandoNovoNumero = true;

        setTitle("Calculadora");
        setSize(360, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout(10, 10));

        campoVisor = criarVisor();
        add(campoVisor, BorderLayout.NORTH);
        add(criarPainelDeBotoes(), BorderLayout.CENTER);
        configurarTeclado();
    }

    private JTextField criarVisor() {
        JTextField visor = new JTextField("0");
        visor.setFont(new Font("Arial", Font.BOLD, 34));
        visor.setHorizontalAlignment(SwingConstants.RIGHT);
        visor.setEditable(false);
        visor.setBackground(Color.WHITE);
        visor.setBorder(BorderFactory.createEmptyBorder(18, 14, 18, 14));
        return visor;
    }

    private JPanel criarPainelDeBotoes() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painel.setBackground(new Color(238, 240, 244));

        String[][] textosDosBotoes = {
                {"C", "CE", "←", "%"},
                {"7", "8", "9", "/"},
                {"4", "5", "6", "*"},
                {"1", "2", "3", "-"},
                {"0", ".", "=", "+"}
        };

        for (int linha = 0; linha < textosDosBotoes.length; linha++) {
            for (int coluna = 0; coluna < textosDosBotoes[linha].length; coluna++) {
                String texto = textosDosBotoes[linha][coluna];
                GridBagConstraints posicao = criarPosicaoDoBotao(linha, coluna, texto);
                painel.add(criarBotao(texto), posicao);
            }
        }

        return painel;
    }

    private GridBagConstraints criarPosicaoDoBotao(int linha, int coluna, String texto) {
        GridBagConstraints posicao = new GridBagConstraints();
        posicao.gridx = coluna;
        posicao.gridy = linha;
        posicao.gridwidth = 1;
        posicao.weightx = 1;
        posicao.weighty = 1;
        posicao.fill = GridBagConstraints.BOTH;
        posicao.insets = new Insets(4, 4, 4, 4);

        return posicao;
    }

    private JButton criarBotao(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Arial", Font.BOLD, 22));
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createLineBorder(new Color(210, 214, 220)));
        botao.setBackground(definirCorDoBotao(texto));
        botao.addActionListener(this);
        return botao;
    }

    private Color definirCorDoBotao(String texto) {
        if (texto.equals("=")) {
            return new Color(74, 144, 226);
        }

        if (ehOperador(texto)) {
            return new Color(220, 232, 248);
        }

        if (texto.equals("C") || texto.equals("CE") || texto.equals("←")) {
            return new Color(252, 221, 221);
        }

        return new Color(250, 250, 250);
    }

    @Override
    public void actionPerformed(ActionEvent evento) {
        processarComando(evento.getActionCommand());
    }

    private void processarComando(String comando) {
        if (ehNumero(comando)) {
            adicionarNumero(comando);
        } else if (comando.equals(".")) {
            adicionarDecimal();
        } else if (ehOperador(comando)) {
            definirOperador(comando);
        } else if (comando.equals("=")) {
            calcularResultado();
        } else if (comando.equals("C")) {
            limparTudo();
        } else if (comando.equals("CE")) {
            limparEntrada();
        } else if (comando.equals("←")) {
            apagarUltimoCaractere();
        } else if (comando.equals("%")) {
            aplicarPorcentagem();
        }
    }

    private void configurarTeclado() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(evento -> {
            if (!isActive() || evento.getID() != KeyEvent.KEY_PRESSED) {
                return false;
            }

            String comando = obterComandoDoTeclado(evento);

            if (comando == null) {
                return false;
            }

            processarComando(comando);
            return true;
        });

        addWindowFocusListener(new WindowAdapter() {
            @Override
            public void windowGainedFocus(WindowEvent evento) {
                requestFocusInWindow();
            }
        });
    }

    private String obterComandoDoTeclado(KeyEvent evento) {
        int codigo = evento.getKeyCode();
        char caractere = evento.getKeyChar();

        if (codigo >= KeyEvent.VK_0 && codigo <= KeyEvent.VK_9) {
            return String.valueOf((char) ('0' + codigo - KeyEvent.VK_0));
        }

        if (codigo >= KeyEvent.VK_NUMPAD0 && codigo <= KeyEvent.VK_NUMPAD9) {
            return String.valueOf((char) ('0' + codigo - KeyEvent.VK_NUMPAD0));
        }

        switch (codigo) {
            case KeyEvent.VK_ENTER:
                return "=";
            case KeyEvent.VK_BACK_SPACE:
                return "←";
            case KeyEvent.VK_ESCAPE:
                return "C";
            case KeyEvent.VK_DELETE:
                return "CE";
            case KeyEvent.VK_ADD:
                return "+";
            case KeyEvent.VK_SUBTRACT:
                return "-";
            case KeyEvent.VK_MULTIPLY:
                return "*";
            case KeyEvent.VK_DIVIDE:
                return "/";
            case KeyEvent.VK_DECIMAL:
                return ".";
            default:
                break;
        }

        if (caractere == '+' || caractere == '-' || caractere == '*' || caractere == '/'
                || caractere == '=' || caractere == '%') {
            return String.valueOf(caractere);
        }

        if (caractere == '.' || caractere == ',') {
            return ".";
        }

        return null;
    }

    private boolean ehNumero(String texto) {
        return texto.matches("[0-9]");
    }

    private boolean ehOperador(String texto) {
        return texto.equals("+") || texto.equals("-") || texto.equals("*") || texto.equals("/");
    }

    private void adicionarNumero(String numero) {
        if (aguardandoNovoNumero || campoVisor.getText().equals("0")) {
            campoVisor.setText(numero);
            aguardandoNovoNumero = false;
            return;
        }

        campoVisor.setText(campoVisor.getText() + numero);
    }

    private void adicionarDecimal() {
        if (aguardandoNovoNumero) {
            campoVisor.setText("0.");
            aguardandoNovoNumero = false;
            return;
        }

        if (!campoVisor.getText().contains(".")) {
            campoVisor.setText(campoVisor.getText() + ".");
        }
    }

    private void definirOperador(String operador) {
        try {
            primeiroNumero = Double.parseDouble(campoVisor.getText());
            operadorAtual = operador;
            aguardandoNovoNumero = true;
        } catch (NumberFormatException erro) {
            mostrarErro();
        }
    }

    private void calcularResultado() {
        if (operadorAtual.isEmpty()) {
            return;
        }

        try {
            double segundoNumero = Double.parseDouble(campoVisor.getText());
            double resultado = executarOperacao(segundoNumero);

            campoVisor.setText(formatarResultado(resultado));
            operadorAtual = "";
            aguardandoNovoNumero = true;
        } catch (ArithmeticException erro) {
            campoVisor.setText(erro.getMessage());
            operadorAtual = "";
            aguardandoNovoNumero = true;
        } catch (NumberFormatException erro) {
            mostrarErro();
        }
    }

    private double executarOperacao(double segundoNumero) {
        switch (operadorAtual) {
            case "+":
                return primeiroNumero + segundoNumero;
            case "-":
                return primeiroNumero - segundoNumero;
            case "*":
                return primeiroNumero * segundoNumero;
            case "/":
                if (segundoNumero == 0) {
                    throw new ArithmeticException("Divisão por zero");
                }
                return primeiroNumero / segundoNumero;
            default:
                return segundoNumero;
        }
    }

    private String formatarResultado(double resultado) {
        if (resultado == (long) resultado) {
            return String.valueOf((long) resultado);
        }

        return String.valueOf(resultado);
    }

    private void limparTudo() {
        campoVisor.setText("0");
        primeiroNumero = 0;
        operadorAtual = "";
        aguardandoNovoNumero = true;
    }

    private void limparEntrada() {
        campoVisor.setText("0");
        aguardandoNovoNumero = true;
    }

    private void apagarUltimoCaractere() {
        String textoAtual = campoVisor.getText();

        if (aguardandoNovoNumero || textoAtual.length() <= 1) {
            campoVisor.setText("0");
            aguardandoNovoNumero = true;
            return;
        }

        campoVisor.setText(textoAtual.substring(0, textoAtual.length() - 1));
    }

    private void aplicarPorcentagem() {
        try {
            double valorAtual = Double.parseDouble(campoVisor.getText());
            double resultado;

            if (operadorAtual.equals("+") || operadorAtual.equals("-")) {
                resultado = primeiroNumero * valorAtual / 100;
            } else {
                resultado = valorAtual / 100;
            }

            campoVisor.setText(formatarResultado(resultado));
            aguardandoNovoNumero = true;
        } catch (NumberFormatException erro) {
            mostrarErro();
        }
    }

    private void mostrarErro() {
        campoVisor.setText("Erro");
        primeiroNumero = 0;
        operadorAtual = "";
        aguardandoNovoNumero = true;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Calculadora calculadora = new Calculadora();
            calculadora.setVisible(true);
        });
    }
}
