package vista;

import dao.ReservaDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;


public class VistaListaReserva extends JFrame {

    private JTable tabla;
    private DefaultTableModel modelo;
    private JButton btnEliminar;
    private JButton btnEditar;

    public VistaListaReserva() {

        setTitle("Listado de Reservas");
        setSize(700, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);


        String[] columnas = {"ID", "ID Usuario", "Usuario", "ID Pista", "Pista", "Precio", "Fecha", "Hora Inicio", "Hora Fin", "Pago"};

        modelo = new DefaultTableModel(columnas, 0);
        tabla = new JTable(modelo);

        tabla.getColumnModel().getColumn(0).setMinWidth(0);
        tabla.getColumnModel().getColumn(0).setMaxWidth(0);
        tabla.getColumnModel().getColumn(0).setWidth(0);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(0);

        tabla.removeColumn(tabla.getColumnModel().getColumn(3));
        tabla.removeColumn(tabla.getColumnModel().getColumn(1));
        
        tabla.setRowHeight(25);
        tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        JScrollPane scroll = new JScrollPane(tabla);
        add(scroll, BorderLayout.CENTER);

        btnEliminar = new JButton("Eliminar Reserva");
        btnEditar = new JButton("Editar Reserva");
        JPanel panelBotones = new JPanel();
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);

        
        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarReserva();
            }
        });

        btnEditar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                abrirEditar();
            }
        });

        add(panelBotones, BorderLayout.SOUTH);

        cargarReservas();
    }



    public void cargarReservas() {
        try {
            modelo.setRowCount(0);

            ReservaDAO dao = new ReservaDAO();
            List<Object[]> lista = dao.obtenerReservasVista();

            for (Object[] fila : lista) {
                modelo.addRow(fila);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al cargar reservas: " + e.getMessage());
        }
    }



    private void eliminarReserva() {
        try {
            int filaSeleccionada = tabla.getSelectedRow();

            if (filaSeleccionada == -1) {
                JOptionPane.showMessageDialog(this, "Selecciona una reserva");
                return;
            }

            int idReserva = (int) modelo.getValueAt(filaSeleccionada, 0);

            int confirmacion = JOptionPane.showConfirmDialog(
                    this,
                    "¿Seguro que quieres eliminar esta reserva?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmacion == JOptionPane.YES_OPTION) {

                ReservaDAO dao = new ReservaDAO();
                dao.eliminarReserva(idReserva);

                modelo.removeRow(filaSeleccionada);

                JOptionPane.showMessageDialog(this, "Reserva eliminada");

            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }



    private void abrirEditar() {

        int fila = tabla.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una reserva");
            return;
        }

        int modelRow = tabla.convertRowIndexToModel(fila);

        int id = (int) modelo.getValueAt(modelRow, 0);

        new VistaEditarReserva(id, this).setVisible(true);
    }
}