package com.gilles.labyrinthe.labyrinthe.services;

import com.gilles.labyrinthe.labyrinthe.dtos.LabyrintheResourceRegister;
import com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheResource;
import com.gilles.labyrinthe.labyrinthe.repositories.LabyrintheResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LabyrintheResourceService {
    private final LabyrintheResourceRepository LabyrintheResourceRepository;


    public LabyrintheResource updateResourceInLabyrinthe(LabyrintheResourceRegister LabyrintheResourceRegister, String mouseId, String labyrintheId) {
        LabyrintheResource mouse = LabyrintheResourceRepository.findById(mouseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La resource n'existe pas"));

        if (!mouse.getLabyrinthe().getId().equals(labyrintheId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La resource n'est pas dans ce labyrinthe");
        }

        checkResourceData(LabyrintheResourceRegister, mouse.getLabyrinthe());
        BeanUtils.copyProperties(LabyrintheResourceRegister, mouse);
        return LabyrintheResourceRepository.save(mouse);
    }


    public void checkResourceData(LabyrintheResourceRegister LabyrintheResourceRegister, Labyrinthe labyrinthe) {
        if (LabyrintheResourceRegister.getRow() < 0 || LabyrintheResourceRegister.getRow() >= labyrinthe.getRows()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ligne hors de limite");
        }
        if (LabyrintheResourceRegister.getCol() < 0 || LabyrintheResourceRegister.getCol() >= labyrinthe.getCols()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Colonne hors de limite");
        }
    }

    public void deleteResourceFromLabyrinthe(String mouseId, String labyrintheId) {
        LabyrintheResource resource = LabyrintheResourceRepository.findById(mouseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La resource n'existe pas"));
        if (!resource.getLabyrinthe().getId().equals(labyrintheId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La resource n'est pas dans ce labyrinthe");
        }
        LabyrintheResourceRepository.delete(resource);
    }

    public LabyrintheResource addResourceToLabyrinthe(LabyrintheResourceRegister LabyrintheResourceRegister, Labyrinthe labyrinthe) {
        checkResourceData(LabyrintheResourceRegister, labyrinthe);
        LabyrintheResource LabyrintheResource = new LabyrintheResource();
        BeanUtils.copyProperties(LabyrintheResourceRegister, LabyrintheResource);

        LabyrintheResource.setLabyrinthe(labyrinthe);
        return LabyrintheResourceRepository.save(LabyrintheResource);
    }
}
