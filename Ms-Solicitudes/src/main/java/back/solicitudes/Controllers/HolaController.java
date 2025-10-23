package back.solicitudes.Controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hola")
public class HolaController {

    @RequestMapping
    public String decirHola() {
        return "¡Hola, Hubo un biosss!";
    }
}
