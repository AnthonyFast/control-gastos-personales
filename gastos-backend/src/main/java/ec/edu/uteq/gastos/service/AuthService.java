package ec.edu.uteq.gastos.service;

import ec.edu.uteq.gastos.dto.request.LoginRequest;
import ec.edu.uteq.gastos.dto.request.RegistroRequest;
import ec.edu.uteq.gastos.dto.response.LoginResponse;
import ec.edu.uteq.gastos.dto.response.UsuarioResponse;

public interface AuthService {

    /**
     * Crea una cuenta con el rol USUARIO. Las categorías predeterminadas no se copian: son compartidas (DA-04).
     * Requisitos: RF-01 y RNF-07.
     */
    UsuarioResponse registrar(RegistroRequest request);

    /**
     * Comprueba las credenciales y entrega el token de sesión. Bloquea la cuenta al quinto intento fallido.
     * Requisitos: RF-02 y RNF-08.
     */
    LoginResponse autenticar(LoginRequest request);
}
