package GUI.Paneles;

import GUI.Controladores.ControladorVistas;
import GUI.Dominios.DominioAlternativo;
import GUI.Dominios.DominioGrafico;
import GUI.Dominios.DominioOriginal;
import Logica.ModosDeJuego.Clasico;
import Logica.ModosDeJuego.Contrarreloj;
import Logica.ModosDeJuego.ModoJuego;
import Logica.ModosDeJuego.NoHit;
import Sonidos.GestorSonido;
import Sonidos.Sonido;
import Datos.Recursos;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.CardLayout;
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

/**
 * Panel de seleccion de dominio y de modo de juego: primero se elige el dominio grafico
 * (clasico o alternativo) y despues el modo. Reutiliza el fondo, la tipografia y el
 * estilo de botones del menu principal para mantener la misma estetica.
 */
public class PanelModoDeJuego extends Panel {

    private static final long serialVersionUID = 1L;

    private static final int TIEMPO_LIMITE_CONTRARRELOJ = 240;
    private static final String RUTA_FONDO = "imagenes/menu/fondo_menu.png";
    private static final String RUTA_LOGO = "imagenes/menu/logo.png";

    private static final String TARJETA_DOMINIO = "dominio";
    private static final String TARJETA_MODO = "modo";

    private Image imagenFondo;
    private JLabel lblTitulo;
    private JPanel panelCentro;

    public PanelModoDeJuego(ControladorVistas controlador_vistas) {
        super(controlador_vistas);

        setPreferredSize(new Dimension(ANCHO, ALTO));
        setLayout(new BorderLayout());

        try {
             this.imagenFondo = Recursos.icono("imagenes/menu/fondo_menu.gif").getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de fondo: " + e.getMessage());
        }

        add(crearEncabezado(), BorderLayout.NORTH);
        panelCentro = new JPanel(new CardLayout());
        panelCentro.setOpaque(false);
        panelCentro.add(crearPanelDominios(), TARJETA_DOMINIO);
        panelCentro.add(crearPanelBotones(), TARJETA_MODO);
        add(panelCentro, BorderLayout.CENTER);
        add(crearPieDePagina(), BorderLayout.SOUTH);
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);

        JLabel lblLogo = new JLabel();
        try {
            Image logoOriginal = Recursos.leerImagen(RUTA_LOGO);
            Image logoEscalado = logoOriginal.getScaledInstance(380, -1, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(logoEscalado));
        } catch (IOException e) {
            lblLogo.setText("THE LEGEND OF ZELDA");
            lblLogo.setFont(new Font("Monospaced", Font.BOLD, 30));
            lblLogo.setForeground(new Color(255, 215, 0));
        }
        lblLogo.setHorizontalAlignment(JLabel.CENTER);
        lblLogo.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        encabezado.add(lblLogo, BorderLayout.NORTH);

        JPanel panelTitulo = new JPanel();
        panelTitulo.setBackground(new Color(0, 0, 0, 180));

        lblTitulo = new JLabel("SELECCIONA EL DOMINIO", JLabel.CENTER);
        lblTitulo.setFont(new Font("Monospaced", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(255, 215, 0));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 20));

        panelTitulo.add(lblTitulo);
        encabezado.add(panelTitulo, BorderLayout.SOUTH);
        return encabezado;
    }

    // Se muestra cada vez que se entra desde el menu: primero el dominio.
    public void mostrar_eleccion_dominio() {
        lblTitulo.setText("SELECCIONA EL DOMINIO");
        ((CardLayout) panelCentro.getLayout()).show(panelCentro, TARJETA_DOMINIO);
    }

    private void mostrar_eleccion_modo() {
        lblTitulo.setText("SELECCIONA EL MODO DE JUEGO");
        ((CardLayout) panelCentro.getLayout()).show(panelCentro, TARJETA_MODO);
    }

    private JPanel crearPanelDominios() {
        JPanel panelBotones = new JPanel(new GridBagLayout());
        panelBotones.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JButton btnClasico = crearBotonEstilizado("Dominio clásico");
        JButton btnAlternativo = crearBotonEstilizado("Dominio alternativo");
        JButton btnVolver = crearBotonEstilizado("Volver al menú principal");

        gbc.gridy = 0; panelBotones.add(btnClasico, gbc);
        gbc.gridy = 1; panelBotones.add(btnAlternativo, gbc);
        gbc.gridy = 2; panelBotones.add(btnVolver, gbc);

        btnClasico.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                seleccionarDominio(new DominioOriginal());
            }
        });
        btnAlternativo.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                seleccionarDominio(new DominioAlternativo());
            }
        });
        btnVolver.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                GestorSonido.reproducir(Sonido.getMenuSelect());
                controlador_vistas.accionar_mostrar_menu();
            }
        });

        return panelBotones;
    }

    private void seleccionarDominio(DominioGrafico dominio) {
        GestorSonido.reproducir(Sonido.getMenuSelect());
        controlador_vistas.accionar_elegir_dominio(dominio);
        mostrar_eleccion_modo();
    }

    private JPanel crearPanelBotones() {
        JPanel panelBotones = new JPanel(new GridBagLayout());
        panelBotones.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JButton btnClasico = crearBotonEstilizado("Clásico");
        JButton btnContrarreloj = crearBotonEstilizado("Contrarreloj");
        JButton btnNoHit = crearBotonEstilizado("No Hit");
        JButton btnVolver = crearBotonEstilizado("Volver a elegir dominio");

        gbc.gridy = 0; panelBotones.add(btnClasico, gbc);
        gbc.gridy = 1; panelBotones.add(btnContrarreloj, gbc);
        gbc.gridy = 2; panelBotones.add(btnNoHit, gbc);
        gbc.gridy = 3; panelBotones.add(btnVolver, gbc);

        btnClasico.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                seleccionarModo(new Clasico());
            }
        });
        btnContrarreloj.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                seleccionarModo(new Contrarreloj(TIEMPO_LIMITE_CONTRARRELOJ));
            }
        });
        btnNoHit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                seleccionarModo(new NoHit());
            }
        });
        btnVolver.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                GestorSonido.reproducir(Sonido.getMenuSelect());
                mostrar_eleccion_dominio();
            }
        });

        return panelBotones;
    }

    private JPanel crearPieDePagina() {
        JPanel panelFooter = new JPanel();
        panelFooter.setBackground(new Color(0, 0, 0, 180));

        JLabel lblFooter = new JLabel("Tecnología de Programación 2026 2C - DCIC - UNS - Comisión 13", JLabel.CENTER);
        lblFooter.setFont(new Font("Monospaced", Font.BOLD, 13));
        lblFooter.setForeground(new Color(255, 215, 0));
        lblFooter.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        panelFooter.add(lblFooter);
        return panelFooter;
    }

    private void seleccionarModo(ModoJuego modo) {
        GestorSonido.reproducir(Sonido.getMenuSelect());
        controlador_vistas.accionar_iniciar_partida(modo);
    }

    private JButton crearBotonEstilizado(String texto) {
        JButton boton = new JButton(texto);
        boton.setFont(new Font("Monospaced", Font.BOLD, 18));
        boton.setPreferredSize(new Dimension(280, 42));
        boton.setFocusable(false);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setRolloverEnabled(false);
        boton.setBackground(new Color(20, 20, 20));
        boton.setForeground(Color.WHITE);
        boton.setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 2));
        return boton;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(imagenFondo, 0, 0, ANCHO, ALTO, this);
    }
}
