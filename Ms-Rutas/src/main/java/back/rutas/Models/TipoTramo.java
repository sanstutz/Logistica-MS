package back.rutas.Models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "tipo_tramo")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TipoTramo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String nombre;

    public Boolean esOrigenDestino() {
        return nombre.equals("ORIGEN-DESTINO");
    }

    public Boolean esOrigenDeposito() {
        return nombre.equals("ORIGEN-DEPOSITO");
    }

    public Boolean esDepositoDeposito() {
        return nombre.equals("DEPOSITO-DEPOSITO");
    }

    public Boolean esDepositoDestino() {
        return nombre.equals("DEPOSITO-DESTINO");
    }
}
