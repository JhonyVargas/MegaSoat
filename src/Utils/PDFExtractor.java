package Utils;

import Modelo.Entidades.Venta;
import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

public class PDFExtractor {
    
    public Venta extraerDatosSOAT(File pdfFile) {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            
            System.out.println("=== TEXTO PDF ===\n" + text + "\n================");
            
            Venta venta = new Venta();
            venta.setPdfUrl(pdfFile.getAbsolutePath());
            
            // ── Placa ─────────────────────────────────────────────
            // Busca directamente un patrón de placa peruana (3 letras + 3 números)
            Pattern placaPattern = Pattern.compile("\\b([A-Z]{3}[0-9]{3})\\b");
            Matcher placaMatcher = placaPattern.matcher(text);
            if (placaMatcher.find()) {
                venta.setPlaca(placaMatcher.group(1).trim());
            }
            
            // ── Aseguradora ───────────────────────────────────────
            String textUp = text.toUpperCase();
            if (textUp.contains("QUALITAS") || textUp.contains("QUÁLITAS")) {
                venta.setAseguradora("Qualitas");
            } else if (textUp.contains("MAPFRE")) {
                venta.setAseguradora("Mapfre");
            } else if (textUp.contains("RIMAC") || textUp.contains("RÍMAC")) {
                venta.setAseguradora("Rimac");
            } else if (textUp.contains("PACIFICO") || textUp.contains("PACÍFICO")) {
                venta.setAseguradora("Pacifico");
            } else if (textUp.contains("LA POSITIVA")) {
                venta.setAseguradora("La Positiva");
            } else if (textUp.contains("INTERSEGURO")) {
                venta.setAseguradora("Interseguro");
            } else if (textUp.contains("HDI")) {
                venta.setAseguradora("HDI");
            } else {
                venta.setAseguradora("Otra");
            }
            
            // ── Tipo de vehículo ──────────────────────────────────
            if (textUp.contains("AUTOMOVIL") || textUp.contains("AUTOMÓVIL")) {
                venta.setTipoVehiculo("AUTOMOVIL");
            } else if (textUp.contains("CAMIONETA")) {
                venta.setTipoVehiculo("CAMIONETA");
            } else if (textUp.contains("MOTO")) {
                venta.setTipoVehiculo("MOTO");
            } else if (textUp.contains("CAMION")) {
                venta.setTipoVehiculo("CAMION");
            } else if (textUp.contains("BUS") || textUp.contains("OMNIBUS")) {
                venta.setTipoVehiculo("BUS");
            } else {
                venta.setTipoVehiculo("DESCONOCIDO");
            }

            // ── Canal ─────────────────────────────────────────────
            if (textUp.contains("PARTICULAR")) {
                venta.setCanal("PARTICULAR");
            } else if (textUp.contains("TAXI")) {
                venta.setCanal("TAXI");
            } else if (textUp.contains("FLOTA")) {
                venta.setCanal("FLOTA");
            } else {
                venta.setCanal("PARTICULAR");
            }
            
            // ── Prima ─────────────────────────────────────────────
            // Captura el número aunque esté varias líneas después de "Importe de la prima"
            Pattern primaPattern = Pattern.compile("(?i)Importe de la prima[\\s\\S]{0,100}?([0-9]+[\\.,][0-9]{2})");
            Matcher primaMatcher = primaPattern.matcher(text);
            if (primaMatcher.find()) {
                try {
                    String monto = primaMatcher.group(1).replace(",", ".").trim();
                    venta.setPrima(Double.parseDouble(monto));
                } catch (NumberFormatException e) {
                    venta.setPrima(0.0);
                }
            }
            
            // Validación mínima
            if (venta.getPlaca() == null || venta.getPlaca().isEmpty()) {
                System.out.println("[PDFExtractor] No se encontró placa");
                return null;
            }
            
            System.out.println("[PDFExtractor] Extraído: " 
                + venta.getPlaca() + " | " 
                + venta.getAseguradora() + " | S/ " 
                + venta.getPrima());
            
            return venta;
            
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
