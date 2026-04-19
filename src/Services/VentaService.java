package Services;

import Modelo.Entidades.Venta;
import java.util.ArrayList;
import java.util.List;

public class VentaService {
    public double calcularComision(Venta venta) {
        // Comisión por defecto 15%
        return venta.getPrima() * 0.15;
    }
    
    public boolean guardarVenta(Venta venta) {
        System.out.println("Guardando venta: " + venta.getPlaca());
        return true;
    }
    
    public List<Venta> getVentasPendientesPago() {
        List<Venta> ventas = new ArrayList<>();
        
        Venta venta1 = new Venta();
        venta1.setId(1);
        venta1.setPvNombre("Bodega Don Juan");
        venta1.setPlaca("ABC-123");
        venta1.setAseguradora("Mapfre");
        venta1.setPrima(85.00);
        venta1.setComisionPV(12.75);
        ventas.add(venta1);
        
        Venta venta2 = new Venta();
        venta2.setId(2);
        venta2.setPvNombre("Lubricentro El Rápido");
        venta2.setPlaca("XYZ-789");
        venta2.setAseguradora("Rimac");
        venta2.setPrima(95.00);
        venta2.setComisionPV(14.25);
        ventas.add(venta2);
        
        return ventas;
    }
    
    public List<Venta> getVentasByEstado(String estado) {
        return getVentasPendientesPago();
    }
    
    public List<Venta> getVentasByPvId(int pvId) {
        List<Venta> ventas = new ArrayList<>();
        Venta venta = new Venta();
        venta.setId(1);
        venta.setPlaca("ABC-123");
        venta.setAseguradora("Mapfre");
        venta.setPrima(85.00);
        ventas.add(venta);
        return ventas;
    }
    
    public Venta getVentaById(int id) {
        Venta venta = new Venta();
        venta.setId(id);
        venta.setPlaca("ABC-123");
        venta.setPrima(85.00);
        return venta;
    }
    
    public boolean marcarComoPagada(int ventaId, int voucherId) {
        System.out.println("Marcando venta " + ventaId + " como pagada con voucher " + voucherId);
        return true;
    }
}
