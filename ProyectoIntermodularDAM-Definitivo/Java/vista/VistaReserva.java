package vista;

import dao.PistaDAO;
import dao.ReservaDAO;
import dao.UsuarioDAO;
import dao.PagoDAO;
import manejo.ManejoTarifa;
import modelo.Pista;
import modelo.Reserva;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.sql.Time;
import java.util.Calendar;



public class VistaReserva extends JFrame {

    private JTextField txtNombre;
    private JTextField txtApellidos;

    private JComboBox<Pista> comboPista;

    private JSpinner spinnerFecha;

    private JComboBox<String> comboHoraInicio;
    private JComboBox<String> comboHoraFin;

    private JComboBox<String> comboTipoDia;
    private JComboBox<String> comboFranja;
    private JComboBox<String> comboMetodoPago;

    private JButton btnReservar;
    private JButton btnVerReservas;



    public VistaReserva() {

        setTitle("Gestión de Reservas");
        setSize(450, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        JPanel panel = new JPanel(new GridLayout(10, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));


        panel.add(new JLabel("Nombre:"));
        txtNombre = new JTextField();
        panel.add(txtNombre);

        panel.add(new JLabel("Apellidos:"));
        txtApellidos = new JTextField();
        panel.add(txtApellidos);

        panel.add(new JLabel("Pista:"));
        comboPista = new JComboBox<>();
        panel.add(comboPista);

        panel.add(new JLabel("Fecha:"));

        SpinnerDateModel model = new SpinnerDateModel(
                new java.util.Date(),
                null,
                null,
                Calendar.DAY_OF_MONTH
        );

        spinnerFecha = new JSpinner(model);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd");
        spinnerFecha.setEditor(editor);

        panel.add(spinnerFecha);

        panel.add(new JLabel("Hora inicio:"));
        comboHoraInicio = new JComboBox<>(new String[]{
                "09:00:00", "10:00:00", "11:00:00", "12:00:00", "13:00:00", "14:00:00", "15:00:00",
                "16:00:00", "17:00:00", "18:00:00", "19:00:00", "20:00:00", "21:00:00", "22:00:00"
        });
        panel.add(comboHoraInicio);

        panel.add(new JLabel("Hora fin:"));
        comboHoraFin = new JComboBox<>(new String[]{
                "10:00:00", "11:00:00", "12:00:00", "13:00:00", "14:00:00", "15:00:00", "16:00:00",
                "17:00:00", "18:00:00", "19:00:00", "20:00:00", "21:00:00", "22:00:00", "23:00:00"
        });
        panel.add(comboHoraFin);

        panel.add(new JLabel("Tipo día:"));
        comboTipoDia = new JComboBox<>(new String[]{"Laborable", "FinDeSemana"});
        panel.add(comboTipoDia);

        panel.add(new JLabel("Franja horaria:"));
        comboFranja = new JComboBox<>(new String[]{"Mañana", "Tarde"});
        panel.add(comboFranja);

        panel.add(new JLabel("Método de pago:"));
        comboMetodoPago = new JComboBox<>(new String[]{"Tarjeta", "Efectivo", "Bizum"});
        panel.add(comboMetodoPago);

        btnReservar = new JButton("Crear Reserva");
        btnVerReservas = new JButton("Ver Reservas");

        JPanel panelBoton = new JPanel();
        panelBoton.add(btnReservar);
        panelBoton.add(btnVerReservas);

        add(panel, BorderLayout.CENTER);
        add(panelBoton, BorderLayout.SOUTH);

        cargarPistas();

        btnReservar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                crearReserva();
            }
        });

        btnVerReservas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new VistaListaReserva().setVisible(true);
            }
        });
    }



    private void cargarPistas() {
        try {
            PistaDAO dao = new PistaDAO();
            List<Pista> pistas = dao.obtenerPistas();

            for (Pista p : pistas) {
                comboPista.addItem(p);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error cargando pistas: " + e.getMessage());
        }
    }



    private void crearReserva() {
        try {

            String nombre = txtNombre.getText().trim();
            String apellidos = txtApellidos.getText().trim();

            if (nombre.isEmpty() || apellidos.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Introduce nombre y apellidos");
                return;
            }

            Pista pistaSeleccionada = (Pista) comboPista.getSelectedItem();
            int idPista = pistaSeleccionada.getId_pista();
            String tipoPista = pistaSeleccionada.getTipo();

            java.util.Date utilDate = (java.util.Date) spinnerFecha.getValue();
            Date fecha = new Date(utilDate.getTime());

            java.time.LocalDate fechaLocal = fecha.toLocalDate();
            if (fechaLocal.isBefore(java.time.LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "No se pueden crear reservas en fechas pasadas");
                return;
            }

            Time horaInicio = Time.valueOf(comboHoraInicio.getSelectedItem().toString());
            Time horaFin = Time.valueOf(comboHoraFin.getSelectedItem().toString());

            if (horaFin.after(horaInicio) == false) {
                JOptionPane.showMessageDialog(this, "La hora fin debe ser posterior a la hora inicio");
                return;
            }

            String tipoDia = comboTipoDia.getSelectedItem().toString();
            String franja = comboFranja.getSelectedItem().toString();

            UsuarioDAO usuarioDAO = new UsuarioDAO();
            int idUsuario = usuarioDAO.obtenerOCrearUsuario(nombre, apellidos);

            double precio = ManejoTarifa.obtenerPrecio(tipoPista, tipoDia, franja);

            Reserva reserva = new Reserva(
                    0,
                    idUsuario,
                    idPista,
                    0,
                    fecha,
                    horaInicio,
                    horaFin
            );

            ReservaDAO dao = new ReservaDAO();
            dao.insertarReserva(reserva, tipoDia, franja);

            int idReserva = reserva.getId_reserva();

            PagoDAO pagoDAO = new PagoDAO();
            String metodoPago = comboMetodoPago.getSelectedItem().toString();
            pagoDAO.insertarPago(idReserva, metodoPago, precio);

            JOptionPane.showMessageDialog(this, "Reserva y pago creados correctamente");
            
            limpiarCampos();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }



    private void limpiarCampos() {

        txtNombre.setText("");
        txtApellidos.setText("");

        comboPista.setSelectedIndex(0);

        spinnerFecha.setValue(new java.util.Date());

        comboHoraInicio.setSelectedIndex(0);
        comboHoraFin.setSelectedIndex(0);

        comboTipoDia.setSelectedIndex(0);
        comboFranja.setSelectedIndex(0);
    }
}