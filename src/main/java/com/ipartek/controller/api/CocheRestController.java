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

import com.ipartek.model.Coche;
import com.ipartek.service.CocheService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/coches")
@Tag(name = "Coches", description = "Gestión de Coches del concesionario")
public class CocheRestController {

	    @Autowired
	    private CocheService cocheServ;

	    @GetMapping("/")
	    @Operation(summary = "Obtener todos los coches", description = "Recupera el listado completo de todos los coches disponibles")
	    @ApiResponses(value = {
	        @ApiResponse(responseCode = "200", description = "Lista de coches obtenida exitosamente",
	                content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Coche.class))}),
	        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
	    })
	    public ResponseEntity<List<Coche>> obtenerTodos() {
	        try {
	            List<Coche> coches = cocheServ.findAll();
	            return ResponseEntity.ok(coches);
	        } catch (Exception e) {
	            e.printStackTrace();
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	        }
	    }

	    @GetMapping("/{id}")
	    @Operation(summary = "Obtener coche por ID", description = "Recupera un coche específico por su identificador")
	    @ApiResponses(value = {
	        @ApiResponse(responseCode = "200", description = "Coche encontrado",
	                content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Coche.class))}),
	        @ApiResponse(responseCode = "404", description = "Coche no encontrado"),
	        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
	    })
	    public ResponseEntity<Coche> obtenerPorId(@PathVariable Long id) {
	        try {
	            Coche coche = cocheServ.findById(id);
							if (coche != null) {
								return ResponseEntity.ok(coche);
							}
							return ResponseEntity.notFound().build();
	        } catch (Exception e) {
	            e.printStackTrace();
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	        }
	    }

					@GetMapping("/ordenados")
					@Operation(summary = "Obtener coches ordenados por precio (asc)", description = "Recupera todos los coches ordenados por precio de menor a mayor")
					public ResponseEntity<List<Coche>> obtenerOrdenadosPorPrecio() {
						try {
							List<Coche> coches = cocheServ.findAllOrderByPrecioAsc();
							return ResponseEntity.ok(coches);
						} catch (Exception e) {
							e.printStackTrace();
							return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
						}
					}

					@GetMapping("/buscar")
					@Operation(summary = "Buscar coches", description = "Buscar coches por modelo, matricula o nombre de marca. Parámetros opcionales: modelo, matricula, marca")
					public ResponseEntity<List<Coche>> buscar(
							@RequestParam(required = false) String modelo,
							@RequestParam(required = false) String matricula,
							@RequestParam(required = false, name = "marca") String nombreMarca) {
						try {
							if ((modelo == null || modelo.isBlank()) && (matricula == null || matricula.isBlank())
									&& (nombreMarca == null || nombreMarca.isBlank())) {
								return ResponseEntity.ok(cocheServ.findAll());
							}

							java.util.Set<Coche> resultados = new java.util.LinkedHashSet<>();
							if (modelo != null && !modelo.isBlank()) {
								resultados.addAll(cocheServ.findByModeloContainingIgnoreCase(modelo));
							}
							if (matricula != null && !matricula.isBlank()) {
								resultados.addAll(cocheServ.findByMatriculaContainingIgnoreCase(matricula));
							}
							if (nombreMarca != null && !nombreMarca.isBlank()) {
								resultados.addAll(cocheServ.findByMarcaNombreContainingIgnoreCase(nombreMarca));
							}

							return ResponseEntity.ok(new java.util.ArrayList<>(resultados));
						} catch (Exception e) {
							e.printStackTrace();
							return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
						}
					}

	    @PostMapping("/")
	    @Operation(summary = "Insertar nuevo coche", description = "Crea un nuevo coche en el sistema")
	    @ApiResponses(value = {
	        @ApiResponse(responseCode = "201", description = "Coche creado exitosamente",
	                content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Coche.class))}),
	        @ApiResponse(responseCode = "400", description = "Datos inválidos en la solicitud"),
	        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
	    })
	    public ResponseEntity<Coche> insertar(@RequestBody Coche coche) {
	        try {
	            if (coche == null || coche.getMatricula() == null || coche.getMatricula().isBlank()) {
	                return ResponseEntity.badRequest().build();
	            }
	            Coche cocheCreado = cocheServ.save(coche);
	            return ResponseEntity.status(HttpStatus.CREATED).body(cocheCreado);
	        } catch (Exception e) {
	            e.printStackTrace();
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	        }
	    }

	    @PutMapping("/")
	    @Operation(summary = "Modificar coche existente", description = "Actualiza los datos de un coche existente")
	    @ApiResponses(value = {
	        @ApiResponse(responseCode = "200", description = "Coche modificado exitosamente",
	                content = { @Content(mediaType = "application/json", schema = @Schema(implementation = Coche.class))}),
	        @ApiResponse(responseCode = "400", description = "Datos inválidos en la solicitud"),
	        @ApiResponse(responseCode = "404", description = "Coche no encontrado"),
	        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
	    })
	    public ResponseEntity<Coche> modificar(@RequestBody Coche coche) {
	        try {
	            if (coche == null || coche.getId() == null) {
	                return ResponseEntity.badRequest().build();
	            }
	            Coche cocheExistente = cocheServ.findById(coche.getId());
	            if (cocheExistente == null) {
	                return ResponseEntity.notFound().build();
	            }
	            Coche cocheModificado = cocheServ.save(coche);
	            return ResponseEntity.ok(cocheModificado);
	        } catch (Exception e) {
	            e.printStackTrace();
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	        }
	    }

	    @DeleteMapping("/{id}")
	    @Operation(summary = "Eliminar coche", description = "Elimina un coche del sistema por su ID")
	    @ApiResponses(value = {
	        @ApiResponse(responseCode = "204", description = "Coche eliminado exitosamente"),
	        @ApiResponse(responseCode = "404", description = "Coche no encontrado"),
	        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
	    })
	    public ResponseEntity<Void> borrar(@PathVariable Long id) {
	        try {
	            Coche coche = cocheServ.findById(id);
	            if (coche == null) {
	                return ResponseEntity.notFound().build();
	            }
	            cocheServ.deleteById(id);
	            return ResponseEntity.noContent().build();
	        } catch (Exception e) {
	            e.printStackTrace();
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
	        }
	    }
	}

