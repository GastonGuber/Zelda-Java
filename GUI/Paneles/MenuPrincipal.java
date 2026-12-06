package GUI.Paneles;

import GUI.Controladores.ControladorVistas;
import Logica.ModosDeJuego.*;
import Sonidos.GestorSonido;
import Sonidos.Sonido;
import Datos.Recursos;
import Datos.Ranking.Ranking;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class MenuPrincipal extends Panel {

    private static final long serialVersionUID = 1L;

    protected Ranking ranking;

    private Image imagenFondo;
    private JButton btnJugar;
    private JButton btnRanking;
    private JButton btnSalir;

    public MenuPrincipal(ControladorVistas controlador_vistas) {
        super(controlador_vistas);

        setPreferredSize(new Dimension(ANCHO, ALTO));
        setLayout(new BorderLayout());

        // Carga de la imagen de fondo
        try {
            this.imagenFondo = Recursos.icono("imagenes/menu/fondo_menu.gif").getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo: " + e.getMessage());
        }

        // NORTE: Logo del juego (reemplaza al texto)
        JLabel lblLogo = new JLabel();
        try {
            Image logoOriginal = Recursos.leerImagen("imagenes/menu/logo.png");
            Image logoEscalado = logoOriginal.getScaledInstance(380, -1, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(logoEscalado));
        } catch (IOException e) {
            lblLogo.setText("THE LEGEND OF ZELDA");
            lblLogo.setFont(new Font("Monospaced", Font.BOLD, 30));
            lblLogo.setForeground(new Color(255, 215, 0));
        }
        lblLogo.setHorizontalAlignment(JLabel.CENTER);
        lblLogo.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        add(lblLogo, BorderLayout.NORTH);

        // CENTRO: Botones con panel transparente
        JPanel panelBotones = new JPanel(new GridBagLayout());
        panelBotones.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        btnJugar = crearBotonEstilizado("Jugar");
        btnRanking = crearBotonEstilizado("Ranking");
        btnSalir = crearBotonEstilizado("Salir");

        gbc.gridy = 0; panelBotones.add(btnJugar, gbc);
        gbc.gridy = 1; panelBotones.add(btnRanking, gbc);
        gbc.gridy = 2; panelBotones.add(btnSalir, gbc);

        add(panelBotones, BorderLayout.CENTER);

        JPanel panelFooter = new JPanel();
        panelFooter.setBackground(new Color(0, 0, 0, 180)); 

        JLabel lblFooter = new JLabel("Tecnología de Programación 2026 2C - DCIC - UNS - Comisión 13", JLabel.CENTER);
        lblFooter.setFont(new Font("Monospaced", Font.BOLD, 13)); 
        lblFooter.setForeground(new Color(255, 215, 0)); 
        lblFooter.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        panelFooter.add(lblFooter);
        add(panelFooter, BorderLayout.SOUTH);

        configurarEventos();
    }

    public void seleccionarModo(ModoJuego m) { }

    public void iniciarPartida() {
        GestorSonido.reproducir(Sonido.getMenuSelect());
        controlador_vistas.accionar_mostrar_seleccion();
    }

    public void mostrarRanking() {
        GestorSonido.reproducir(Sonido.getMenuSelect());
        controlador_vistas.accionar_mostrar_ranking();
    }

    public void salir() {
        GestorSonido.reproducir(Sonido.getMenuSelect());
        System.exit(0);
    }

    private JButton crearBotonEstilizado(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Monospaced", Font.BOLD, 18));
        boton.setPreferredSize(new Dimension(220, 42));
        boton.setFocusable(false);
        boton.setBackground(new Color(20, 20, 20));
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 2));
        return boton;
    }

    private void configurarEventos() {
        btnJugar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                iniciarPartida();
            }
        });
        btnRanking.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                mostrarRanking();
            }
        });
        btnSalir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                salir();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(imagenFondo, 0, 0, ANCHO, ALTO, this);
    }
}