package org.iplacex.proyectos.discografia.discos;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.iplacex.proyectos.discografia.artistas.IArtistaRepository;

import java.util.List;
import java.util.Optional;

@RestController
@CrossOrigin
@RequestMapping("/api")
public class DiscoController {

    @Autowired
    private IDiscoRepository discoRepository;

    @Autowired
    private IArtistaRepository artistaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping(value = "/disco", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> HandlePostDiscoRequest(@RequestBody Disco disco) {
        try {
            boolean artistaExiste = artistaRepository.existsById(disco.getIdArtista());
            if (!artistaExiste) {
                return new ResponseEntity<>("{\"error\": \"El artista con id " + disco.getIdArtista() + " no existe\"}", HttpStatus.BAD_REQUEST);
            }
            Disco guardado = discoRepository.save(disco);
            String json = objectMapper.writeValueAsString(guardado);
            return new ResponseEntity<>(json, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("{\"error\": \"Error al insertar el disco: " + e.getMessage() + "\"}", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = "/discos", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> HandleGetDiscosRequest() {
        try {
            List<Disco> discos = discoRepository.findAll();
            String json = objectMapper.writeValueAsString(discos);
            return new ResponseEntity<>(json, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("{\"error\": \"Error al obtener todos los discos\"}", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = "/disco/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> HandleGetDiscoRequest(@PathVariable String id) {
        try {
            Optional<Disco> disco = discoRepository.findById(id);
            if (disco.isPresent()) {
                String json = objectMapper.writeValueAsString(disco.get());
                return new ResponseEntity<>(json, HttpStatus.OK);
            } else {
                return new ResponseEntity<>("{\"mensaje\": \"Disco no encontrado\"}", HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>("{\"error\": \"Error al obtener el disco: " + e.getMessage() + "\"}", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping(value = "/artista/{id}/discos", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> HandleGetDiscosByArtistaRequest(@PathVariable String id) {
        try {
            List<Disco> discos = discoRepository.findDiscosByIdArtista(id);
            String json = objectMapper.writeValueAsString(discos);
            return new ResponseEntity<>(json, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("{\"error\": \"Error al obtener los discos del artista\"}", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
