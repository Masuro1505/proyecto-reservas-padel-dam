package vista;

import dao.PagoDAO;
import dao.PistaDAO;
import dao.ReservaDAO;
import dao.UsuarioDAO;
import manejo.ManejoTarifa;
import modelo.Pista;
import modelo.Reserva;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.sql.Time;
import java.util.Calendar;
import java.util.List;



public class VistaEditarReserva extends JFrame {

    private VistaListaReserva vistaLista;
    
    private int idReserva;
    private int idUsuario;

    private JTextField txtNombre;
    private JTextField txtApellidos;

    private JComboBox<Pista> comboPista;

    private JSpinner spinnerFecha;

    private JComboBox<String> comboHoraInicio;
    private JComboBox<String> comboHoraFin;

    private JComboBox<String> comboTipoDia;
    private JComboBox<String> comboFranja;

    private JComboBox<String> comboMetodoPago;

    private JButton btnActualizar;

    public VistaEditarReserva(int idReserva, VistaListaReserva vistaLista) {

        this.idReserva = idReserva;
        this.vistaLista = vistaLista;

        setTitle("Editar Reserva");
        setSize(400, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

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
        spinnerFecha.setEditor(new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd"));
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

        panel.add(new JLabel("Franja:"));
        comboFranja = new JComboBox<>(new String[]{"Mañana", "Tarde"});
        panel.add(comboFranja);

        panel.add(new JLabel("Método de pago:"));
        comboMetodoPago = new JComboBox<>(new String[]{"Tarjeta", "Efectivo", "Bizum"});
        panel.add(comboMetodoPago);

        btnActualizar = new JButton("Actualizar Reserva");

        JPanel panelBoton = new JPanel();
        panelBoton.add(btnActualizar);

        add(panel, BorderLayout.CENTER);
        add(panelBoton, BorderLayout.SOUTH);

        cargarPistas();
        cargarDatosReserva();

        btnActualizar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                actualizarReserva();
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
            JOptionPane.showMessageDialog(this, "Error cargando pistas: " + e.getMessage());
        }
    }




    private void cargarDatosReserva() {
        try {
            ReservaDAO dao = new ReservaDAO();
            Reserva r = dao.obtenerReservaPorId(idReserva);

            idUsuario = r.getId_usuario();
            UsuarioDAO usuarioDAO = new UsuarioDAO();
            String[] datosUsuario = usuarioDAO.obtenerUsuarioPorId(idUsuario);

            if (datosUsuario != null) {
                txtNombre.setText(datosUsuario[0]);
                txtApellidos.setText(datosUsuario[1]);
            }

            spinnerFecha.setValue(r.getFecha());

            comboHoraInicio.setSelectedItem(r.getHora_inicio().toString());
            comboHoraFin.setSelectedItem(r.getHora_fin().toString());

            PagoDAO pagoDAO = new PagoDAO();
            String metodo = pagoDAO.obtenerMetodoPagoPorReserva(idReserva);
            comboMetodoPago.setSelectedItem(metodo);

            for (int i = 0; i < comboPista.getItemCount(); i++) {
                if (comboPista.getItemAt(i).getId_pista() == r.getId_pista()) {
                    comboPista.setSelectedIndex(i);
                    break;
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando datos: " + e.getMessage());
        }
    }



    private void actualizarReserva() {
        try {

            Pista pista = (Pista) comboPista.getSelectedItem();

            Date fecha = new Date(((java.util.Date) spinnerFecha.getValue()).getTime());

            java.time.LocalDate fechaLocal = fecha.toLocalDate();
            if (fechaLocal.isBefore(java.time.LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "No se pueden usar fechas pasadas");
                return;
            }

            Time horaInicio = Time.valueOf(comboHoraInicio.getSelectedItem().toString());
            Time horaFin = Time.valueOf(comboHoraFin.getSelectedItem().toString());

            if (horaFin.after(horaInicio) == false) {
                JOptionPane.showMessageDialog(this, "La hora fin debe ser mayor que la hora inicio");
                return;
            }

            String tipoDia = comboTipoDia.getSelectedItem().toString();
            String franja = comboFranja.getSelectedItem().toString();
            String metodoPago = comboMetodoPago.getSelectedItem().toString();

            UsuarioDAO usuarioDAO = new UsuarioDAO();
            idUsuario = usuarioDAO.obtenerOCrearUsuario(
                txtNombre.getText(),
                txtApellidos.getText()
            );

            Reserva r = new Reserva(
                    idReserva,
                    idUsuario,
                    pista.getId_pista(),
                    0,
                    fecha,
                    horaInicio,
                    horaFin
            );

            ReservaDAO dao = new ReservaDAO();
            dao.actualizarReserva(r, tipoDia, franja);

            vistaLista.cargarReservas();

            String tipoPista = pista.getTipo();
            double nuevoPrecio = ManejoTarifa.obtenerPrecio(tipoPista, tipoDia, franja);

            PagoDAO pagoDAO = new PagoDAO();
            pagoDAO.actualizarPagoPorReserva(idReserva, metodoPago, nuevoPrecio);

            JOptionPane.showMessageDialog(this, "Reserva actualizada correctamente");
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}