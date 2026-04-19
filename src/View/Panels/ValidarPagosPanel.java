
package View.Panels;


import Controller.PaymentController;
import Modelo.Entidades.Venta;
import Modelo.Entidades.Voucher;
import Services.VentaService;
import Utils.UITheme;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;

import javax.swing.JTable;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author USUARIO
 */
public class ValidarPagosPanel extends javax.swing.JPanel {
    private JTable tblVentasPendientes;
    private DefaultTableModel tableModel;
    private JTextField txtNumOperacion;
    private JComboBox<String> cmbBanco;
    private JComboBox<String> cmbTipoPago;
    private JTextField txtMonto;
    private JTextArea txtObservaciones;
    private JButton btnRegistrarVoucher;
    private JButton btnConciliarMultiples;
    private JLabel lblTotalSeleccionadas;
    
    private PaymentController paymentController;
    private VentaService ventaService;
    private List<Venta> ventasPendientes;
    
    
    public ValidarPagosPanel() {
        initControllers();
        initComponentsManual();
        setupLayout();
        setupEvents();
        cargarVentasPendientes();
    }
    private void initControllers() {
        paymentController = new PaymentController();
        ventaService = new VentaService();
    }
 private void initComponentsManual() {
    setBackground(UITheme.BG_PRIMARY);
    setLayout(new BorderLayout(12, 12));
    setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    // Tabla
    tableModel = new DefaultTableModel(
        new String[]{"ID", "Punto de Venta", "Placa", "Aseguradora", "Prima S/.", "Comisión S/."}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    tblVentasPendientes = new JTable(tableModel);
    UITheme.styleTable(tblVentasPendientes);
    tblVentasPendientes.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

    JScrollPane scroll = UITheme.createScrollPane(tblVentasPendientes);

    // Label total
    lblTotalSeleccionadas = new JLabel("Seleccionadas: 0  |  Total: S/ 0.00");
    lblTotalSeleccionadas.setFont(UITheme.FONT_BODY);
    lblTotalSeleccionadas.setForeground(UITheme.ACCENT_GREEN);
    lblTotalSeleccionadas.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

    JPanel panelTabla = new JPanel(new BorderLayout(0, 6));
    panelTabla.setBackground(UITheme.BG_PRIMARY);
    panelTabla.add(scroll, BorderLayout.CENTER);
    panelTabla.add(lblTotalSeleccionadas, BorderLayout.SOUTH);

    // Formulario voucher
    txtNumOperacion = UITheme.createTextField("N° Operación");
    txtMonto        = UITheme.createTextField("Monto S/.");
    txtObservaciones = new JTextArea(3, 20);
    txtObservaciones.setFont(UITheme.FONT_BODY);
    txtObservaciones.setForeground(UITheme.TEXT_PRIMARY);
    txtObservaciones.setBackground(UITheme.BG_HOVER);
    txtObservaciones.setCaretColor(UITheme.TEXT_PRIMARY);
    txtObservaciones.setBorder(BorderFactory.createCompoundBorder(
        new UITheme.RoundedBorder(10, UITheme.BORDER_COLOR),
        BorderFactory.createEmptyBorder(6, 10, 6, 10)
    ));

    cmbBanco    = UITheme.createComboBox(new String[]{"BCP","BBVA","Scotiabank","Interbank","Yape","Plin"});
    cmbTipoPago = UITheme.createComboBox(new String[]{"Yape","Transferencia","Efectivo","Plin"});

    btnRegistrarVoucher  = UITheme.createPrimaryButton("✅ Registrar Voucher");
    btnConciliarMultiples = UITheme.createSecondaryButton("🔗 Conciliar Múltiples");

    JPanel panelForm = UITheme.createCard("💳 Registrar Pago");
    JPanel grid = new JPanel(new GridBagLayout());
    grid.setBackground(UITheme.BG_CARD);
    GridBagConstraints g = new GridBagConstraints();
    g.insets = new Insets(6, 6, 6, 6);
    g.fill = GridBagConstraints.HORIZONTAL;

    g.gridx=0; g.gridy=0; grid.add(label("N° Operación:*"), g);
    g.gridx=1; grid.add(txtNumOperacion, g);
    g.gridx=0; g.gridy=1; grid.add(label("Banco:"), g);
    g.gridx=1; grid.add(cmbBanco, g);
    g.gridx=0; g.gridy=2; grid.add(label("Tipo de Pago:*"), g);
    g.gridx=1; grid.add(cmbTipoPago, g);
    g.gridx=0; g.gridy=3; grid.add(label("Monto S/:*"), g);
    g.gridx=1; grid.add(txtMonto, g);
    g.gridx=0; g.gridy=4; grid.add(label("Observaciones:"), g);
    g.gridx=1; grid.add(new JScrollPane(txtObservaciones), g);

    JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
    panelBotones.setBackground(UITheme.BG_CARD);
    panelBotones.add(btnRegistrarVoucher);
    panelBotones.add(btnConciliarMultiples);

    panelForm.add(grid, BorderLayout.CENTER);
    panelForm.add(panelBotones, BorderLayout.SOUTH);

    add(panelTabla, BorderLayout.CENTER);
    add(panelForm, BorderLayout.EAST);
}

private JLabel label(String text) {
    JLabel l = new JLabel(text);
    l.setFont(UITheme.FONT_BODY);
    l.setForeground(UITheme.TEXT_SECONDARY);
    return l;
}
    
    private void setupLayout() {
        // Configuración adicional
    }
    
    private void setupEvents() {
        tblVentasPendientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarTotalSeleccionado();
            }
        });
        
        btnRegistrarVoucher.addActionListener(e -> registrarVoucher());
        btnConciliarMultiples.addActionListener(e -> conciliarMultiples());
        
        cmbTipoPago.addActionListener(e -> {
            String tipo = (String) cmbTipoPago.getSelectedItem();
            if ("Efectivo".equals(tipo)) {
                cmbBanco.setEnabled(false);
            } else {
                cmbBanco.setEnabled(true);
            }
        });
    }
    
