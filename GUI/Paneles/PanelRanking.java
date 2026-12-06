package GUI.Paneles;

import GUI.Controladores.ControladorVistas;
import Datos.Recursos;
import Datos.Ranking.EntradaRanking;
import Datos.Ranking.Ranking;
import Sonidos.GestorSonido;
import Sonidos.Sonido;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Panel del ranking (Top 5 de cada modo). Usa el fondo, el logo, la tipografia y los
 * botones del menu principal. Al terminar una partida muestra el resultado y, si el
 * puntaje entra en el Top 5, pide el nombre del jugador.
 */
public class PanelRanking extends Panel {

    private static final long serialVersionUID = 1L;

    private static final String RUTA_FONDO = "imagenes/menu/fondo_menu.gif";
    private static final String RUTA_LOGO = "imagenes/menu/logo.png";
    private static final String[] MODOS = {"Clasico", "Contrarreloj", "No Hit"};
    private static final String[] TITULOS_MODOS = {"Clásico", "Contrarreloj", "No Hit"};
    private static final int LARGO_NOMBRE = 8;
    private static final Color DORADO = new Color(255, 215, 0);
    // Colores opacos: con colores semitransparentes Swing deja manchas al repintar.
    private static final Color FONDO_OSCURO = new Color(10, 10, 10);
    private static final Color FONDO_TABLA = new Color(12, 18, 40);
    private static final Color FONDO_BOTON = new Color(20, 20, 20);

    protected Ranking ranking;
    private Image imagenFondo;
    private int modoActual;
    // Modo de la partida que termino: el puntaje se guarda siempre en ese modo.
    private int modoPartida;
    private int puntajeResultado;
    private EntradaRanking entradaNueva;

    private JLabel lblLogo;
    private JLabel lblTitulo;
    private JLabel lblResultado;
    private JButton[] botonesModo;
    private JLabel[][] celdas;
    private JPanel panelNombre;
    private JTextField txtNombre;

