package Services;

import Modelo.DAO.UsuarioDAO;
import Modelo.Entidades.Usuario;
import java.util.ArrayList;
import java.util.List;

public class AuthService {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static Usuario usuarioActual;
    private static List<SessionObserver> observers = new ArrayList<>();

    public Usuario login(String username, String password) {
        Usuario u = usuarioDAO.findByUsername(username);
        if (u != null && u.getPassword().equals(password)) {
            usuarioActual = u;
            return u;
        }
        return null;
    }

    public static Usuario getUsuarioActual() { return usuarioActual; }

    public static void logout() {
        usuarioActual = null;
        for (SessionObserver obs : observers) {
            obs.onLogout(); // 🔥 Notificar a todos los observadores
        }
    }

    public static void addObserver(SessionObserver obs) {
        observers.add(obs);
    }
}
