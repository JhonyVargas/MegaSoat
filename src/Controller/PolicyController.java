package Controller;

import Modelo.Entidades.PuntoVenta;
import Modelo.Entidades.Venta;
import Services.VentaService;
import Utils.PDFExtractor;
import Utils.ImageOCR;
import Utils.TelegramSender;
import java.io.File;
import java.util.List;

public class PolicyController {
    private VentaService ventaService;

    public PolicyController() {
        this.ventaService = new VentaService();
    }

    public Venta procesarPDFSOAT(File pdfFile) {
        PDFExtractor extractor = new PDFExtractor();
        Venta venta = extractor.extraerDatosSOAT(pdfFile);

        if (venta == null) {
            ImageOCR ocr = new ImageOCR();
            String textoOCR = ocr.extraerTexto(pdfFile);

            venta = new Venta();
            venta.setPdfUrl(pdfFile.getAbsolutePath());
            venta.setPlaca(ocr.extraerPlaca(pdfFile));

            if (textoOCR.toUpperCase().contains("QUALITAS")) {
                venta.setAseguradora("Qualitas");
            } else if (textoOCR.toUpperCase().contains("MAPFRE")) {
                venta.setAseguradora("Mapfre");
            } else if (textoOCR.toUpperCase().contains("RIMAC")) {
                venta.setAseguradora("Rimac");
            } else {
                venta.setAseguradora("Otra");
            }

            java.util.regex.Pattern primaPattern = java.util.regex.Pattern.compile("\\b(\\d{2,4}[\\.,]\\d{2})\\b");
            java.util.regex.Matcher matcher = primaPattern.matcher(textoOCR);
            while (matcher.find()) {
                double val = Double.parseDouble(matcher.group(1).replace(",", "."));
                if (val >= 30 && val <= 800) {
                    venta.setPrima(val);
                    break;
                }
            }
        }
        return venta;
    }

    public double calcularComision(Venta venta) {
        return ventaService.calcularComision(venta);
    }

    public boolean guardarVenta(Venta venta) {
        return ventaService.guardarVenta(venta);
    }

    public List<Venta> getVentasByPV(int pvId) {
        return ventaService.getVentasByPvId(pvId);
    }

public boolean enviarSOATTelegram(Venta venta, PuntoVenta pv) {
    TelegramSender sender = TelegramSender.getInstance();
    String mensaje = "SOAT emitido\nPlaca: " + venta.getPlaca() +
                     "\nPrima: S/ " + venta.getPrima();

    sender.enviarMensajeAsync(pv.getTelegramChatId(), mensaje);
    return true; // ya no devuelve el resultado del envío, porque es asíncrono
}


    public boolean validarPago(Venta venta) {
        if (venta == null) return false;
        venta.setEstado(Venta.ESTADO_PAGADO);
        venta.setFechaPago(new java.util.Date());
        return ventaService.guardarVenta(venta);
    }
}
