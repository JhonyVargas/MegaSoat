package Utils;

import java.io.File;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

public class ImageOCR {
    private Tesseract tesseract;
    
    public ImageOCR() {
        this.tesseract = new Tesseract();
        // Ajusta la ruta según tu instalación
        tesseract.setDatapath("C:/Program Files/Tesseract-OCR/tessdata");
        tesseract.setLanguage("spa");
    }
    
    public String extraerTexto(File imagenFile) {
        try {
            return tesseract.doOCR(imagenFile);
        } catch (TesseractException e) {
            e.printStackTrace();
            return "";
        }
    }
    
    public String extraerDNI(File imagenFile) {
        String texto = extraerTexto(imagenFile);
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\b(\\d{8})\\b");
        java.util.regex.Matcher matcher = pattern.matcher(texto);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }
    
    public String extraerPlaca(File imagenFile) {
        String texto = extraerTexto(imagenFile);
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("\\b([A-Z0-9]{2,3}-?[0-9]{3})\\b");
        java.util.regex.Matcher matcher = pattern.matcher(texto.toUpperCase());
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }
}
