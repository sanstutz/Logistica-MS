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
@Table(name = "estado_tramo")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EstadoTramo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String nombre;

    public boolean esAsignado() {
        return this.nombre.equalsIgnoreCase("ASIGNADO");
    }

    public boolean esEnCurso() {
        return this.nombre.equalsIgnoreCase("EN_CURSO");
    }
}