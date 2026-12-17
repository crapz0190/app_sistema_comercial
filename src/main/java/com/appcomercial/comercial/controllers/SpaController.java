package com.appcomercial.comercial.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {
    // Esto captura cualquier ruta que NO tenga un punto (que no sea un archivo)
    // y la redirige al index.html
    @GetMapping(value = "/{path:[^\\.]*}")
    public String redirect() {
        return "forward:/";
    }
}
