package com.ipartek.controller.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ipartek.model.Marca;
import com.ipartek.service.MarcaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/marcas")
@Tag(name = "Marcas", description = "Gestión de Marcas de vehículos")
public class MarcaRestController {

    @Autowired
    private MarcaService marcaServ;

    @GetMapping("/")
    @Operation(summary = "Obtener todas las marcas", description = "Recupera el listado completo de todas las marcas disponibles")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de marcas obtenida exitosamente",
                content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Marca.class))}),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<List<Marca>> obtenerTodas() {
        try {
            List<Marca> marcas = marcaServ.findAll();
            return ResponseEntity.ok(marcas);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener marca por ID", description = "Recupera una marca específica por su identificador")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Marca encontrada",
                content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Marca.class))}),
        @ApiResponse(responseCode = "404", description = "Marca no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Marca> obtenerPorId(@PathVariable Long id) {
        try {
            Marca marca = marcaServ.findById(id);
            if (marca != null) {
                return ResponseEntity.ok(marca);
            }
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/buscar")
    @Operation(summary = "Buscar marcas", description = "Buscar marcas por nombre. Parámetro opcional: nombre")
    public ResponseEntity<List<Marca>> buscar(@RequestParam(required = false) String nombre) {
        try {
            if (nombre == null || nombre.isBlank()) {
                return ResponseEntity.ok(marcaServ.findAll());
            }
            List<Marca> marcas = marcaServ.findByNombreContainingIgnoreCase(nombre);
            return ResponseEntity.ok(marcas);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/")
    @Operation(summary = "Insertar nueva marca", description = "Crea una nueva marca en el sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Marca creada exitosamente",
                content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Marca.class))}),
        @ApiResponse(responseCode = "400", description = "Datos inválidos en la solicitud"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Marca> insertar(@RequestBody Marca marca) {
        try {
            if (marca == null || marca.getNombre() == null || marca.getNombre().isBlank()) {
                return ResponseEntity.badRequest().build();
            }
            Marca marcaCreada = marcaServ.save(marca);
            return ResponseEntity.status(HttpStatus.CREATED).body(marcaCreada);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/")
    @Operation(summary = "Modificar marca existente", description = "Actualiza los datos de una marca existente")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Marca modificada exitosamente",
                content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Marca.class))}),
        @ApiResponse(responseCode = "400", description = "Datos inválidos en la solicitud"),
        @ApiResponse(responseCode = "404", description = "Marca no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Marca> modificar(@RequestBody Marca marca) {
        try {
            if (marca == null || marca.getId() == null) {
                return ResponseEntity.badRequest().build();
            }
            Marca marcaExistente = marcaServ.findById(marca.getId());
            if (marcaExistente == null) {
                return ResponseEntity.notFound().build();
            }
            Marca marcaModificada = marcaServ.save(marca);
            return ResponseEntity.ok(marcaModificada);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar marca", description = "Elimina una marca del sistema por su ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Marca eliminada exitosamente"),
        @ApiResponse(responseCode = "404", description = "Marca no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    public ResponseEntity<Void> borrar(@PathVariable Long id) {
        try {
            Marca marca = marcaServ.findById(id);
            if (marca == null) {
                return ResponseEntity.notFound().build();
            }
            marcaServ.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}