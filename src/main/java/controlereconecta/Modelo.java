package controlereconecta;

import static com.mrcrayfish.controllable_sdl.api.gamecontroller.SdlGamecontroller.*;
import static com.mrcrayfish.controllable_sdl.api.joystick.SdlJoystick.*;

import com.mrcrayfish.controllable.client.input.Controller;
import com.mrcrayfish.controllable_sdl.api.gamecontroller.SDL_GameController;
import com.mrcrayfish.controllable_sdl.api.joystick.SDL_JoystickID;
import java.util.Objects;

/**
 * O que continua igual num controle depois de reconectar. O número do dispositivo e o id do SDL mudam;
 * fabricante, produto e número de série (o endereço Bluetooth, quando o SDL o informa) não.
 */
record Modelo(short fabricante, short produto, String nome, String serie) {

    static Modelo de(Controller controle) {
        SDL_GameController aberto = SDL_GameControllerFromInstanceID((SDL_JoystickID) controle.getJid());
        return new Modelo(SDL_GameControllerGetVendor(aberto), SDL_GameControllerGetProduct(aberto),
                controle.getName(), SDL_GameControllerGetSerial(aberto));
    }

    /** Índice do mesmo controle entre os conectados agora, ou -1. */
    int procurar() {
        int achado = -1;
        for (int i = 0; i < SDL_NumJoysticks(); i++) {
            if (!SDL_IsGameController(i) || !mesmoModelo(i)) continue;
            if (achado < 0) {
                achado = i;
            } else {
                // Há mais de um do mesmo modelo: só o número de série diferencia.
                return serie != null && !mesmaSerie(achado) && mesmaSerie(i) ? i : achado;
            }
        }
        return achado;
    }

    private boolean mesmoModelo(int indice) {
        // Alguns controles não informam fabricante nem produto; nesse caso vale o nome.
        if (fabricante == 0 && produto == 0) return Objects.equals(nome, SDL_GameControllerNameForIndex(indice));
        return fabricante == SDL_JoystickGetDeviceVendor(indice) && produto == SDL_JoystickGetDeviceProduct(indice);
    }

    private boolean mesmaSerie(int indice) {
        SDL_GameController aberto = SDL_GameControllerOpen(indice);
        if (aberto == null) return false;
        boolean igual = serie.equals(SDL_GameControllerGetSerial(aberto));
        SDL_GameControllerClose(aberto);
        return igual;
    }
}
