package org.example.modelo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Contacto {

    private Integer id;
    private String nombre;
    private String email;
    private String telefono;
}