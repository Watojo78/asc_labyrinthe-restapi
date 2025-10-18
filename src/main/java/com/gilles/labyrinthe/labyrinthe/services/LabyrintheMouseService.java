package com.gilles.labyrinthe.labyrinthe.services;

import com.gilles.labyrinthe.labyrinthe.dtos.LabyrintheMouseRegister;
import com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe;
import com.gilles.labyrinthe.labyrinthe.entities.LabyrintheMouse;
import com.gilles.labyrinthe.labyrinthe.repositories.LabyrintheMouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class LabyrintheMouseService {
    private final LabyrintheMouseRepository labyrintheMouseRepository;


    public LabyrintheMouse updateMouseInLabyrinthe(LabyrintheMouseRegister labyrintheMouseRegister, String mouseId, String labyrintheId) {
        LabyrintheMouse mouse = labyrintheMouseRepository.findById(mouseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mouse not found"));

        if (!mouse.getLabyrinthe().getId().equals(labyrintheId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mouse not part of this labyrinthe");
        }


        if (labyrintheMouseRegister.getName() != null &&
                labyrintheMouseRepository.existsByLabyrintheAndNameAndIdNot(mouse.getLabyrinthe(), labyrintheMouseRegister.getName(), mouseId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une souris existe déja avec ce nom");
        }
        BeanUtils.copyProperties(labyrintheMouseRegister, mouse);
        return labyrintheMouseRepository.save(mouse);
    }


    public void deleteMouseFromLabyrinthe(String mouseId, String labyrintheId) {
        LabyrintheMouse mouse = labyrintheMouseRepository.findById(mouseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mouse not found"));
        if (!mouse.getLabyrinthe().getId().equals(labyrintheId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mouse not part of this labyrinthe");
        }
        labyrintheMouseRepository.delete(mouse);
    }

    public LabyrintheMouse addMouseToLabyrinthe(LabyrintheMouseRegister labyrintheMouseRegister, Labyrinthe labyrinthe) {

        if (labyrintheMouseRegister.getName() != null &&
                labyrintheMouseRepository.existsByLabyrintheAndName(labyrinthe, labyrintheMouseRegister.getName())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une souris existe déja avec ce nom");
        } else if (labyrintheMouseRegister.getName() == null) {
            labyrintheMouseRegister.setName("Souris_" + System.currentTimeMillis());
        }

        LabyrintheMouse labyrintheMouse = new LabyrintheMouse();
        BeanUtils.copyProperties(labyrintheMouseRegister, labyrintheMouse);

        labyrintheMouse.setLabyrinthe(labyrinthe);
        return labyrintheMouseRepository.save(labyrintheMouse);
    }
}
