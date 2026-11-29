package es.safareyes.smartchef.service;

import es.safareyes.smartchef.dto.request.LoginRequest;
import es.safareyes.smartchef.dto.request.RegistroRequest;
import es.safareyes.smartchef.dto.response.AuthResponse;

public interface AuthService {

    /** Alta con el rol básico USUARIO; crea también la colección «Favoritas» (RN-08). */
    AuthResponse registrar(RegistroRequest request);

    AuthResponse login(LoginRequest request);
}