private void cargarVentasPendientes() {
    SwingWorker<List<Venta>, Void> worker = new SwingWorker<>() {
        @Override protected List<Venta> doInBackground() {
            return paymentController.getVentasPendientes();
        }
        @Override protected void done() {
            try {
                ventasPendientes = get();
                tableModel.setRowCount(0);
                for (Venta venta : ventasPendientes) {
                    Object[] row = {
                        venta.getId(),
                        venta.getPvNombre(),
                        venta.getPlaca(),
                        venta.getAseguradora(),
                        String.format("%.2f", venta.getPrima()),
                        String.format("%.2f", venta.getComisionPV())
                    };
                    tableModel.addRow(row);
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(ValidarPagosPanel.this,
                    "Error al cargar ventas: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    };
    worker.execute();
}
  
    private void actualizarTotalSeleccionado() {
        int[] selectedRows = tblVentasPendientes.getSelectedRows();
        double total = 0;
        
        for (int row : selectedRows) {
            double prima = Double.parseDouble((String) tableModel.getValueAt(row, 4));
            total += prima;
        }
        
        lblTotalSeleccionadas.setText(String.format("Seleccionadas: %d | Total: S/ %.2f", 
            selectedRows.length, total));
    }
    
    private void registrarVoucher() {
        // Validar campos
        if (txtNumOperacion.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Ingrese el número de operación", 
                "Campo requerido", 
                JOptionPane.WARNING_MESSAGE);
            txtNumOperacion.requestFocus();
            return;
        }
        
        if (txtMonto.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Ingrese el monto", 
                "Campo requerido", 
                JOptionPane.WARNING_MESSAGE);
            txtMonto.requestFocus();
            return;
        }
        
        double monto;
        try {
            monto = Double.parseDouble(txtMonto.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Monto inválido", 
                "Error de formato", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String operationNumber = txtNumOperacion.getText().trim();
        
        // Verificar si ya existe el número de operación
        if (paymentController.existeNumeroOperacion(operationNumber)) {
            JOptionPane.showMessageDialog(this, 
                "⚠️ ERROR: Este número de operación ya existe en el sistema.\n" +
                "Posible voucher duplicado o intento de fraude.", 
                "Alerta de Seguridad", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Obtener ventas seleccionadas
        int[] selectedRows = tblVentasPendientes.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, 
                "Seleccione al menos un SOAT para pagar", 
                "Sin selección", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Confirmar
        int confirm = JOptionPane.showConfirmDialog(this, 
            "¿Registrar voucher #" + operationNumber + " para pagar " + selectedRows.length + " SOAT(s)?\n" +
            "Total a pagar: S/ " + String.format("%.2f", monto), 
            "Confirmar pago", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        // Registrar voucher
        String banco = (String) cmbBanco.getSelectedItem();
        String tipo = (String) cmbTipoPago.getSelectedItem();
        Voucher voucher = paymentController.registrarVoucher(
            operationNumber, banco, monto, tipo, 1, txtObservaciones.getText()
        );
        
        if (voucher == null) {
            JOptionPane.showMessageDialog(this, 
                "Error al registrar el voucher", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Conciliar pagos
        for (int row : selectedRows) {
            int ventaId = (int) tableModel.getValueAt(row, 0);
            Venta venta = ventaService.getVentaById(ventaId);
            paymentController.asignarVoucherAVenta(venta, voucher);
        }
        
        JOptionPane.showMessageDialog(this, 
            "✅ Pago registrado exitosamente\n" +
            "Se pagaron " + selectedRows.length + " SOAT(s) con voucher #" + operationNumber, 
            "Éxito", 
            JOptionPane.INFORMATION_MESSAGE);
        
        // Limpiar formulario y recargar
        limpiarFormulario();
        cargarVentasPendientes();
    }
    
    private void conciliarMultiples() {
        // Diálogo para conciliación múltiple con un solo voucher
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), 
            "Conciliación Múltiple", true);
        dialog.setSize(500, 400);
        dialog.setLocationRelativeTo(this);
        
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Lista de ventas seleccionadas
        int[] selectedRows = tblVentasPendientes.getSelectedRows();
        if (selectedRows.length == 0) {
            JOptionPane.showMessageDialog(this, 
                "Seleccione los SOATs que desea pagar con un solo voucher", 
                "Sin selección", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JTextArea txtVentas = new JTextArea(10, 40);
        txtVentas.setEditable(false);
        StringBuilder sb = new StringBuilder("SOATs a pagar:\n");
        sb.append("━".repeat(40)).append("\n");
        
        
        double total = 0;
        for (int row : selectedRows) {
            sb.append("ID: ").append(tableModel.getValueAt(row, 0))
              .append(" | ").append(tableModel.getValueAt(row, 1))
              .append(" | S/ ").append(tableModel.getValueAt(row, 4))
              .append("\n");
            total += Double.parseDouble((String) tableModel.getValueAt(row, 4));
        }
        final double totalFinal = total;
        sb.append("━".repeat(40)).append("\n");
        sb.append("TOTAL: S/ ").append(String.format("%.2f", total));
        txtVentas.setText(sb.toString());
        
        JScrollPane scrollVentas = new JScrollPane(txtVentas);
        panel.add(scrollVentas, BorderLayout.CENTER);
        
        // Formulario de voucher
        JPanel panelForm = new JPanel(new GridLayout(4, 2, 5, 5));
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos del Voucher"));
        
        JTextField txtOp = new JTextField();
        JComboBox<String> cmbBancoMulti = new JComboBox<>(new String[]{"BCP", "BBVA", "Scotiabank", "Interbank", "Yape", "Plin"});
        JComboBox<String> cmbTipoMulti = new JComboBox<>(new String[]{"Yape", "Transferencia", "Efectivo", "Plin"});
        JTextField txtMontoMulti = new JTextField(String.format("%.2f", total));
        txtMontoMulti.setEditable(false);
        
        panelForm.add(new JLabel("N° Operación:*"));
        panelForm.add(txtOp);
        panelForm.add(new JLabel("Banco:"));
        panelForm.add(cmbBancoMulti);
        panelForm.add(new JLabel("Tipo de Pago:*"));
        panelForm.add(cmbTipoMulti);
        panelForm.add(new JLabel("Monto Total:*"));
        panelForm.add(txtMontoMulti);
        
        panel.add(panelForm, BorderLayout.NORTH);
        
        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton btnConfirmar = new JButton("Confirmar Pago Múltiple");
        JButton btnCancelar = new JButton("Cancelar");
        panelBotones.add(btnConfirmar);
        panelBotones.add(btnCancelar);
        panel.add(panelBotones, BorderLayout.SOUTH);
        
        dialog.add(panel);
        
        btnConfirmar.addActionListener(e -> {
            if (txtOp.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, 
                    "Ingrese el número de operación", 
                    "Campo requerido", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String operationNumber = txtOp.getText().trim();
            
            // Verificar duplicado
            if (paymentController.existeNumeroOperacion(operationNumber)) {
                JOptionPane.showMessageDialog(dialog, 
                    "ERROR: Número de operación ya existe", 
                    "Voucher duplicado", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Registrar y conciliar
            List<Integer> ventasIds = new java.util.ArrayList<>();
            for (int row : selectedRows) {
                ventasIds.add((int) tableModel.getValueAt(row, 0));
            }
            
            String banco = (String) cmbBancoMulti.getSelectedItem();
            String tipo = (String) cmbTipoMulti.getSelectedItem();
            
            boolean success = paymentController.conciliarMultiplesVentasConNuevoVoucher(
                ventasIds, operationNumber, banco, totalFinal, tipo, 1
            );
            
            if (success) {
                JOptionPane.showMessageDialog(dialog, 
                    "✅ " + ventasIds.size() + " SOAT(s) pagados exitosamente con voucher #" + operationNumber, 
                    "Éxito", 
                    JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                cargarVentasPendientes();
            } else {
                JOptionPane.showMessageDialog(dialog, 
                    "Error al procesar el pago", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        btnCancelar.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void limpiarFormulario() {
        txtNumOperacion.setText("");
        txtMonto.setText("");
        txtObservaciones.setText("");
        cmbBanco.setSelectedIndex(0);
        cmbTipoPago.setSelectedIndex(0);
        txtNumOperacion.requestFocus();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
