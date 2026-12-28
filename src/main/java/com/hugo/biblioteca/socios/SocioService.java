package com.hugo.biblioteca.socios;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SocioService {

    private final SocioRepository repository;

    public SocioService(SocioRepository repository) {
        this.repository = repository;
    }

    public List<Socio> listar() {
        return repository.findAll();
    }

    public Socio obtener(Long id) {
        return repository.findById(id).orElseThrow(() -> new SocioNoEncontradoException(id));
    }

    @Transactional
    public Socio crear(String nombre, String email) {
        return repository.save(new Socio(nombre, email));
    }
}
