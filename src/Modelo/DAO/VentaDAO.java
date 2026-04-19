
package Modelo.DAO;


import Modelo.Entidades.Venta;
import Utils.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {
    
    public boolean insert(Venta venta) {
        String sql = "INSERT INTO venta (pv_id, placa, aseguradora, tipo_vehiculo, canal, prima, comision_pv, estado, pdf_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            ps.setInt(1, venta.getPvId());
            ps.setString(2, venta.getPlaca());
            ps.setString(3, venta.getAseguradora());
            ps.setString(4, venta.getTipoVehiculo());
            ps.setString(5, venta.getCanal());
            ps.setDouble(6, venta.getPrima());
            ps.setDouble(7, venta.getComisionPV());
            ps.setString(8, venta.getEstado());
            ps.setString(9, venta.getPdfUrl());
            
            int affectedRows = ps.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()) {
                    venta.setId(rs.getInt(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public boolean update(Venta venta) {
        String sql = "UPDATE venta SET pv_id=?, placa=?, aseguradora=?, tipo_vehiculo=?, canal=?, prima=?, comision_pv=?, estado=?, pdf_url=?, fecha_pago=?, voucher_id=? WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, venta.getPvId());
            ps.setString(2, venta.getPlaca());
            ps.setString(3, venta.getAseguradora());
            ps.setString(4, venta.getTipoVehiculo());
            ps.setString(5, venta.getCanal());
            ps.setDouble(6, venta.getPrima());
            ps.setDouble(7, venta.getComisionPV());
            ps.setString(8, venta.getEstado());
            ps.setString(9, venta.getPdfUrl());
            
            if (venta.getFechaPago() != null) {
                ps.setTimestamp(10, new Timestamp(venta.getFechaPago().getTime()));
            } else {
                ps.setNull(10, Types.TIMESTAMP);
            }
            
            if (venta.getVoucherId() > 0) {
                ps.setInt(11, venta.getVoucherId());
            } else {
                ps.setNull(11, Types.INTEGER);
            }
            
            ps.setInt(12, venta.getId());
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public Venta findById(int id) {
        String sql = "SELECT v.*, pv.nombre as pv_nombre FROM venta v LEFT JOIN punto_venta pv ON v.pv_id = pv.id WHERE v.id=?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToVenta(rs);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Venta> findByEstado(String estado) {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT v.*, pv.nombre as pv_nombre FROM venta v LEFT JOIN punto_venta pv ON v.pv_id = pv.id WHERE v.estado=? ORDER BY v.fecha_emision DESC";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, estado);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                lista.add(mapResultSetToVenta(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public List<Venta> findByPvId(int pvId) {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT v.*, pv.nombre as pv_nombre FROM venta v LEFT JOIN punto_venta pv ON v.pv_id = pv.id WHERE v.pv_id=? ORDER BY v.fecha_emision DESC";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, pvId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                lista.add(mapResultSetToVenta(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public List<Venta> findVentasSinPagar() {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT v.*, pv.nombre as pv_nombre FROM venta v LEFT JOIN punto_venta pv ON v.pv_id = pv.id WHERE v.estado IN (?, ?) ORDER BY v.fecha_emision ASC";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, Venta.ESTADO_EMITIDO);
            ps.setString(2, Venta.ESTADO_ESPERANDO_PAGO);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                lista.add(mapResultSetToVenta(rs));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
    
    public boolean marcarComoPagada(int ventaId, int voucherId) {
        String sql = "UPDATE venta SET estado=?, fecha_pago=?, voucher_id=? WHERE id=?";
        
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, Venta.ESTADO_PAGADO);
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            ps.setInt(3, voucherId);
            ps.setInt(4, ventaId);
            
            return ps.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private Venta mapResultSetToVenta(ResultSet rs) throws SQLException {
        Venta venta = new Venta();
        venta.setId(rs.getInt("id"));
        venta.setPvId(rs.getInt("pv_id"));
        venta.setPvNombre(rs.getString("pv_nombre"));
        venta.setPlaca(rs.getString("placa"));
        venta.setAseguradora(rs.getString("aseguradora"));
        venta.setTipoVehiculo(rs.getString("tipo_vehiculo"));
        venta.setCanal(rs.getString("canal"));
        venta.setPrima(rs.getDouble("prima"));
        venta.setComisionPV(rs.getDouble("comision_pv"));
        venta.setEstado(rs.getString("estado"));
        venta.setPdfUrl(rs.getString("pdf_url"));
        venta.setFechaEmision(rs.getTimestamp("fecha_emision"));
        
        Timestamp fechaPago = rs.getTimestamp("fecha_pago");
        if (fechaPago != null) {
            venta.setFechaPago(fechaPago);
        }
        
        int voucherId = rs.getInt("voucher_id");
        if (!rs.wasNull()) {
            venta.setVoucherId(voucherId);
        }
        
        return venta;
    }
    // Buscar ventas por período, estado y aseguradora (usa idx_ventas_fecha_estado_aseg)
public List<Venta> findByPeriodoEstadoAseguradora(Date inicio, Date fin, String estado, String aseguradora) {
    List<Venta> lista = new ArrayList<>();
    String sql = "SELECT v.*, pv.nombre as pv_nombre " +
                 "FROM venta v LEFT JOIN punto_venta pv ON v.pv_id = pv.id " +
                 "WHERE v.fecha_emision BETWEEN ? AND ? AND v.estado=? AND v.aseguradora=? " +
                 "ORDER BY v.fecha_emision DESC";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setTimestamp(1, new Timestamp(inicio.getTime()));
        ps.setTimestamp(2, new Timestamp(fin.getTime()));
        ps.setString(3, estado);
        ps.setString(4, aseguradora);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            lista.add(mapResultSetToVenta(rs));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return lista;
}

// Buscar ventas vencidas (usa idx_ventas_vencimiento_estado)
public List<Venta> findVentasVencidas() {
    List<Venta> lista = new ArrayList<>();
    String sql = "SELECT v.*, pv.nombre as pv_nombre " +
                 "FROM venta v LEFT JOIN punto_venta pv ON v.pv_id = pv.id " +
                 "WHERE v.fecha_vencimiento < NOW() AND v.estado=? " +
                 "ORDER BY v.fecha_vencimiento ASC";
    try (Connection conn = DatabaseConnection.getInstance().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, Venta.ESTADO_ESPERANDO_PAGO);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            lista.add(mapResultSetToVenta(rs));
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return lista;
}

}