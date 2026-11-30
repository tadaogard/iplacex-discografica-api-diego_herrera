package org.iplacex.proyectos.discografia.artistas;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class ArtistaController {

    @Autowired
    private IArtistaRepository artistaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping(value = "/artista", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> HandleInsertArtistaRequest(@RequestBody Artista artista) {
        try {
            Artista guardado = artistaRepository.save(artista);
            String json = objectMapper.writeValueAsString(guardado);
            return new ResponseEntity<>(json, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("{\"error\": \"Error al insertar el artista: " + e.getMessage() + "\"}", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = "/artistas", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> HandleGetAristasRequest() {
        try {
            List<Artista> artistas = artistaRepository.findAll();
            String json = objectMapper.writeValueAsString(artistas);
            return new ResponseEntity<>(json, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("{\"error\": \"Error al obtener los artistas\"}", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = "/artista/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> HandleGetArtistaRequest(@PathVariable String id) {
        try {
            Optional<Artista> artista = artistaRepository.findById(id);
            if (artista.isPresent()) {
                String json = objectMapper.writeValueAsString(artista.get());
                return new ResponseEntity<>(json, HttpStatus.OK);
            } else {
                return new ResponseEntity<>("{\"mensaje\": \"Artista no encontrado\"}", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("{\"error\": \"Error al obtener el artista: " + e.getMessage() + "\"}", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping(value = "/artista/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> HandleUpdateArtistaRequest(@PathVariable String id, @RequestBody Artista artista) {
        try {
            if (!artistaRepository.existsById(id)) {
                return new ResponseEntity<>("{\"mensaje\": \"Artista no encontrado para actualizar\"}", HttpStatus.NOT_FOUND);
            }
            artista.set_id(id);
            Artista actualizado = artistaRepository.save(artista);
            String json = objectMapper.writeValueAsString(actualizado);
            return new ResponseEntity<>(json, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("{\"error\": \"Error al actualizar el artista: " + e.getMessage() + "\"}", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @DeleteMapping(value = "/artista/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> HandleDeleteArtistaRequest(@PathVariable String id) {
        try {
            if (!artistaRepository.existsById(id)) {
                return new ResponseEntity<>("{\"mensaje\": \"Artista no encontrado para eliminar\"}", HttpStatus.NOT_FOUND);
            }
            artistaRepository.deleteById(id);
            return new ResponseEntity<>("{\"mensaje\": \"Artista eliminado correctamente\"}", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("{\"error\": \"Error al eliminar el artista: " + e.getMessage() + "\"}", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
