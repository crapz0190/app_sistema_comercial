package com.appcomercial.comercial.controllers;

import com.appcomercial.comercial.dtos.catalogoDtos.ProductoConsultaDTO;
import com.appcomercial.comercial.services.CatalogoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/product-catalog")
public class CatalogoGeneralController {

    private final CatalogoService catalogoService;

    @GetMapping("/search")
    public ResponseEntity<ProductoConsultaDTO> buscarProducto(@RequestParam String codigo) {
        return ResponseEntity.ok(catalogoService.buscarProducto(codigo));
    }
}