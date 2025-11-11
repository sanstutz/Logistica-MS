package back.rutas.Controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.Services.TipoTramoService;

@RestController
@RequestMapping("/api/tipos-tramo")
public class TipoTramoController {
    @Autowired
    private TipoTramoService tipoTramoService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        return ResponseEntity.ok(tipoTramoService.findAll());
    }
}
