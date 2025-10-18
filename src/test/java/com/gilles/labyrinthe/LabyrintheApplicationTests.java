package com.gilles.labyrinthe;

import com.gilles.labyrinthe.labyrinthe.dtos.LabyrintheRegister;
import com.gilles.labyrinthe.labyrinthe.entities.Labyrinthe;
import com.gilles.labyrinthe.labyrinthe.services.LabyrintheService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LabyrintheApplicationTests {
    //test labyrinte service

    @Autowired
    private LabyrintheService labyrintheService;

    @Test
    void contextLoads() {


    }

    @Test
    void testGenerateLabyrinthe() {
        LabyrintheRegister register = new LabyrintheRegister();
        register.setName("TestLab");
        register.setRows(4);
        register.setCols(4);
        Labyrinthe labyrinthe = labyrintheService.generateLabyrinthe(register);
        assertNotNull(labyrinthe.getId(), "Labyrinthe id should not be null");
        assertEquals("TestLab", labyrinthe.getName());
        assertEquals(4, labyrinthe.getRows());
        assertEquals(4, labyrinthe.getCols());
        assertNotNull(labyrinthe.getTiles(), "Tiles should not be null");
        assertEquals(16, labyrinthe.getTiles().size(), "Tiles count should match rows*cols");
    }

}