    public PanelRanking(ControladorVistas controlador_vistas, Ranking ranking) {
        super(controlador_vistas);
        this.ranking = ranking;

        setPreferredSize(new Dimension(ANCHO, ALTO));
        setLayout(new BorderLayout());

        try {
            this.imagenFondo = Recursos.icono(RUTA_FONDO).getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo: " + e.getMessage());
        }

        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearCentro(), BorderLayout.CENTER);
        add(crearPieDePagina(), BorderLayout.SOUTH);
        actualizar();
    }

    // Desde el menu principal: solo se mira el ranking.
    public void actualizar() {
        lblLogo.setVisible(true);
        lblTitulo.setText("RANKING");
        lblResultado.setVisible(false);
        panelNombre.setVisible(false);
        habilitarBotonesModo(true);
        entradaNueva = null;
        mostrarModo(0);
    }

    // Al terminar una partida: muestra el resultado y, si entra en el Top 5, pide el nombre.
    public void mostrar_fin_partida(String titulo, String mensaje, String modo, int puntaje) {
        puntajeResultado = puntaje;
        entradaNueva = null;
        // Sin el logo, para que entren el resultado y el ingreso del nombre.
        lblLogo.setVisible(false);
        lblTitulo.setText(titulo.toUpperCase() + " - PUNTAJE: " + puntaje);
        lblResultado.setText(mensaje);
        lblResultado.setVisible(true);
        modoPartida = indiceModo(modo);
        mostrarModo(modoPartida);
        boolean entra = ranking.entraEnTop(MODOS[modoPartida], puntaje);
        panelNombre.setVisible(entra);
        // Mientras se escribe el nombre no se puede cambiar de modo.
        habilitarBotonesModo(!entra);
        if (entra) {
            txtNombre.setText("");
            txtNombre.requestFocusInWindow();
        }
    }

    private int indiceModo(String modo) {
        for (int i = 0; i < MODOS.length; i++) {
            if (MODOS[i].equals(modo)) {
                return i;
            }
        }
        return 0;
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        lblLogo = new JLabel();
        try {
            Image logoOriginal = Recursos.leerImagen(RUTA_LOGO);
            Image logoEscalado = logoOriginal.getScaledInstance(300, -1, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(logoEscalado));
        } catch (IOException e) {
            lblLogo.setText("THE LEGEND OF ZELDA");
            lblLogo.setFont(new Font("Monospaced", Font.BOLD, 30));
            lblLogo.setForeground(DORADO);
        }
        lblLogo.setHorizontalAlignment(JLabel.CENTER);
        lblLogo.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));
        encabezado.add(lblLogo, BorderLayout.NORTH);

        JPanel panelTitulo = new JPanel();
        panelTitulo.setBackground(FONDO_OSCURO);
        lblTitulo = new JLabel("RANKING", JLabel.CENTER);
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 16));
        lblTitulo.setForeground(DORADO);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 20));
        panelTitulo.add(lblTitulo);
        encabezado.add(panelTitulo, BorderLayout.SOUTH);
        return encabezado;
    }

    private JPanel crearCentro() {
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridx = 0;

        lblResultado = new JLabel("", JLabel.CENTER);
        lblResultado.setFont(new Font("Monospaced", Font.BOLD, 14));
        lblResultado.setForeground(Color.WHITE);
        lblResultado.setOpaque(true);
        lblResultado.setBackground(FONDO_OSCURO);
        lblResultado.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        gbc.gridy = 0; centro.add(lblResultado, gbc);

        gbc.gridy = 1; centro.add(crearBotonesModo(), gbc);
        gbc.gridy = 2; centro.add(crearTabla(), gbc);
        gbc.gridy = 3; centro.add(crearPanelNombre(), gbc);

        JButton btnVolver = crearBotonEstilizado("Volver al menú principal", 300);
        btnVolver.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                volverAlMenu();
            }
        });
        gbc.gridy = 4; centro.add(btnVolver, gbc);
        return centro;
    }

    // Un boton por modo; el modo que se esta mirando queda resaltado en dorado.
    private JPanel crearBotonesModo() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        panel.setOpaque(false);
        botonesModo = new JButton[MODOS.length];
        for (int i = 0; i < MODOS.length; i++) {
            final int indice = i;
            botonesModo[i] = crearBotonEstilizado(TITULOS_MODOS[i], 150);
            botonesModo[i].addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    GestorSonido.reproducir(Sonido.getMenuPick());
                    mostrarModo(indice);
                }
            });
            panel.add(botonesModo[i]);
        }
        return panel;
    }

    // Tabla de 5 puestos: puesto, nombre y puntaje.
    private JPanel crearTabla() {
        JPanel tabla = new JPanel(new GridLayout(Ranking.getCantidadPuestos() + 1, 3, 0, 2));
        tabla.setBackground(FONDO_TABLA);
        tabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DORADO, 2),
                BorderFactory.createEmptyBorder(4, 16, 4, 16)));
        tabla.setPreferredSize(new Dimension(470, 168));

        String[] encabezados = {"PUESTO", "NOMBRE", "PUNTAJE"};
        for (String texto : encabezados) {
            tabla.add(crearCelda(texto, DORADO));
        }
        celdas = new JLabel[Ranking.getCantidadPuestos()][3];
        for (int fila = 0; fila < Ranking.getCantidadPuestos(); fila++) {
            for (int columna = 0; columna < 3; columna++) {
                celdas[fila][columna] = crearCelda("", Color.WHITE);
                tabla.add(celdas[fila][columna]);
            }
        }
        return tabla;
    }

    private JLabel crearCelda(String texto, Color color) {
        JLabel celda = new JLabel(texto, JLabel.CENTER);
        celda.setFont(new Font("Monospaced", Font.BOLD, 16));
        celda.setForeground(color);
        return celda;
    }

    // "Nuevo record": campo para escribir el nombre y boton para guardarlo.
    // "Nuevo record": recuadro con el titulo, el campo para escribir el nombre y el boton Guardar.
    private JPanel crearPanelNombre() {
        panelNombre = new JPanel(new GridBagLayout());
        panelNombre.setBackground(FONDO_TABLA);
        panelNombre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DORADO, 3),
                BorderFactory.createEmptyBorder(8, 20, 10, 20)));

        JLabel lblNombre = new JLabel("¡NUEVO RÉCORD! ESCRIBÍ TU NOMBRE", JLabel.CENTER);
        lblNombre.setFont(new Font("Monospaced", Font.BOLD, 22));
        lblNombre.setForeground(DORADO);

        txtNombre = new JTextField();
        txtNombre.setFont(new Font("Monospaced", Font.BOLD, 30));
        txtNombre.setHorizontalAlignment(JTextField.CENTER);
        txtNombre.setBackground(FONDO_BOTON);
        txtNombre.setForeground(Color.WHITE);
        txtNombre.setCaretColor(DORADO);
        txtNombre.setBorder(BorderFactory.createLineBorder(DORADO, 2));
        txtNombre.setPreferredSize(new Dimension(260, 50));
        txtNombre.setMinimumSize(new Dimension(260, 50));
        txtNombre.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                guardarNombre();
            }
        });
        // Las letras se escriben en mayuscula y como mucho 8.
        txtNombre.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent evento) {
                if (Character.isISOControl(evento.getKeyChar())) {
                    return;
                }
                if (txtNombre.getText().length() >= LARGO_NOMBRE) {
                    evento.consume();
                } else {
                    evento.setKeyChar(Character.toUpperCase(evento.getKeyChar()));
                }
            }
        });

        JButton btnGuardar = crearBotonEstilizado("Guardar", 150);
        btnGuardar.setFont(new Font("Monospaced", Font.BOLD, 20));
        btnGuardar.setPreferredSize(new Dimension(150, 50));
        btnGuardar.setMinimumSize(new Dimension(150, 50));
        btnGuardar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                guardarNombre();
            }
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 8, 0);
        panelNombre.add(lblNombre, gbc);
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.insets = new Insets(0, 0, 0, 12);
        panelNombre.add(txtNombre, gbc);
        gbc.gridx = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        panelNombre.add(btnGuardar, gbc);
        return panelNombre;
    }

    private void guardarNombre() {
        String nombre = txtNombre.getText().trim().toUpperCase();
        if (nombre.length() > LARGO_NOMBRE) {
            nombre = nombre.substring(0, LARGO_NOMBRE);
        }
        GestorSonido.reproducir(Sonido.getMenuSelect());
        entradaNueva = ranking.agregar(nombre, puntajeResultado, MODOS[modoPartida]);
        panelNombre.setVisible(false);
        habilitarBotonesModo(true);
        mostrarModo(modoPartida);
    }

    private void habilitarBotonesModo(boolean habilitados) {
        for (JButton boton : botonesModo) {
            boton.setEnabled(habilitados);
        }
    }

    private void mostrarModo(int indice) {
        modoActual = indice;
        for (int i = 0; i < botonesModo.length; i++) {
            boolean elegido = i == indice;
            botonesModo[i].setBackground(elegido ? DORADO : FONDO_BOTON);
            botonesModo[i].setForeground(elegido ? Color.BLACK : Color.WHITE);
        }
        List<EntradaRanking> top = ranking.getTop(MODOS[indice]);
        for (int fila = 0; fila < Ranking.getCantidadPuestos(); fila++) {
            EntradaRanking entrada = fila < top.size() ? top.get(fila) : null;
            Color color = entrada != null && entrada == entradaNueva ? DORADO : Color.WHITE;
            celdas[fila][0].setText((fila + 1) + "°");
            celdas[fila][1].setText(entrada != null ? entrada.getNombre() : "---");
            celdas[fila][2].setText(entrada != null ? String.valueOf(entrada.getPuntaje()) : "-");
            for (JLabel celda : celdas[fila]) {
                celda.setForeground(color);
            }
        }
        repaint();
    }

    private void volverAlMenu() {
        GestorSonido.reproducir(Sonido.getMenuSelect());
        controlador_vistas.accionar_mostrar_menu();
    }

    private JPanel crearPieDePagina() {
        JPanel panelFooter = new JPanel();
        panelFooter.setBackground(FONDO_OSCURO);

        JLabel lblFooter = new JLabel("Tecnología de Programación 2026 2C - DCIC - UNS - Comisión 13", JLabel.CENTER);
        lblFooter.setFont(new Font("Monospaced", Font.BOLD, 13));
        lblFooter.setForeground(DORADO);
        lblFooter.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        panelFooter.add(lblFooter);
        return panelFooter;
    }

    private JButton crearBotonEstilizado(String texto, int ancho) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Monospaced", Font.BOLD, 16));
        boton.setPreferredSize(new Dimension(ancho, 36));
        boton.setFocusable(false);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setRolloverEnabled(false);
        boton.setBackground(FONDO_BOTON);
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createLineBorder(DORADO, 2));
        return boton;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(imagenFondo, 0, 0, ANCHO, ALTO, this);
    }
}
